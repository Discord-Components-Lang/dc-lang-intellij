package dev.ynovka.dc;

import javax.swing.*;
import java.awt.*;
import java.awt.font.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.awt.geom.RoundRectangle2D;
import java.text.AttributedString;
import java.util.List;
import java.util.Map;
import static dev.ynovka.dc.DcProtocol.*;

/** A local view of the evaluated payload while Chromium is unavailable. */
final class NativePreview extends JPanel {
    final JButton open = new JButton("Открыть в браузере");
    private final JLabel statusText = new JLabel("  Резервное превью");
    private final Sheet sheet = new Sheet();
    private final JScrollPane scroll = new JScrollPane(sheet);

    private final Timer relativeClock=new Timer(1000,event->sheet.repaint());

    @Override public void addNotify() {
        super.addNotify();
        if (sheet.relative) relativeClock.start();
    }

    @Override public void removeNotify() {
        relativeClock.stop();
        super.removeNotify();
    }

    NativePreview() {
        super(new BorderLayout());
        setName("Discord local");
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll);
        var status = new JPanel(new BorderLayout());
        statusText.setToolTipText("JCEF недоступен или ещё запускается. Полное превью можно открыть в браузере.");
        status.add(statusText);
        status.add(open, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
    }

    void display(Result result, boolean phone, int theme) {
        display(result,phone,theme,Attachments.Bundle.EMPTY);
    }

    void display(Result result, boolean phone, int theme, Attachments.Bundle attachments) {
        display(result,phone,theme,attachments,EmojiArt.pictures(EmojiArt.used(result==null?null:result.data())));
    }

    void display(Result result, boolean phone, int theme, Attachments.Bundle attachments,Map<String,BufferedImage> icons) {
        sheet.reset();
        sheet.icons=icons;
        sheet.attachments=attachments;
        sheet.data = result;
        sheet.phone = phone;
        sheet.colors = THEMES[theme];
        sheet.setBackground(sheet.colors.base);
        open.setEnabled(result != null);
        sheet.repaint();
    }

    private record Colors(Color base, Color box, Color text, Color muted) {
        Colors(int base, int box, int text, int muted) {
            this(new Color(base),new Color(box),new Color(text),new Color(muted));
        }
    }
    private static final Colors[] THEMES = {
        new Colors(0xfbfbfb,0xffffff,0x2e2e34,0x595a63),
        new Colors(0x36373e,0x393a41,0xf3f3f4,0xc5c6ca),
        new Colors(0x202024,0x242429,0xefeff1,0xabacb2),
        new Colors(0x000000,0x0a0a0c,0xd4d5d8,0x96979e)
    };
    private static final Color BLUE = new Color(0x5865f2);
    private static final Color BORDER = new Color(151,151,159,55);

    private final class Sheet extends JPanel implements Scrollable {
        private final Map<Rectangle,Runnable> controls = new LinkedHashMap<>();
        private final Map<Map<String,Object>,Boolean> expanded = new IdentityHashMap<>();
        private JPopupMenu menu;
        private boolean measuring,relative;
        private Map<String,BufferedImage> icons=Map.of();
        private Attachments.Bundle attachments = Attachments.Bundle.EMPTY;
        private final java.util.Set<Map<String,Object>> revealed=java.util.Collections.newSetFromMap(new IdentityHashMap<>());

        Sheet() {
            var mouse = new MouseAdapter() {
                private Runnable action(MouseEvent e) {
                    for (var entry : controls.entrySet())
                        if (entry.getKey().contains(e.getPoint())) return entry.getValue();
                    return null;
                }
                public void mouseMoved(MouseEvent e) {
                    setCursor(action(e)==null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
                public void mouseClicked(MouseEvent e) {
                    var action = action(e);
                    if (action != null && SwingUtilities.isLeftMouseButton(e)) action.run();
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        void reset() {
            controls.clear();
            expanded.clear();
            revealed.clear();
            if (menu != null) { menu.setVisible(false); menu=null; }
            statusText.setText("  Резервное превью");
        }

        private void showMenu(Map<String,Object> c,int x,int y) {
            menu = new JPopupMenu();
            for (var section : list(c.get("groups"))) {
                var group = obj(section);
                if (menu.getComponentCount() > 0) menu.addSeparator();
                if (group.containsKey("label")) {
                    var heading = new JLabel();
                    heading.putClientProperty("html.disable",true);
                    heading.setText(str(group,"label"));
                    heading.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
                    heading.setForeground(colors.muted);
                    menu.add(heading);
                }
                for (var item : list(group.get("components"))) {
                    var a = obj(item);
                    var entry = new JMenuItem();
                    entry.putClientProperty("html.disable",true);
                    boolean link = integer(a,"style",1)==3;
                    String emoji = str(obj(a.get("emoji")),"name");
                    if(icons.containsKey(emoji))entry.setIcon(new ImageIcon(icons.get(emoji).getScaledInstance(18,18,Image.SCALE_SMOOTH)));
                    entry.setText((emoji.isEmpty()||entry.getIcon()!=null?"":emoji+" ")+str(a,"label")+(link?"  ↗":""));
                    entry.setEnabled(!Boolean.TRUE.equals(a.get("disabled")));
                    if (integer(a,"style",1)==2) entry.setForeground(new Color(0xe2525a));
                    String target = str(a,link?"url":"custom_id");
                    String hint = (link?"Ссылка · ":"Действие · ")+(target.isBlank()?"Укажите "+(link?"url":"custom_id"):target);
                    entry.setToolTipText(a.containsKey("description")?" "+str(a,"description"):hint);
                    entry.addActionListener(event -> statusText.setText("  "+hint));
                    menu.add(entry);
                }
            }
            if (menu.getComponentCount()==0) {
                statusText.setText("  Добавьте group с menu_action_item");
            } else menu.show(this,x,y);
        }

        private Result data;
        private Colors colors=THEMES[2];
        private boolean phone;
        private int height;
        private Graphics2D g;

        public Dimension getPreferredSize() { return new Dimension(100,height); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r,int o,int d) { return 24; }
        public int getScrollableBlockIncrement(Rectangle r,int o,int d) { return Math.max(24,r.height-24); }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return getParent()!=null && height<getParent().getHeight(); }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            g=(Graphics2D)graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                controls.clear();
                relative=false;
                int h=draw()+20;
                if (relative && isShowing()) relativeClock.start();
                else relativeClock.stop();
                if (height!=h) { height=h; revalidate(); }
            } finally { g.dispose(); g=null; }
        }

        private int draw() {
            int w=Math.min(getWidth(),phone?390:740), x=(getWidth()-w)/2, y=18;
            if (data==null) return line("Объявите message или modal для превью",x+12,y,w-24,14,false,colors.muted);
            boolean modal=!data.rendered().containsKey("flags");
            if (modal) {
                w=Math.max(50,Math.min(w-64,430));
                x=(getWidth()-w)/2;
                g.setColor(new Color(0x738acd));
                g.fillOval(x,y+3,24,24);
                line("×",x+w-18,y,18,22,false,colors.muted);
                y=line(str(data.rendered(),"title"),x+36,y,w-60,22,true,colors.text)+24;
                String notice="Эта форма будет получена приложением Component. Не указывайте свои пароли и прочую конфиденциальную информацию.";
                int start=y;
                y=line(notice,x+36,y+12,w-48,13,false,colors.text)+12;
                g.setColor(new Color(234,168,45,24));
                g.fillRoundRect(x,start,w,y-start,16,16);
                g.setColor(new Color(0xaa791c));
                g.drawRoundRect(x,start,w,y-start,16,16);
                line("⚠",x+10,start+11,20,16,false,new Color(0xeaa82d));
                y+=20;
            } else {
                if (w>310) {
                    int size=phone?36:40;
                    pill("C",x+(phone?12:20),y,size,size,BLUE,Color.WHITE,18);
                    int left=phone?58:80;
                    x+=left; w-=left+(phone?12:30);
                } else { x+=10; w-=20; }
                line("Component",x,y,w,15,true,colors.text);
                int labelWidth=g.getFontMetrics(font(15,true)).stringWidth("Component");
                pill("БОТ",x+labelWidth+7,y+3,31,16,BLUE,Color.WHITE,10);
                y+=24;
            }
            w=Math.max(w,50);
            if(modal) {
                for(var field:list(data.rendered().get("components"))) y=component(obj(field),x,y,w,false)+24;
                int width=(w-8)/2;
                pill("Отмена",x,y,width,40,BORDER,colors.text,14);
                pill("Отправить",x+width+8,y,width,40,BLUE,Color.WHITE,14);
                y+=54;
            } else y=stack(data.rendered().get("components"),x,y,w,false);
            for (Problem p : data.problems()) y=line(p.message(),x,y,w,13,false,new Color(0xe2525a))+4;
            return line(modal ? "Модальное окно" : data.count()+" / 40 компонентов",x,y+10,w,12,false,colors.muted);
        }

        private void box(int x,int y,int w,int h,Color fill) {
            g.setColor(fill); g.fillRoundRect(x,y,w,h,16,16);
            g.setColor(BORDER); g.drawRoundRect(x,y,w,h,16,16);
        }

        private void pill(String s,int x,int y,int w,int h,Color bg,Color ink,int size) {
            int radius=s.equals("C") && w==h ? h : Math.min(16,h/2);
            g.setColor(bg);g.fillRoundRect(x,y,w,h,radius,radius);
            g.setColor(ink);g.setFont(font(size,true));
            var metrics=g.getFontMetrics();
            Shape clip=g.getClip();
            g.clipRect(x+3,y,Math.max(1,w-6),h);
            if(!s.isEmpty() && !icons.isEmpty()) {
                var layout=new TextLayout(styled(s,size,true).getIterator(),g.getFontRenderContext());
                layout.draw(g,x+Math.max(6,(w-layout.getAdvance())/2),y+(h+metrics.getAscent()-metrics.getDescent())/2);
            } else g.drawString(s,x+Math.max(6,(w-metrics.stringWidth(s))/2),y+(h+metrics.getAscent()-metrics.getDescent())/2);
            g.setClip(clip);
        }

        private Font font(int size,boolean bold) {
            return getFont().deriveFont(bold?Font.BOLD:Font.PLAIN,(float)size);
        }

        private List<?> markupSpans=List.of();
        private String markupLine="";
        private int markupOffset;

        private AttributedString styled(String s,int size,boolean bold) {
            var runs=new LinkedHashMap<Integer,BufferedImage>();
            var plain=new StringBuilder();
            int prev=0;
            if(!icons.isEmpty()) {
                var glyphs=EmojiArt.GRAPHEME.matcher(s);
                while(glyphs.find()) {
                    var image=icons.get(glyphs.group());
                    if (image==null) continue;
                    plain.append(s,prev,glyphs.start());
                    runs.put(plain.length(),image);
                    plain.append('\ufffc');
                    prev=glyphs.end();
                }
            }
            String body=plain.append(s,prev,s.length()).toString();
            var text=new AttributedString(body);
            text.addAttribute(TextAttribute.FONT,font(size,bold));
            int width=(int)Math.round(1.375*size);
            for (var entry:runs.entrySet()) {
                var icon=new ImageGraphicAttribute(entry.getValue().getScaledInstance(width,width,Image.SCALE_SMOOTH),
                        GraphicAttribute.ROMAN_BASELINE,0,size+1);
                int i=entry.getKey();
                text.addAttribute(TextAttribute.CHAR_REPLACEMENT,icon,i,i+1);
            }
            for (Object item:markupSpans) {
                Span span=(Span)item;
                int start=Math.max(0,span.start()-markupOffset);
                int end=Math.min(markupLine.length(),span.end()-markupOffset);
                if (start>=end) continue;
                String fragment=markupLine.substring(start,end);
                int index=body.indexOf(fragment);
                if (index>=0)
                    text.addAttribute(TextAttribute.BACKGROUND,new Color(88,101,242,65),index,index+fragment.length());
            }
            String unknown="@неизвестный-пользователь";
            for(int i=body.indexOf(unknown);i>=0;i=body.indexOf(unknown,i+unknown.length())) {
                text.addAttribute(TextAttribute.FOREGROUND,colors==THEMES[0]?BLUE:new Color(0x829eff),i,i+unknown.length());
                text.addAttribute(TextAttribute.BACKGROUND,new Color(88,101,242,61),i,i+unknown.length());
            }
            return text;
        }

        private int line(String s,int x,int y,int w,int size,boolean bold,Color color) {
            if (s.isEmpty()) return y+size+4;
            var text=styled(s,size,bold).getIterator();
            var measure=new LineBreakMeasurer(text,g.getFontRenderContext());
            g.setColor(color);
            while (measure.getPosition()<text.getEndIndex()) {
                var layout=measure.nextLayout(Math.max(w,20));
                layout.draw(g,x,y+size);
                y+=Math.round(size*1.375f);
            }
            return y;
        }

        @SuppressWarnings("unchecked")
        private static Map<String,Object> obj(Object o) {
            return o instanceof Map<?,?> ? (Map<String,Object>)o : Map.of();
        }
        private static List<?> list(Object o) { return o instanceof List<?> l ? l : List.of(); }
        private static String str(Map<String,Object> c,String key) { return String.valueOf(c.getOrDefault(key,"")); }

        private int stack(Object children,int x,int y,int w,boolean compact) {
            boolean previousFold=false;
            for(Object child:list(children)) {
                var c=obj(child);
                boolean fold=integer(c,"type",0)==24;
                if(compact && previousFold && fold) y=foldDivider(x,y,w);
                y=component(c,x,y,w,compact)+8;
                previousFold=fold;
            }
            return y;
        }

        private int buttonWidth(Map<String,Object> c) {
            if(integer(c,"type",0)==25) return phone?40:32;
            return Math.max(38,g.getFontMetrics(font(13,true)).stringWidth(caption(c))+26);
        }
        private String caption(Map<String,Object> c) {
            String emoji=str(obj(c.get("emoji")),"name");
            int style=integer(c,"style",1);
            return (emoji.isEmpty()?"":emoji+" ")+(style==6?"Premium":str(c,"label"))+(style==5?"      ":"");
        }

        private int component(Map<String,Object> c,int x,int y,int w,boolean compact) {
            int type=integer(c,"type",0), h=phone?40:32;
            var children=c.get("components");
            if (Boolean.TRUE.equals(c.get("spoiler")) && !revealed.contains(c)) {
                if (!measuring) controls.put(new Rectangle(x,y,w,56),()->{revealed.add(c);repaint();});
                pill("СПОЙЛЕР",x,y,w,56,BORDER,colors.text,13);
                return y+56;
            }
            switch(type) {
                case 17 -> {
                    int pad=phone?13:17;
                    boolean hasGallery=list(children).stream().anyMatch(item->integer(obj(item),"type",0)==12);
                    int preferred=preferredWidth(children)+pad*2;
                    int width=Math.min(w,hasGallery?Math.min(600,preferred):Math.max(245,preferred));
                    // Measure on a clipped graphics context, then paint the background and contents once.
                    Shape clip=g.getClip();
                    g.clipRect(0,0,0,0);
                    measuring=true;
                    int bottom=stack(children,x+pad,y+pad,Math.max(28,width-pad*2),true)+pad-8;
                    measuring=false;
                    g.setClip(clip);
                    box(x,y,width,bottom-y,colors.box);
                    if(c.get("accent_color") instanceof Number rgb) {
                        g.clip(new RoundRectangle2D.Float(x,y,width,bottom-y,16,16));
                        g.setColor(new Color(rgb.intValue())); g.fillRect(x,y,4,bottom-y);
                        g.setClip(clip);
                    }
                    stack(children,x+pad,y+pad,Math.max(28,width-pad*2),true);
                    return bottom;
                }
                case 10 -> {
                    boolean previousQuote=false, previousNumber=false, previousBullet=false, fenced=false;
                    int offset=0;
                    for (String line:str(c,"content").split("\n",-1)) {
                        markupSpans=list(c.get("_content"));
                        markupLine=line;
                        markupOffset=offset;
                        offset+=line.length()+1;
                        if(line.startsWith("```")) {
                            fenced=!fenced;
                            previousQuote=previousNumber=previousBullet=false;
                            continue;
                        }
                        var block=MarkdownLine.parse(line,fenced);
                        if(previousBullet && !block.bullet()) y+=4;
                        if(block.bullet()) y+=previousQuote?16:4;
                        else if(block.numbered()) {
                            if(previousQuote) y+=16;
                            else if(previousNumber) y+=4;
                        }
                        previousQuote=block.quote() && block.marker().isEmpty();
                        previousNumber=block.numbered();
                        previousBullet=block.bullet();
                        int size=block.size(compact);
                        String s=block.text();
                        if(!fenced && s.contains(":R>"))relative=true;
                        if(!fenced) s=DiscordTimestamp.render(s).replace("**","").replace("__","")
                                .replaceAll("\\|\\|[^|]+\\|\\|","██████")
                                .replace("<@>","@неизвестный-пользователь").replace("`","");
                        int markerWidth=markerWidth(block,size);
                        int left=x+(block.outerQuote()?16:0);
                        if(block.bullet()) {
                            g.setColor(colors.text);
                            g.fillOval(left,y+(Math.round(size*1.375f)-5)/2,5,5);
                        } else if(block.numbered()) line(block.marker(),left,y,markerWidth,size,false,colors.text);
                        int top=y, inset=markerWidth+(block.quote()?16:0);
                        y=line(s,x+inset,y,w-inset,size,!fenced && block.bold(),block.heading().equals("-#")?colors.muted:colors.text);
                        if(block.quote()) {
                            g.setColor(colors==THEMES[3]?new Color(0x3f4148):BORDER);
                            g.fillRoundRect(x+(block.outerQuote()?0:markerWidth),top,4,y-top,4,4);
                        }
                    }
                    markupSpans=List.of();
                    return previousBullet?y+4:y;
                }
                case 1 -> {
                    int left=x;
                    for(Object child:list(children)) {
                        var button=obj(child);
                        if(!List.of(2,25).contains(integer(button,"type",0))) return component(button,x,y,w,compact);
                        int width=Math.min(buttonWidth(button),w);
                        if (left>x && left+width>x+w) { y+=h+8; left=x; }
                        component(button,left,y,width,compact);
                        left+=width+8;
                    }
                    return y+h;
                }
                case 25 -> {
                    int width=Math.min(w,buttonWidth(c));
                    pill("",x,y,width,h,BORDER,colors.text,13);
                    g.setColor(colors.text);
                    for(int dx=-5;dx<=5;dx+=5) g.fillOval(x+width/2+dx-1,y+h/2-1,3,3);
                    int top=y;
                    if(!measuring) controls.put(new Rectangle(x,y,width,h),()->showMenu(c,x,top+h+3));
                    return y+h;
                }
                case 2 -> {
                    var color=switch(integer(c,"style",2)) {
                        case 1,6 -> BLUE;
                        case 3 -> new Color(0x00863a);
                        case 4 -> new Color(0xd22d39);
                        default -> BORDER;
                    };
                    if(Boolean.TRUE.equals(c.get("disabled"))) color=BORDER;
                    int width=Math.min(w,buttonWidth(c));
                    pill(caption(c),x,y,width,h,color,color==BORDER?colors.text:Color.WHITE,13);
                    if (integer(c,"style",1)==5 && width>=34) {
                        var prev=g.getStroke();
                        g.setStroke(new BasicStroke(1.4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                        int left=x+width-26,top=y+h/2-7;
                        g.drawPolyline(new int[]{left+6,left,left,left+12,left+12},
                                new int[]{top+1,top+1,top+13,top+13,top+8},5);
                        g.drawPolyline(new int[]{left+9,left+13,left+13},new int[]{top,top,top+4},3);
                        g.drawLine(left+13,top,left+9,top+4);
                        g.setStroke(prev);
                    }
                    return y+h;
                }
                case 9 -> {
                    var side=obj(c.get("accessory"));
                    int width=side.isEmpty()?0:Math.min(w*45/100,integer(side,"type",0)==11?(phone?64:85):buttonWidth(side));
                    int bottom=width==0?y:component(side,x+w-width,y,width,compact);
                    for(Object t:list(children)) y=component(obj(t),x,y,Math.max(25,w-width-12),compact)+4;
                    return Math.max(y-4,bottom);
                }
                case 14 -> {
                    boolean large=integer(c,"spacing",1)==2;
                    if (large) y+=8;
                    if(!Boolean.FALSE.equals(c.get("divider"))) {g.setColor(BORDER); g.drawLine(x,y,x+w,y);y++;}
                    return y+(large?8:0);
                }
                case 11 -> {
                    tile(c,0,x,y,w,w);
                    return y+w;
                }
                case 12 -> {
                    var layout=gallery(c,w);
                    if (!measuring && !layout.cells().isEmpty()) {
                        var clip=g.getClip();
                        int height=layout.height()-(layout.cells().size()==1?3:0);
                        g.clip(new RoundRectangle2D.Float(x,y,layout.width(),height,16,16));
                        int index=0;
                        for(var cell:layout.cells())
                            tile(c,index++,x+cell.x,y+cell.y,cell.width,cell.height);
                        g.setClip(clip);
                    }
                    return y+layout.height();
                }
                case 13 -> {
                    int width=Math.min(w,432);
                    box(x,y,width,74,colors.box);
                    String url=str(obj(c.get("file")),"url");
                    var asset=attachments.assets().get(url);
                    if (!picture(url,x+14,y+17,40,40))
                        pill("T",x+17,y+17,30,40,new Color(0xd3d5ff),BLUE,16);
                    captionLines(url.replace(Attachments.PREFIX,""),x+62,y+17,width-78,true);
                    line(asset==null?"Вложение":asset.readableSize(),x+62,y+38,width-78,12,false,colors.muted);
                    return y+74;
                }
                case 18 -> {
                    var control=obj(c.get("component"));
                    String star=integer(control,"type",0)!=23 && !Boolean.FALSE.equals(control.get("required"))?" *":"";
                    y=line(str(c,"label")+star,x,y,w,16,true,colors.text)+8;
                    if(c.containsKey("description")) y=line(str(c,"description"),x,y,w,14,false,colors.muted)+8;
                    return component(obj(c.get("component")),x,y,w,true);
                }
                case 21,22,23 -> {
                    for(Object o:type==23?List.of(c):list(c.get("options"))) {
                        var option=obj(o);
                        boolean checked=Boolean.TRUE.equals(option.get("default"));
                        String mark=type==21?(checked?"◉":"○"):(checked?"☑":"☐");
                        y=line(mark+"  "+str(option,"label"),x,y,w,14,false,colors.text)+5;
                    }
                    return y;
                }
                case 24 -> {
                    var items=list(c.get("items"));
                    if (compact) return folds(items,x,y,w,true);
                    int width=Math.min(w,foldWidth(items)+34);
                    var clip=g.getClip();
                    g.clipRect(0,0,0,0);
                    measuring=true;
                    int bottom=folds(items,x+17,y+17,width-34,false)+17;
                    measuring=false;
                    g.setClip(clip);
                    box(x,y,width,bottom-y,colors.box);
                    folds(items,x+17,y+17,width-34,false);
                    return bottom;
                }
                case 28 -> {
                    box(x,y,w,40,colors.base);
                    int rgb=integer(c,"default",0);
                    g.setColor(c.containsKey("default") ? new Color(rgb) : BORDER);
                    g.fillRoundRect(x+12,y+10,20,20,8,8);
                    line(c.containsKey("default") ? String.format("#%06X",rgb) : "Выберите цвет",
                            x+40,y+8,w-72,16,false,colors.text);
                    line("⌄",x+w-25,y+5,20,18,false,colors.muted);
                    return y+40;
                }
                default -> {
                    String label=str(c,"placeholder");
                    if(type==4 && !str(c,"value").isBlank()) label=str(c,"value");
                    if (label.isBlank()) label=switch(type) {
                        case 4 -> str(c,"value");
                        case 19 -> "Выбрать файл";
                        case 5 -> "Выберите участника";
                        case 6 -> "Выберите роль";
                        case 7 -> "Участники и роли";
                        case 8 -> "Выберите канал";
                        default -> "Выберите вариант";
                    };
                    int height=type==4 && integer(c,"style",1)==2 ? 90:40;
                    box(x,y,w,height,BORDER);
                    line(label,x+10,y+9,w-34,13,false,colors.muted);
                    if(type!=4 && type!=19)line("⌄",x+w-20,y+8,18,14,false,colors.text);
                    return y+height;
                }
            }
        }

        private int foldWidth(List<?> items) {
            int width=60;
            for (var item : items) {
                var i=obj(item);
                width=Math.max(width,g.getFontMetrics(font(14,true)).stringWidth(str(i,"label"))+26);
                width=Math.max(width,g.getFontMetrics(font(12,false)).stringWidth(str(i,"description"))+26);
                width=Math.max(width,preferredWidth(i.get("components")));
            }
            return width;
        }

        private int captionLines(String text,int x,int y,int width,boolean label) {
            int lineHeight=label?18:16;
            g.setFont(font(label?14:12,label));
            g.setColor(label?colors.text:colors.muted);
            var metrics=g.getFontMetrics();
            text=text.replace('\n',' ');
            for(int rows=label?1:2;rows>0;rows--) {
                int end=text.length();
                String suffix=rows==1 && metrics.stringWidth(text)>width?"…":"";
                while(end>0 && metrics.stringWidth(text.substring(0,end)+suffix)>width)
                    end=text.offsetByCodePoints(end,-1);
                if (rows>1 && end<text.length() && text.lastIndexOf(' ',end)>0) end=text.lastIndexOf(' ',end);
                g.drawString(text.substring(0,end)+suffix,x,y+lineHeight-4);
                y+=lineHeight;
                if (end==text.length()) break;
                text=text.substring(end).stripLeading();
            }
            return y;
        }

        private int foldDivider(int x,int y,int w) {
            g.setColor(BORDER);
            g.drawLine(x,y,x+w-1,y);
            return y+9;
        }

        private int folds(List<?> items,int x,int y,int w,boolean compact) {
            boolean first=true;
            for(var item:items) {
                var i=obj(item);
                if (!first) y=foldDivider(x,y+8,w);
                first=false;
                int top=y;
                boolean open=expanded.getOrDefault(i,Boolean.TRUE.equals(i.get("expanded")));
                y=captionLines(str(i,"label"),x,y,w-26,true);
                if (i.containsKey("description")) y=captionLines(str(i,"description"),x,y,w-26,false);
                if (!measuring) controls.put(new Rectangle(x,top,w,y-top),()->{
                    expanded.put(i,!open);
                    repaint();
                });
                int cx=x+w-9,cy=(top+y)/2;
                var stroke=g.getStroke();
                g.setColor(colors.text);
                g.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                if(open)g.drawPolyline(new int[]{cx-6,cx,cx+6},new int[]{cy-2,cy+4,cy-2},3);
                else g.drawPolyline(new int[]{cx-2,cx+4,cx-2},new int[]{cy-6,cy,cy+6},3);
                g.setStroke(stroke);
                if(open)y=stack(i.get("components"),x,y+8,w,compact)-8;
            }
            return y;
        }

        private boolean picture(String url,int x,int y,int w,int h) {
            return picture(url,x,y,w,h,false,6,h);
        }

        private boolean picture(String url,int x,int y,int w,int h,boolean full,int radius,int frameHeight) {
            var image=attachments.pictures().get(url);
            if (image==null) return false;
            if (measuring) return true;
            double scale=Math.max(w/(double)image.getWidth(),frameHeight/(double)image.getHeight());
            int width=full?w:(int)Math.ceil(image.getWidth()*scale);
            int height=full?h:(int)Math.ceil(image.getHeight()*scale);
            var clip=g.getClip();
            g.clip(new RoundRectangle2D.Float(x,y,w,h,radius*2,radius*2));
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image,x+(w-width)/2,y+(h-height)/2,width,height,null);
            g.setClip(clip);
            return true;
        }

        private GalleryLayout gallery(Map<String,Object> c,int available) {
            var missing=new Attachments.Asset(0,null);
            var images=list(c.get("items")).stream()
                    .map(item->str(obj(obj(item).get("media")),"url"))
                    .map(url->attachments.assets().getOrDefault(url,missing)).toList();
            return GalleryLayout.arrange(images,available);
        }

        private void tile(Map<String,Object> c,int index,int x,int y,int w,int h) {
            var items=list(c.get("items"));
            var item=index<items.size()?obj(items.get(index)):c;
            boolean hidden=Boolean.TRUE.equals(item.get("spoiler")) && !revealed.contains(item);
            if(hidden && !measuring) controls.put(new Rectangle(x,y,w,h),()->{revealed.add(item);repaint();});
            String url=str(obj(item.get("media")),"url");
            var asset=attachments.assets().get(url);
            boolean cover=index==0 && items.size()>4 && items.size()%3==1;
            int frame=cover && asset!=null?GalleryLayout.coverHeight(asset,w):h;
            if(!hidden && picture(url,x,y,w,h,items.size()==1,items.isEmpty()?8:2,frame))return;
            pill(hidden?"СПОЙЛЕР":"▧",x,y,w,h,BORDER,colors.muted,hidden?11:18);
        }

        private int markerWidth(MarkdownLine block,int size) {
            if (block.numbered()) return g.getFontMetrics(font(size,false)).stringWidth(block.marker()+" ");
            return block.bullet()?16:0;
        }

        private int preferredWidth(Object children) {
            int preferred=0;
            for(Object o:list(children)) {
                var c=obj(o);
                switch(integer(c,"type",0)) {
                    case 10 -> {
                        boolean fenced=false;
                        for(String line:str(c,"content").split("\n")) {
                            if(line.startsWith("```")) { fenced=!fenced; continue; }
                            var block=MarkdownLine.parse(line,fenced);
                            int size=block.size(false);
                            int inset=markerWidth(block,size)+(block.quote()?16:0);
                            String text=fenced?block.text():DiscordTimestamp.render(block.text()).replace("**","");
                            preferred=Math.max(preferred,inset+g.getFontMetrics(font(size,!fenced && block.bold())).stringWidth(text));
                        }
                    }
                    case 9 -> preferred=Math.max(preferred,preferredWidth(c.get("components"))+12+
                            (integer(obj(c.get("accessory")),"type",0)==11?85:buttonWidth(obj(c.get("accessory")))));
                    case 1 -> {
                        int row=0;
                        for(Object child:list(c.get("components"))) {
                            var button=obj(child);
                            row+=List.of(2,25).contains(integer(button,"type",0))?buttonWidth(button)+8:366;
                        }
                        preferred=Math.max(preferred,row-8);
                    }
                    case 12 -> preferred=Math.max(preferred,gallery(c,600).width());
                    case 13 -> preferred=Math.max(preferred,432);
                    case 24 -> preferred=Math.max(preferred,foldWidth(list(c.get("items"))));
                }
            }
            return preferred;
        }
    }
}
