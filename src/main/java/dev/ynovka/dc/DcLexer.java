package dev.ynovka.dc;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import static dev.ynovka.dc.DcTypes.*;

final class DcLexer extends LexerBase {
    private CharSequence buffer;
    private int start, end, limit;
    private IElementType token;

    public void start(CharSequence text, int offset, int last, int state) {
        buffer = text;
        end = offset;
        limit = last;
        advance();
    }

    static boolean letter(char c) { return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z'; }
    static boolean digit(char c) { return c >= '0' && c <= '9'; }
    static boolean identifierPart(char c) { return letter(c) || digit(c) || c == '_'; }

    private char peek() { return end < limit ? buffer.charAt(end) : 0; }

    public void advance() {
        start = end;
        token = start == limit ? null : read(buffer.charAt(end++));
    }

    private IElementType read(char c) {
        if (Character.isWhitespace(c)) {
            while (Character.isWhitespace(peek())) end++;
            return TokenType.WHITE_SPACE;
        }
        if (c == '/' && peek() == '/') {
            int prev = start - 1;
            while (prev >= 0 && (buffer.charAt(prev) == ' ' || buffer.charAt(prev) == '\t')) prev--;
            while (end < limit && peek() != '\n' && peek() != '\r') end++;
            return prev >= 0 && buffer.charAt(prev) != '\n' && buffer.charAt(prev) != '\r'
                    ? COMMENT : TokenType.BAD_CHARACTER;
        }
        if (c == '"') {
            if (DcStrings.triple(buffer,start,limit)) {
                int close=DcStrings.end(buffer,start,limit);
                end=close<0 ? limit : close;
                return STRING;
            }
            while (end < limit && peek() != '\n') {
                char next = buffer.charAt(end++);
                if (next == '"') return STRING;
                if (next == '\\' && end < limit && peek() != '\n') end++;
            }
            return TokenType.BAD_CHARACTER;
        }
        if (letter(c) || c == '_') {
            while (identifierPart(peek())) end++;
            return switch (buffer.subSequence(start, end).toString()) {
                case "component" -> {
                    // Contextual keyword, also legal as a parameter or field.
                    int next = end;
                    while (next < limit && Character.isWhitespace(buffer.charAt(next))) next++;
                    yield next < limit && Character.isUpperCase(buffer.charAt(next)) ? COMPONENT : IDENT;
                }
                case "message" -> MESSAGE;
                case "modal" -> MODAL;
                case "if" -> IF;
                case "else" -> ELSE;
                case "struct" -> STRUCT;
                case "const" -> CONST;
                case "for" -> FOR;
                case "in" -> IN;
                default -> IDENT;
            };
        }
        if (digit(c) || c=='-' && digit(peek())) {
            while (digit(peek())) end++;
            if (peek()=='.' && end+1<limit && digit(buffer.charAt(end+1))) {
                end++;
                while (digit(peek())) end++;
            }
            if (peek()=='e' || peek()=='E') {
                int exponent=end++;
                if (peek()=='-' || peek()=='+') end++;
                if (!digit(peek())) end=exponent;
                else while (digit(peek())) end++;
            }
            return NUMBER;
        }
        return switch (c) {
            case '!' -> BANG; case '.' -> DOT; case '{' -> LB; case '}' -> RB;
            case '(' -> LP; case ')' -> RP;
            case '[' -> LS; case ']' -> RS;
            case '<' -> LT; case '>' -> GT;
            case ',' -> COMMA; case ':' -> COLON;
            case '=' -> EQ;
            default -> TokenType.BAD_CHARACTER;
        };
    }

    public int getState() { return 0; }
    public IElementType getTokenType() { return token; }
    public int getTokenStart() { return start; }
    public int getTokenEnd() { return end; }
    public CharSequence getBufferSequence() { return buffer; }
    public int getBufferEnd() { return limit; }
}
