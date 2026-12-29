package dev.ynovka.dc;

import com.intellij.lang.Language;
import com.intellij.openapi.fileTypes.LanguageFileType;
import com.intellij.openapi.util.IconLoader;
import com.intellij.psi.tree.IElementType;
import javax.swing.Icon;

public final class DcLanguage extends Language {
    public static final DcLanguage INSTANCE = new DcLanguage();
    private DcLanguage() { super("DiscordComponent"); }

    public static final class FileType extends LanguageFileType {
        public static final FileType INSTANCE = new FileType();
        private FileType() { super(DcLanguage.INSTANCE); }
        public String getName() { return "Discord Component"; }
        public String getDescription() { return "Discord Components V2"; }
        public String getDefaultExtension() { return "dc"; }
        public Icon getIcon() { return IconLoader.getIcon("/icons/dc.svg", FileType.class); }
    }
}

final class DcElementType extends IElementType {
    DcElementType(String name) { super(name, DcLanguage.INSTANCE); }
}
