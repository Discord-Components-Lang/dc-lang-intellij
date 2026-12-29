package dev.ynovka.dc;

import com.intellij.lang.ASTNode;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import static dev.ynovka.dc.DcTypes.*;


/** Apply shortcuts only at the destination field, after parameter interpolation. */
final class Emoji {
    private static final Set<String> DISPLAY=Set.of("content","emoji","title","label","description","placeholder");
    private static final Pattern NAME=Pattern.compile("[\\p{L}0-9_+-]{0,76}");
    private static final Pattern TOKEN=Pattern.compile(
            "(?i)https?://[^\\s<>)]+|<(?:a?:[\\w]+:\\d+|t:[^>\\n]+)>|\\\\:|\\x60+|:([\\p{L}0-9_+-]{1,76}(?:::skin-tone-[1-5])?):");
    static final Pattern CUSTOM=Pattern.compile("<(a?):(\\w+):(\\d+)>");
    private static final class Table {
        static final Map<String,String> glyphs=load();
        private static Map<String,String> load() {
            var map=new LinkedHashMap<String,String>();
            try (var in=Emoji.class.getResourceAsStream("/discord-emoji.tsv");
                 var reader=new BufferedReader(new InputStreamReader(Objects.requireNonNull(in),StandardCharsets.UTF_8))) {
                for(String line;(line=reader.readLine())!=null;) {
                    var fields=line.split("\t");
                    for(int i=1;i<fields.length;i++) map.put(fields[i],fields[0]);
                }
            } catch (IOException ex) { throw new UncheckedIOException(ex); }
            return Collections.unmodifiableMap(map);
        }
    }

    static Map<String,String> names() { return Table.glyphs; }
    static boolean display(String field) { return DISPLAY.contains(field); }

    interface Found { void accept(int start,int end,String glyph); }

    // Skip code spans, fenced code, custom emotes and destinations. Prefer the full skin-tone sequence.
    static void scan(String s,Found found) {
        if (s.indexOf(':')<0) return;
        var matcher=TOKEN.matcher(s);
        int next=0;
        while(matcher.find(next)) {
            next=matcher.end();
            if (s.charAt(matcher.start())==96) {
                String delimiter=matcher.group();
                int close=s.indexOf(delimiter,next);
                if (close<0) return;
                next=close+delimiter.length();
                continue;
            }
            if (matcher.group(1)==null) continue;
            String name=matcher.group(1).toLowerCase(Locale.ROOT);
            var glyph=names().get(name);
            if (glyph!=null) found.accept(matcher.start(),matcher.end(),glyph);
            else if (name.contains("::")) {
                int split=name.indexOf("::");
                String base=names().get(name.substring(0,split));
                if (base!=null) found.accept(matcher.start(),matcher.start()+split+2,base);
                next=matcher.start()+split+2;
            } else next=matcher.end()-1;
        }
    }

    static String expand(String s) {
        if (s.indexOf(':')<0) return s;
        var out=new StringBuilder();
        int[] last={0};
        scan(s,(start,end,glyph)->{
            out.append(s,last[0],start).append(glyph);
            last[0]=end;
        });
        return last[0]==0 ? s : out.append(s,last[0],s.length()).toString();
    }

    // Probe the same scanner used by export, so completion stays out of URLs and code.
    static String prefix(String before) {
        int colon=before.lastIndexOf(':');
        if (colon<0) return null;
        String prefix=before.substring(colon+1);
        if (!NAME.matcher(prefix).matches()) return null;
        String probe=before.substring(0,colon)+":smile:";
        boolean[] allowed={false};
        scan(probe,(start,end,glyph)->{if(start==colon) allowed[0]=true;});
        return allowed[0] ? prefix : null;
    }
}
