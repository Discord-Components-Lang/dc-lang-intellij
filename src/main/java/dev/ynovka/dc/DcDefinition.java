package dev.ynovka.dc;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.*;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.tree.*;
import static dev.ynovka.dc.DcTypes.*;

public final class DcDefinition implements ParserDefinition {
    static final IFileElementType FILE = new IFileElementType(DcLanguage.INSTANCE);
    public Lexer createLexer(Project project) { return new DcLexer(); }
    public PsiParser createParser(Project project) { return (root, builder) -> { var marker = builder.mark(); while (!builder.eof()) builder.advanceLexer(); marker.done(root); return builder.getTreeBuilt(); }; }
    public IFileElementType getFileNodeType() { return FILE; }
    public TokenSet getCommentTokens() { return TokenSet.create(COMMENT); }
    public TokenSet getStringLiteralElements() { return TokenSet.create(STRING); }
    public PsiElement createElement(ASTNode node) { return new ASTWrapperPsiElement(node); }
    public PsiFile createFile(FileViewProvider provider) {
        return new PsiFileBase(provider, DcLanguage.INSTANCE) {
            public DcLanguage.FileType getFileType() { return DcLanguage.FileType.INSTANCE; }
            public String toString() { return "Discord Component file"; }
        };
    }
}
