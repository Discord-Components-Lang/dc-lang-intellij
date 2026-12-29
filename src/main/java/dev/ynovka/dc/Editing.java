package dev.ynovka.dc;

import com.intellij.lang.*;
import com.intellij.lang.annotation.*;
import com.intellij.lang.folding.*;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.*;
import com.intellij.openapi.project.*;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.tree.IElementType;
import java.util.*;
import static dev.ynovka.dc.DcTypes.*;

import static com.intellij.openapi.editor.DefaultLanguageHighlighterColors.*;

public final class Editing {
    public static final class Colors extends SyntaxHighlighterFactory {
        public SyntaxHighlighter getSyntaxHighlighter(Project p, VirtualFile f) {
            return new SyntaxHighlighterBase() {
                public Lexer getHighlightingLexer() { return new DcLexer(); }
                public TextAttributesKey[] getTokenHighlights(IElementType t) {
                    if (t == MESSAGE || t == MODAL || t == FOR || t == IN || t == IF || t == ELSE || t == STRUCT || t == CONST) return pack(KEYWORD);
                    if (t == COMMENT) return pack(LINE_COMMENT);
                    if (t == DcTypes.STRING) return pack(com.intellij.openapi.editor.DefaultLanguageHighlighterColors.STRING);
                    if (t == DcTypes.NUMBER) return pack(com.intellij.openapi.editor.DefaultLanguageHighlighterColors.NUMBER);
                    if (t == LB || t == RB) return pack(BRACES);
                    if (t == LP || t == RP) return pack(PARENTHESES);
                    if (t == LS || t == RS) return pack(BRACKETS);
                    if (t == TokenType.BAD_CHARACTER) return pack(com.intellij.openapi.editor.HighlighterColors.BAD_CHARACTER);
                    return pack(null);
                }
            };
        }
    }

    public static final class Comments implements Commenter {
        public String getLineCommentPrefix() { return "//"; }
        public String getBlockCommentPrefix() { return null; }
        public String getBlockCommentSuffix() { return null; }
        public String getCommentedBlockCommentPrefix() { return null; }
        public String getCommentedBlockCommentSuffix() { return null; }
    }

    public static final class Braces implements PairedBraceMatcher {
        public BracePair[] getPairs() {
            return new BracePair[] { new BracePair(LB,RB,true), new BracePair(LP,RP,false), new BracePair(LS,RS,false) };
        }
        public boolean isPairedBracesAllowedBeforeType(IElementType left, IElementType next) { return true; }
        public int getCodeConstructStart(PsiFile file, int offset) { return offset; }
    }

}
