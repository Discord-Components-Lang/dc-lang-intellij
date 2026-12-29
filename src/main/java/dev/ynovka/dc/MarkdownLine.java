package dev.ynovka.dc;

import java.util.regex.Pattern;

/** Block prefixes used by both measurement and painting in the Swing preview. */
record MarkdownLine(String text, String heading, String marker, boolean quote, boolean outerQuote) {
    private static final Pattern PREFIX=Pattern.compile("(#{1,3}|-#|>|[0-9]{1,9}\\.|[-*]) ");

    static MarkdownLine parse(String line, boolean fenced) {
        String heading="", marker="";
        boolean quote=false, outerQuote=false;
        var prefix=PREFIX.matcher(line);
        int start=0;
        while (!fenced && prefix.region(start,line.length()).lookingAt()) {
            String token=prefix.group(1);
            if (token.equals(">")) {
                if (quote) break;
                quote=true;
                outerQuote=marker.isEmpty();
            } else if (token.contains("#")) {
                if (!heading.isEmpty()) break;
                heading=token;
            } else {
                if (!marker.isEmpty()) break;
                marker=token;
            }
            start=prefix.end();
        }
        return new MarkdownLine(line.substring(start),heading,marker,quote,outerQuote);
    }

    boolean numbered() { return marker.endsWith("."); }
    boolean bullet() { return !marker.isEmpty() && !numbered(); }
    boolean bold() { return heading.startsWith("#") || text.startsWith("**"); }
    int size(boolean compact) {
        return switch (heading) {
            case "#" -> 22;
            case "##" -> 18;
            case "###" -> 16;
            case "-#" -> 11;
            default -> compact && !quote ? 14 : 16;
        };
    }
}
