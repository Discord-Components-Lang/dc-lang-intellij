package dev.ynovka.dc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Unicode stays in the payload. Resolve only the artwork visible in this message. */
final class EmojiArt {
    static final Pattern GRAPHEME=Pattern.compile("\\X");
    private static final Map<String,String> FILES=files();

    private static Map<String,String> files() {
        var result=new HashMap<String,String>();
        for (String glyph:new HashSet<>(Emoji.names().values())) {
            // Twemoji keeps variation selectors only in zero-width joiner sequences.
            String base=glyph.replace("\ufe0f","");
            String key=glyph.contains("\u200d")?glyph:base;
            String name=key.codePoints().mapToObj(Integer::toHexString).collect(Collectors.joining("-"));
            String path="/twemoji/"+name+".png";
            result.put(glyph,path);
            result.putIfAbsent(base,path);
        }
        return result;
    }

    static boolean supported(String glyph) { return FILES.containsKey(glyph); }

    static InputStream open(String glyph) {
        String path=FILES.get(glyph);
        return path==null ? null : EmojiArt.class.getResourceAsStream(path);
    }

    static Map<String,BufferedImage> pictures(Set<String> glyphs) {
        var images=new HashMap<String,BufferedImage>();
        for (String glyph:glyphs) {
            if (Thread.currentThread().isInterrupted()) break;
            try(var stream=open(glyph)) {
                if (stream!=null) images.put(glyph,ImageIO.read(stream));
            } catch (IOException ignored) { /* Native text falls back to the system font. */ }
        }
        return images;
    }

    static Set<String> used(Object data) {
        var glyphs=new LinkedHashSet<String>();
        collect(data,glyphs);
        return glyphs;
    }

    private static void collect(Object value,Set<String> out) {
        if (value instanceof List<?> items) {
            for (var item:items) collect(item,out);
        } else if (value instanceof Map<?,?> object) {
            for (var entry:object.entrySet()) {
                if (entry.getValue() instanceof String s) {
                    var key=entry.getKey().toString();
                    if (!Emoji.display(key) && !key.equals("name")) continue;
                    var m=GRAPHEME.matcher(s);
                    while (m.find()) if (s.charAt(m.start())>127 || m.end()>m.start()+1) {
                        String glyph=m.group();
                        if (supported(glyph)) out.add(glyph);
                    }
                } else collect(entry.getValue(),out);
            }
        }
    }

    static Map<String,String> sources(Set<String> glyphs) {
        var result=new HashMap<String,String>();
        for (String glyph:glyphs) {
            if (Thread.currentThread().isInterrupted()) break;
            try (var stream=open(glyph)) {
                if (stream!=null) result.put(glyph,"data:image/png;base64,"+Base64.getEncoder().encodeToString(stream.readAllBytes()));
            } catch (IOException ignored) { /* Fall back to the platform's Unicode font. */ }
        }
        return result;
    }
}
