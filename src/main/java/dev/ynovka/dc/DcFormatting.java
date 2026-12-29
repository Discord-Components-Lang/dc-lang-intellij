package dev.ynovka.dc;

import com.intellij.codeInsight.AutoPopupController;
import com.intellij.codeInsight.lookup.LookupManager;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.editor.actionSystem.EditorActionManager;
import com.intellij.codeInsight.editorActions.CopyPastePreProcessor;
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate;
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.editor.*;
import com.intellij.openapi.editor.actionSystem.EditorActionHandler;
import com.intellij.openapi.project.*;
import com.intellij.openapi.util.Ref;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.codeStyle.CodeStyleSettings;
import com.intellij.psi.codeStyle.FileIndentOptionsProvider;
import com.intellij.psi.codeStyle.CommonCodeStyleSettings.IndentOptions;
import java.util.regex.Pattern;
import static dev.ynovka.dc.DcTypes.*;

public final class DcFormatting {
    private static boolean dc(PsiFile file) { return file.getLanguage() == DcLanguage.INSTANCE; }
    private static final Pattern LEADING = Pattern.compile("(?m)^[ \\t]+");

    static String tabs(String s) {
        return LEADING.matcher(s).replaceAll(m -> m.group().replace("    ", "\t"));
    }

    static String indent(CharSequence text, int start) {
        int i = start;
        while (i < text.length() && horizontal(text.charAt(i))) i++;
        return tabs(text.subSequence(start, i).toString());
    }

    private static boolean horizontal(char c) { return c == ' ' || c == '\t'; }

    public static final class Options extends FileIndentOptionsProvider {
        @Override public IndentOptions getIndentOptions(Project p, CodeStyleSettings settings, VirtualFile f) {
            if (f == null || f.getFileType() != DcLanguage.FileType.INSTANCE) return null;
            var options = new IndentOptions();
            options.USE_TAB_CHARACTER = true;
            options.INDENT_SIZE = options.CONTINUATION_INDENT_SIZE = options.TAB_SIZE = 4;
            options.setOverrideLanguageOptions(true);
            return options;
        }
        @Override public boolean useOnFullReformat() { return true; }
    }

    public static final class Paste implements CopyPastePreProcessor {
        public String preprocessOnCopy(PsiFile f, int[] starts, int[] ends, String s) { return null; }
        public String preprocessOnPaste(Project project, PsiFile f, Editor e, String s, RawText raw) {
            if (!dc(f)) return s;
            Document doc = e.getDocument();
            int pos = e.getCaretModel().getOffset();
            int start = doc.getLineStartOffset(doc.getLineNumber(pos));
            if (doc.getCharsSequence().subSequence(start,pos).toString().isBlank()) return tabs(s);
            int next = s.indexOf('\n') + 1;
            return next == 0 ? s : s.substring(0,next) + tabs(s.substring(next));
        }
    }

    record Split(int start, int end, String replacement, int caret) {}

    static Split split(CharSequence text, int line, int pos) {
        var lexer = new DcLexer();
        lexer.start(text);
        while (lexer.getTokenType()!=null && lexer.getTokenEnd()<pos) lexer.advance();
        if (lexer.getTokenType()==STRING && DcStrings.triple(text,lexer.getTokenStart(),text.length())) {
            int open=lexer.getTokenStart(), end=DcStrings.end(text,open,text.length());
            if (pos>=open+3 && (end<0 || pos<=end-3)) {
                boolean first=pos==open+3;
                String base=indent(text,line);
                String inner="\n"+base+(first?"\t":"");
                String tail="";
                int right=pos;
                if (first && end<0) {
                    // A completion template such as text("") may already have supplied a closing quote.
                    while(right<text.length() && right<pos+2 && text.charAt(right)=='"') right++;
                    if (right<text.length() && !Character.isWhitespace(text.charAt(right))
                            && "),]}".indexOf(text.charAt(right))<0) right=pos;
                    tail="\n"+base+DcStrings.TRIPLE;
                } else if (first && pos==end-3) tail="\n"+base;
                return new Split(pos,right,inner+tail,pos+inner.length());
            }
            return null;
        }
        int left = pos, right = pos;
        while (left > line && horizontal(text.charAt(left-1))) left--;
        while (right < text.length() && horizontal(text.charAt(right))) right++;
        if (left <= line || "{([".indexOf(text.charAt(left-1)) < 0) return null;
        if (left<pos && lexer.getTokenStart()>=left) {
            lexer.start(text,line,text.length(),0);
            while (lexer.getTokenType()!=null && lexer.getTokenEnd()<left) lexer.advance();
        }
        var type = lexer.getTokenType();
        if (type != LB && type != LP && type != LS) return null;
        char close = type == LB ? '}' : type == LP ? ')' : ']';
        String base = indent(text,line);
        String inner = "\n" + base + "\t";
        String tail = right < text.length() && text.charAt(right) == close ? "\n" + base : "";
        return new Split(left, right, inner + tail, left + inner.length());
    }

    static void popup(Editor e) {
        if (e.getProject() != null && !e.isDisposed())
            AutoPopupController.getInstance(e.getProject()).scheduleAutoPopup(e);
    }

    static void childPopup(Editor editor) {
        var project = editor.getProject();
        if (project == null || editor.isDisposed()) return;
        var doc = editor.getDocument();
        int offset = editor.getCaretModel().getOffset();
        int line = doc.getLineNumber(offset);
        if (line == 0 || !doc.getCharsSequence().subSequence(doc.getLineStartOffset(line),offset).toString().isBlank()) return;
        int prev = doc.getLineEndOffset(line-1);
        while (prev > 0 && horizontal(doc.getCharsSequence().charAt(prev-1))) prev--;
        if (prev == 0 || "{)}".indexOf(doc.getCharsSequence().charAt(prev-1)) < 0) return;
        AutoPopupController.getInstance(project).scheduleAutoPopup(editor, file -> {
            if (editor.isDisposed() || editor.getCaretModel().getOffset() != offset || !dc(file)) return false;
            var leaf = file.findElementAt(offset-1);
            return leaf != null;
        });
    }

    /** Only an untouched child suggestion on a fresh line yields to a second Enter. */
    public static final class Choose extends EditorActionHandler implements DumbAware {
        private final EditorActionHandler original;

        public Choose(EditorActionHandler original) {
            super(original.runForAllCarets());
            this.original = original;
        }

        @Override protected boolean isEnabledForCaret(Editor editor, Caret caret, DataContext ctx) {
            return original.isEnabled(editor, caret, ctx);
        }

        @Override protected void doExecute(Editor editor, Caret caret, DataContext ctx) {
            var lookup = LookupManager.getActiveLookup(editor);
            var item = lookup == null ? null : lookup.getCurrentItem();
            var file = editor.getVirtualFile();
            var doc = editor.getDocument();
            int offset = editor.getCaretModel().getOffset();
            if (item != null && file != null && file.getFileType() == DcLanguage.FileType.INSTANCE
                    && doc.getCharsSequence().subSequence(doc.getLineStartOffset(doc.getLineNumber(offset)),offset).toString().isBlank()
                    && !lookup.isSelectionTouched() && lookup.itemPattern(item).isEmpty()) {
                lookup.hideLookup(true);
                EditorActionManager.getInstance().getActionHandler(IdeActions.ACTION_EDITOR_ENTER).execute(editor, caret, ctx);
                return;
            }
            original.execute(editor, caret, ctx);
        }
    }

    public static final class Enter implements EnterHandlerDelegate, DumbAware {
        @Override public Result preprocessEnter(PsiFile file, Editor e, Ref<Integer> offset, Ref<Integer> advance,
                                                  DataContext ctx, EditorActionHandler original) {
            if (!dc(file)) return Result.Continue;
            var doc = e.getDocument();
            int pos = offset.get();
            Split edit = split(doc.getCharsSequence(), doc.getLineStartOffset(doc.getLineNumber(pos)), pos);
            if (edit == null) return Result.Continue;
            doc.replaceString(edit.start(), edit.end(), edit.replacement());
            e.getCaretModel().moveToOffset(edit.caret());
            offset.set(edit.caret());
            if (doc.getCharsSequence().charAt(edit.start()-1) == '{') childPopup(e);
            return Result.Stop;
        }
        @Override public Result postProcessEnter(PsiFile file, Editor e, DataContext ctx) {
            if (dc(file)) childPopup(e);
            return Result.Continue;
        }
    }

    public static final class Typing extends TypedHandlerDelegate implements DumbAware {
        @Override public Result charTyped(char c, Project p, Editor e, PsiFile f) {
            if (!dc(f)) return Result.CONTINUE;
            Document doc = e.getDocument();
            int pos = e.getCaretModel().getOffset();
            if (c == '{') {
                if (pos<2 || doc.getCharsSequence().charAt(pos-2)!='$') return Result.CONTINUE;
                // In a string the brace starts interpolation. For a block, wait for the newline.
                var lexer = new DcLexer();
                lexer.start(doc.getCharsSequence(),0,pos,0);
                while (lexer.getTokenType() != null && lexer.getTokenEnd() < pos) lexer.advance();
                if (lexer.getTokenType() == LB) return Result.CONTINUE;
            }
            if (c == ' ') {
                int start = doc.getLineStartOffset(doc.getLineNumber(pos));
                String prefix = doc.getCharsSequence().subSequence(start,pos).toString();
                if (prefix.isBlank() && prefix.endsWith("    ")) {
                    doc.replaceString(pos-4,pos,"\t");
                    e.getCaretModel().moveToOffset(pos-3);
                    return Result.CONTINUE;
                } else if (!prefix.stripTrailing().endsWith(",")
                        && !prefix.stripTrailing().endsWith("=") && !prefix.stripTrailing().endsWith(":")
                        && !prefix.endsWith(" in ") && !prefix.stripTrailing().endsWith("(")) return Result.CONTINUE;
            }
            if ("${(,=:<[@. \"".indexOf(c) >= 0 || c=='/' && pos>=Attachments.PREFIX.length()
                    && doc.getCharsSequence().subSequence(pos-Attachments.PREFIX.length(),pos).toString().equals(Attachments.PREFIX))
                popup(e);
            return Result.CONTINUE;
        }
    }

}
