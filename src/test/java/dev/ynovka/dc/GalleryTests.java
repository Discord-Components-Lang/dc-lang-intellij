package dev.ynovka.dc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import static dev.ynovka.dc.Tests.*;

/** Rebuild the 24 gallery messages locally, without Discord or project files. */
final class GalleryTests {
    private static final String[] COLORS={"0e7490","be3d64","533aa2","305477","1d856d",
            "c36626","3055a8","a43878","256485","683b81"};
    record Data(Map<String,int[]> sizes,List<Example> cases) {}
    record Example(String name,String items,boolean box,boolean wideText,boolean spoiler,
                   double[] full,double[] narrow,double[] slim) {}

    private static void chart(Path file,String key,int w,int h) throws Exception {
        int s=Math.min(w,h);
        var im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        var g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        var fill=Color.decode("#"+COLORS[key.charAt(0)-'A']);
        g.setPaint(new GradientPaint(0,0,fill.brighter(),w,h,fill.darker()));g.fillRect(0,0,w,h);
        g.setColor(new Color(255,255,255,70));g.setStroke(new BasicStroke(Math.max(1,s/360f)));
        for(int i=1;i<10;i++){g.drawLine(w*i/10,0,w*i/10,h);g.drawLine(0,h*i/10,w,h*i/10);}
        g.setColor(new Color(0,0,0,60));g.fillOval(w/2-s/3,h/2-s/3,2*s/3,2*s/3);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(Math.max(2,s/70f)));g.drawRect(s/28,s/28,w-s/14,h-s/14);
        g.drawOval(w/2-s/3,h/2-s/3,2*s/3,2*s/3);
        g.setFont(new Font("SansSerif",Font.BOLD,Math.max(14,s/3)));g.drawString(key,(w-g.getFontMetrics().stringWidth(key))/2,h/2+s/14);
        g.setFont(new Font("SansSerif",Font.BOLD,Math.max(8,s/16)));String label=w+" × "+h;g.drawString(label,(w-g.getFontMetrics().stringWidth(label))/2,h/2+s/5);
        g.dispose();ImageIO.write(im,"png",file.toFile());
    }

    private static String source(Example sample, Map<String,int[]> sizes) {
        String name=sample.name();
        String indent=sample.box?"\t\t":"\t";
        StringBuilder body=new StringBuilder(indent+"media_gallery {\n");
        for(int i=0;i<sample.items.length();i++){
            String key=sample.items.substring(i,i+1);
            int[] size=sizes.get(key);
            body.append(indent).append("\tmedia(\"attachment://").append(key).append(".png\", description=\"")
                .append(name).append(" ").append(key).append(" ").append(size[0]).append("x").append(size[1]).append("\"")
                .append(i==0 && sample.spoiler?", spoiler=true":"").append(")\n");
        }
        body.append(indent).append("}\n");
        if(sample.wideText)body.append(indent).append("separator()\n").append(indent).append("text(\"Размеры галереи внутри широкой карточки. Проверка переноса текста и пропорций всех изображений в галерее.\")\n");
        int[] first=sizes.get(sample.items.substring(0,1));
        String title=sample.items.length()==1?first[0]+" × "+first[1]:sample.items.length()+" шт.";
        return "message "+name.replace("DCG","Dcg")+" {\n\ttext(\"-# "+name+" · "+(sample.box?"Карточка":"Галерея")+" · "+title+"\")\n"
                +(sample.box?"\tcontainer(color=hex(\"#5865F2\")) {\n"+body+"\t}\n":body)+"}\n";
    }

    private static void verify(Example sample, List<Attachments.Asset> images,int available,double[] expected) {
        if(expected==null)return;
        var grid=GalleryLayout.arrange(images,available-(sample.box?34:0));
        check(grid.cells().size()==images.size(),sample.name);
        int height=grid.height()-(images.size()==1?3:0);
        var first=grid.cells().getFirst();
        var last=grid.cells().getLast();
        int[] actual={grid.width(),height,first.width,first.height,last.width,last.height};
        for(int i=0;i<expected.length;i++)
            check(Math.abs(actual[i]-expected[i])<=1,sample.name+" at "+available+" #"+i+" "+actual[i]+" vs "+expected[i]);
        for(var cell:grid.cells()){
            check(cell.x>=0 && cell.y>=0 && cell.x+cell.width<=grid.width() && cell.y+cell.height<=height,
                    sample.name+" outside bounds "+cell);
            for(var other:grid.cells())if(other!=cell)check(!cell.intersects(other),sample.name+" overlap");
        }
    }

    static void run() throws Exception {
        var test=DcProtocol.JSON.fromJson(Files.readString(Path.of("src/test/resources/gallery.json")),Data.class);
        Path dir=Files.createDirectories(Path.of("build/gallery/fixtures"));
        Path attachments=Files.createDirectories(dir.resolve("attachments"));
        for(var entry:test.sizes.entrySet()){
            int[] size=entry.getValue();
            chart(attachments.resolve(entry.getKey()+".png"),entry.getKey(),size[0],size[1]);
        }
        var collection=new StringBuilder();
        for(var sample:test.cases){
            String dc=source(sample,test.sizes);
            if (collection.isEmpty()) collection.append(dc.stripTrailing()).append(" // Переключайте примеры Dcg01–Dcg24 в списке над превью.\n");
            else collection.append("\n").append(dc);
            Files.writeString(dir.resolve(sample.name+".dc"),dc);
            var result=evaluate(dc);
            check(result.problems().isEmpty(),result.problems());
            var urls=Attachments.urls(result.data());
            var bundle=Attachments.load(List.of(attachments),urls);
            var images=new ArrayList<Attachments.Asset>();
            for(var url:urls){
                var asset=bundle.assets().get(url);
                var size=test.sizes.get(url.substring(Attachments.PREFIX.length(),url.length()-4));
                check(asset.width()==size[0] && asset.height()==size[1],sample.name+" lost original dimensions");
                images.add(asset);
            }
            verify(sample,images,600,sample.full);
            verify(sample,images,498,sample.narrow);
            verify(sample,images,328,sample.slim);
            testFallback(result,bundle);
            for(boolean phone:List.of(false,true))
                Files.writeString(dir.resolve(sample.name+(phone?"-mobile":"")+".html"),
                        Preview.html(result,phone,2,0,bundle.assets()));
        }
        check(change(collection.toString(),true).load(null,Map.of()).names().size()==test.cases.size(),"gallery templates");
        Files.writeString(dir.resolve("MediaGallery.dc"),collection);
    }
}
