package dev.ynovka.dc;

import java.time.*;
import java.time.format.*;
import java.util.Locale;
import java.util.regex.Pattern;

final class DiscordTimestamp {
    static final String STYLES="tTdDfFsSR";
    private static final String TAG="<t:(-?\\d{1,13})(?::(["+STYLES+"]))?>";
    private static final Pattern TOKENS=Pattern.compile("(\\x60+).*?\\1|"+TAG);
    private static final Pattern STYLE_PREFIX=Pattern.compile("<t:(-?\\d{1,13}):([a-zA-Z]?)$");
    private static final long[] UNITS={1,60,3600,86400,604800,2629800,31557600};
    private static final String[] EN={"second","minute","hour","day","week","month","year"};
    private static final String[][] RU={
            {"секунду","секунды","секунд"},{"минуту","минуты","минут"},{"час","часа","часов"},
            {"день","дня","дней"},{"неделю","недели","недель"},{"месяц","месяца","месяцев"},{"год","года","лет"}
    };

    record Prefix(long seconds,String style) {}

    static Prefix prefix(String before) {
        var match=STYLE_PREFIX.matcher(before);
        if (!match.find() || Emoji.prefix(before.substring(0,match.start())+":")==null) return null;
        return new Prefix(Long.parseLong(match.group(1)),match.group(2));
    }

    static String render(String line) {
        if (!line.contains("<t:")) return line;
        var tokens=TOKENS.matcher(line);
        var out=new StringBuilder();
        int last=0;
        while (tokens.find()) {
            if (tokens.group(1)!=null) continue;
            long seconds=Long.parseLong(tokens.group(2));
            if (!valid(seconds)) continue;
            char style=tokens.group(3)==null?'f':tokens.group(3).charAt(0);
            out.append(line,last,tokens.start()).append(format(seconds,style));
            last=tokens.end();
        }
        return out.append(line,last,line.length()).toString();
    }

    static boolean valid(long seconds) { return Math.abs(seconds)<=8_640_000_000_000L; }

    static String format(long seconds,char style) {
        Locale locale=Locale.getDefault(Locale.Category.FORMAT);
        if (style=='R') return relative(seconds-Instant.now().getEpochSecond(),locale);
        var date=switch(style) {
            case 't','T' -> null;
            case 'd','s','S' -> FormatStyle.SHORT;
            case 'F' -> FormatStyle.FULL;
            default -> FormatStyle.LONG;
        };
        var time=switch(style) {
            case 'd','D' -> null;
            case 'T','S' -> FormatStyle.MEDIUM;
            default -> FormatStyle.SHORT;
        };
        var formatter=new DateTimeFormatterBuilder().appendLocalized(date,time).toFormatter(locale);
        return formatter.format(Instant.ofEpochSecond(seconds).atZone(ZoneId.systemDefault()));
    }

    static String relative(long delta,Locale locale) {
        long distance=Math.abs(delta);
        int i=UNITS.length-1;
        while(i>0 && distance<UNITS[i]) i--;
        long n=Math.round((double)distance/UNITS[i]);
        if (locale.getLanguage().equals("ru")) {
            int form=n%100>=11 && n%100<=14 ? 2 : n%10==1 ? 0 : n%10>=2 && n%10<=4 ? 1 : 2;
            String value=n+" "+RU[i][form];
            return delta>0 ? "через "+value : value+" назад";
        }
        String value=n+" "+EN[i]+(n==1?"":"s");
        return delta>0 ? "in "+value : value+" ago";
    }
}
