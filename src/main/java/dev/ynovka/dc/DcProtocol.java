package dev.ynovka.dc;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import org.eclipse.lsp4j.jsonrpc.services.JsonRequest;
import org.eclipse.lsp4j.services.LanguageServer;

public final class DcProtocol {
    public interface Server extends LanguageServer {
        @JsonRequest("dcl/version") CompletableFuture<JsonObject> version();
        @JsonRequest("dcl/templates") CompletableFuture<JsonObject> templates(Map<String,Object> request);
        @JsonRequest("dcl/parameters") CompletableFuture<JsonObject> parameters(Map<String,Object> request);
        @JsonRequest("dcl/render") CompletableFuture<JsonObject> render(Map<String,Object> request);
        @JsonRequest("dcl/preview") CompletableFuture<JsonObject> preview(Map<String,Object> request);
        @JsonRequest("dcl/exportJson") CompletableFuture<JsonObject> exportJson(Map<String,Object> request);
    }
    interface Rpc {
        JsonObject call(Function<Server,CompletableFuture<JsonObject>> request);
    }
    static final Gson JSON = new GsonBuilder().setPrettyPrinting()
        .setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE).create();
    record Problem(String message) {}
    record Span(int start,int end,String name) {}
    record Page(List<String> names, Result result) {}
    record Result(String name, Map<String,Object> data, Map<String,Object> inputs,
                  Set<Problem> problems, int count, String json, String parameters) {
        Map<String,Object> rendered() { return data; }
    }
    static int integer(Map<String,Object> obj, String key, int fallback) {
        return obj.get(key) instanceof Number n ? n.intValue() : fallback;
    }
    private static int count(Object value) {
        if (value instanceof List<?> list) return list.stream().mapToInt(DcProtocol::count).sum();
        if (!(value instanceof Map<?,?> map)) return 0;
        return (map.containsKey("type") && map.containsKey("id") ? 1 : 0)
            + map.values().stream().mapToInt(DcProtocol::count).sum();
    }

    private final Rpc rpc;
    private final int version;
    private final Map<String,Object> document;
    private int budget = 2048;

    DcProtocol(Rpc rpc, String uri, int version) {
        this.rpc = rpc;
        this.version = version;
        document = Map.of("uri",uri,"version",version);
    }

    private JsonObject query(Function<Server,CompletableFuture<JsonObject>> request) {
        var result = rpc.call(request);
        if (result == null || result.get("version").getAsInt() != version)
            throw new IllegalStateException("Buffer changed");
        return result;
    }

    Page load(String selected, Map<String,Map<String,Object>> values) {
        var names = query(s -> s.templates(Map.of("textDocument",document))).getAsJsonArray("templates")
            .asList().stream().map(t -> t.getAsJsonObject().get("name").getAsString()).toList();
        if (names.isEmpty()) return new Page(names, null);
        String key = names.contains(selected) ? selected : names.getFirst();
        var signature = query(s -> s.parameters(Map.of("textDocument",document,"template",key)));
        var args = new LinkedHashMap<String,Object>();
        var fields = new StringJoiner(", ");
        for (var item : signature.getAsJsonArray("parameters")) {
            var field = item.getAsJsonObject();
            String name = field.get("name").getAsString(), type = field.get("type").getAsString();
            boolean required = field.get("required").getAsBoolean();
            fields.add(name + (required ? ": " : "?: ") + type);
            if (required && !values.containsKey(key))
                args.put(name, sample(name,type,signature.getAsJsonObject("structures"),0));
        }
        args.putAll(values.getOrDefault(key, Map.of()));
        var request = Map.<String,Object>of("textDocument",document,"template",key,"args",args);
        try {
            var payload = query(s -> s.preview(request)).get("payload");
            Map<String,Object> data = JSON.fromJson(payload,new TypeToken<Map<String,Object>>(){});
            // Fixed modal titles may contain Discord shortcodes. Keep the exported JSON verbatim.
            if (data.get("title") instanceof String title) data.put("title",Emoji.expand(title));
            String json = query(s -> s.exportJson(request)).get("json").getAsString();
            return new Page(names,new Result(key,data,args,Set.of(),count(data),json,fields.toString()));
        } catch (RuntimeException e) {
            return new Page(names,error(key,args,fields.toString(),e));
        }
    }

    static Result error(String key, Map<String,Object> args, String fields, Throwable error) {
        while (error.getCause() != null) error = error.getCause();
        return new Result(key,Map.of("flags",32768,"components",List.of()),args,
            Set.of(new Problem(String.valueOf(error.getMessage()))),0,"",fields);
    }

    private Object sample(String name, String type, JsonObject structures, int depth) {
        if (depth > 32 || --budget < 0) return "";
        if (type.startsWith("List<")) return List.of(sample(name,type.substring(5,type.length()-1),structures,depth+1));
        if (structures.has(type)) {
            var object = new LinkedHashMap<String,Object>();
            for (var f : structures.getAsJsonArray(type)) {
                var field = f.getAsJsonObject();
                String key = field.get("name").getAsString();
                object.put(key,sample(key,field.get("type").getAsString(),structures,depth+1));
            }
            return object;
        }
        return switch (type) {
            case "ChannelType" -> "TEXT";
            case "Bool" -> false;
            case "Int","Float","Timestamp" -> 0;
            case "User","Role","Category","Channel","Mentionable" ->
                Map.of("type",type.equals("Mentionable") ? "user" : type.toLowerCase(Locale.ROOT),"id","1");
            default -> name;
        };
    }
}
