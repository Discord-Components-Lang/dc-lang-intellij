package dev.ynovka.dc;

import com.google.gson.JsonParseException;
import java.util.regex.Pattern;

final class DcStrings {
    static final String TRIPLE = "\"\"\"";
    private static final Pattern LEADING = Pattern.compile("(?m)^[ \\t]+");

    static boolean triple(CharSequence s,int start,int limit) {
        return start>=0 && start+3<=limit && s.charAt(start)=='"' && s.charAt(start+1)=='"' && s.charAt(start+2)=='"';
    }

    // Consume escapes in pairs so an escaped quote cannot terminate a multiline string.
    static int end(CharSequence s,int start,int limit) {
        for(int i=start+3;i<limit;i++) {
            if (s.charAt(i)=='\\') i++;
            else if (triple(s,i,limit)) return i+3;
        }
        return -1;
    }

}
