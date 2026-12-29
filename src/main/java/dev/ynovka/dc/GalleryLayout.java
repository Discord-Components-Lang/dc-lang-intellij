package dev.ynovka.dc;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import static java.lang.Math.*;
import static dev.ynovka.dc.Attachments.Asset;

/** Swing equivalent of the responsive gallery rows in preview.html. */
record GalleryLayout(int width, int height, List<Rectangle> cells) {
    private static final int GAP=4;

    private static int px(double value) { return max(1,(int)round(value)); }

    static int coverHeight(Asset image,int width) {
        int w=image.width(), h=image.height();
        return px(width*(double)min(h>0?h:350,350)/min(w>0?w:600,600));
    }

    private static double pairHeight(Asset image,double width) {
        int w=image.width(), h=image.height();
        return width*min(h>0?h:298,298)/min(w>0?w:298,298);
    }

    static GalleryLayout arrange(List<Asset> images,int available) {
        int count=images.size();
        if(count==0) return new GalleryLayout(0,0,List.of());
        var first=images.getFirst();
        int w=first.width(), h=first.height();
        int width=clamp(available,16,600);
        if(count==1) {
            double scale=w>0 && h>0?min(1,min(600.0/w,350.0/h)):0;
            int fullWidth=scale>0?px(w*scale):240;
            int fullHeight=scale>0?px(h*scale):160;
            width=min(width,fullWidth);
            int height=px(width*(double)fullHeight/fullWidth);
            return new GalleryLayout(width,height+3,List.of(new Rectangle(0,0,width,height)));
        }
        if(count<=3) {
            int largest=images.stream().mapToInt(Asset::width).max().orElse(0);
            width=min(width,2*(largest>0?largest:256)+GAP);
        }
        var cells=new ArrayList<Rectangle>(count);
        if(count==3) {
            double right=(width-GAP)/3.0;
            int left=px(2*right);
            double tall=2*right*min(h>0?h:256,350)/min(w>0?w:256,397);
            double small=0;
            for(var side:images.subList(1,3))
                small=max(small,right*min(side.height()>0?side.height():173,173)/min(side.width()>0?side.width():198.5,198.5));
            int height=min(350,px(max(tall,2*small+GAP)));
            cells.add(new Rectangle(0,0,left,height));
            for(int i=0;i<2;i++) cells.add(new Rectangle(left+GAP,i*(height+GAP)/2,width-left-GAP,(height-GAP+i)/2));
            return new GalleryLayout(width,height,cells);
        }
        // Except for the 2×2 layout, complete the mosaic with rows of three.
        int top=0;
        if(count==4 || count%3==2) {
            double half=(width-GAP)/2.0;
            int row=count==4?px(half*173/298):
                    min(280,px(max(pairHeight(first,half),pairHeight(images.get(1),half))));
            for(int i=0;i<(count==4?2:1);i++) {
                cells.add(new Rectangle(0,top,px(half),row));
                cells.add(new Rectangle(px(half)+GAP,top,width-px(half)-GAP,row));
                top+=row+GAP;
            }
        } else if(count%3==1) {
            int row=min(280,coverHeight(first,width));
            cells.add(new Rectangle(0,0,width,row));
            top=row+GAP;
        } else width=min(width,599);
        double square=min(197,(width-2*GAP)/3.0);
        double y=top;
        while(cells.size()<count) {
            for(int col=0;col<3;col++) {
                int x=(int)round(col*(width+GAP)/3.0);
                cells.add(new Rectangle(x,(int)round(y),min(px(square),width-x),px(y+square)-(int)round(y)));
            }
            y+=square+GAP;
        }
        return new GalleryLayout(width,px(y-GAP),cells);
    }
}
