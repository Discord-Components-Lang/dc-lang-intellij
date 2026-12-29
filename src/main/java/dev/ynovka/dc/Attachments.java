package dev.ynovka.dc;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

/** Preview assets stay separate from the API payload and the editor's version history. */
final class Attachments {
    static final String PREFIX = "attachment://";
    private static final int MIB = 1024*1024;
    private static final int MAX_FILE = 8*MIB, MAX_TOTAL = 16*MIB;
    private static final Map<String,String> MEDIA = Map.of(
            "png","image/png","jpg","image/jpeg","jpeg","image/jpeg","webp","image/webp",
            "gif","image/gif","avif","image/avif","bmp","image/bmp","mp4","video/mp4","webm","video/webm");

    record Asset(long size,String src,int width,int height) {
        Asset(long size,String src) { this(size,src,0,0); }
        String readableSize() {
            if (size<1024) return size+" bytes";
            return String.format(Locale.ROOT,"%.1f %s",size<(long)MIB?size/1024.0:size/(double)MIB,size<MIB?"KB":"MB");
        }
    }

    record Bundle(Map<String,Asset> assets,Map<String,BufferedImage> pictures) {
        static final Bundle EMPTY = new Bundle(Map.of(),Map.of());
    }

    static List<Path> roots(Path project,Path file) {
        var roots=new LinkedHashSet<Path>();
        if (project!=null) roots.add(project.resolve("attachments").normalize());
        if (file!=null && file.getParent()!=null) roots.add(file.getParent().resolve("attachments").normalize());
        return List.copyOf(roots);
    }

    static Set<String> urls(Object data) {
        var urls=new LinkedHashSet<String>();
        collect(data,urls);
        return urls;
    }

    private static void collect(Object value,Set<String> urls) {
        if (value instanceof List<?> list) {
            for (var item:list) collect(item,urls);
        } else if (value instanceof Map<?,?> object) {
            for (var e:object.entrySet()) {
                if (("file".equals(e.getKey()) || "media".equals(e.getKey())) && e.getValue() instanceof Map<?,?> item
                        && item.get("url") instanceof String url && url.startsWith(PREFIX)) urls.add(url);
                else collect(e.getValue(),urls);
            }
        }
    }

    // Reject links (including directory links) and traversal instead of exposing arbitrary project files.
    static Path resolve(List<Path> roots,String name) {
        if (name.isBlank() || name.contains("\\") || name.contains(":") || name.startsWith("/")) return null;
        for (String part:name.split("/",-1)) if (part.isBlank() || part.equals(".") || part.equals("..")) return null;
        try {
            for (var root:roots) {
                if (!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)) continue;
                Path file=root.resolve(name);
                boolean link=false;
                for(Path p=file;p!=null && !p.equals(root);p=p.getParent())
                    if (Files.isSymbolicLink(p)) {link=true;break;}
                if (!link && file.startsWith(root) && Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)) return file;
            }
        } catch (InvalidPathException | SecurityException ignored) {}
        return null;
    }

    static Set<String> suggestions(List<Path> roots, String kind) {
        var urls=new TreeSet<String>();
        for (var root:roots) {
            if (!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)) continue;
            try (var files=Files.walk(root,8)) {
                files.limit(512).filter(path->Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)).forEach(path->{
                    String name=root.relativize(path).toString().replace(File.separatorChar,'/');
                    if (name.contains("\"") || name.contains("\\") || name.contains(":") ||
                            name.contains("{") || name.chars().anyMatch(c->Character.isISOControl(c) || Character.isWhitespace(c))) return;
                    String mime=MEDIA.get(name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT));
                    if (kind.equals("file") || mime!=null && (kind.equals("media") || mime.startsWith("image/")))
                        urls.add(PREFIX+name);
                });
            } catch (IOException | UncheckedIOException | SecurityException ignored) {}
        }
        return urls;
    }

    static Bundle load(List<Path> roots,Set<String> urls) {
        var assets=new LinkedHashMap<String,Asset>();
        var pictures=new HashMap<String,BufferedImage>();
        int remaining=MAX_TOTAL;
        for (String url:urls) {
            if (Thread.currentThread().isInterrupted()) return Bundle.EMPTY;
            if (!url.startsWith(PREFIX)) continue;
            String name=url.substring(PREFIX.length());
            Path file=resolve(roots,name);
            if (file==null) continue;
            try {
                long size=Files.size(file);
                assets.put(url,new Asset(size,null));
                String mime=MEDIA.get(name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT));
                if (mime==null || size<1 || size>Math.min(MAX_FILE,remaining)) continue;
                try (var stream=Files.newInputStream(file,LinkOption.NOFOLLOW_LINKS)) {
                    byte[] bytes=stream.readNBytes((int)size+1);
                    if (bytes.length!=size) continue;
                    remaining-=bytes.length;
                    String src="data:"+mime+";base64,"+Base64.getEncoder().encodeToString(bytes);
                    assets.put(url,new Asset(size,src));
                    if (mime.startsWith("image/")) {
                        var preview=thumbnail(bytes);
                        if (preview!=null) {
                            pictures.put(url,preview.bitmap);
                            assets.put(url,new Asset(size,src,preview.width,preview.height));
                        }
                    }
                }
            } catch (IOException | SecurityException | IllegalArgumentException ignored) {
                // Missing and unreadable files still offer manual selection in the HTML preview.
            }
        }
        return new Bundle(Map.copyOf(assets),Map.copyOf(pictures));
    }

    // Keep the source dimensions even when the Swing bitmap has been subsampled.
    private record Thumbnail(BufferedImage bitmap,int width,int height) {}

    private static Thumbnail thumbnail(byte[] bytes) throws IOException {
        try (var input=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers=ImageIO.getImageReaders(input);
            if (!readers.hasNext()) return null;
            var reader=readers.next();
            try {
                reader.setInput(input,true,true);
                int w=reader.getWidth(0), h=reader.getHeight(0);
                if (w<1 || h<1 || (long)w*h>64_000_000L) return null;
                int scale=(Math.max(w,h)+639)/640;
                var params=reader.getDefaultReadParam();
                params.setSourceSubsampling(scale,scale,0,0);
                return new Thumbnail(reader.read(0,params),w,h);
            } finally { reader.dispose(); }
        }
    }
}
