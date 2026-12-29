package dev.ynovka.dc;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.*;
import com.intellij.platform.lsp.api.customization.*;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import java.nio.file.Path;
import java.util.List;

public final class DcLsp implements LspServerSupportProvider {
    public void fileOpened(Project project, VirtualFile file, LspServerStarter starter) {
        if (file.getFileType() == DcLanguage.FileType.INSTANCE)
            starter.ensureServerStarted(new Descriptor(project));
    }

    static final class Descriptor extends ProjectWideLspServerDescriptor {
        Descriptor(Project project) { super(project, "Discord Components Lang"); }
        public boolean isSupportedFile(VirtualFile file) { return file.getFileType() == DcLanguage.FileType.INSTANCE; }
        public String getLanguageId(VirtualFile file) { return "dc"; }
        public Class<DcProtocol.Server> getLsp4jServerClass() { return DcProtocol.Server.class; }
        public GeneralCommandLine createCommandLine() {
            String override = System.getenv("DCL_LSP");
            Path path = override == null || override.isBlank()
                ? PluginManagerCore.getPlugin(PluginId.getId("dev.ynovka.discord.component"))
                    .getPluginPath().resolve("bin").resolve(SystemInfo.isWindows ? "dcl-lsp.exe" : "dcl-lsp")
                : Path.of(override);
            if (!path.isAbsolute()) throw new IllegalArgumentException("DCL_LSP must be absolute");
            if ((override == null || override.isBlank()) && !path.toFile().canExecute()) path.toFile().setExecutable(true);
            return new GeneralCommandLine(path.toString());
        }
        private final LspCustomization features = new LspCustomization() {
            private final LspSemanticTokensSupport colors = new LspSemanticTokensSupport() {
                public TextAttributesKey getTextAttributesKey(String type, List<String> modifiers) {
                    if (type.equals("variable") || type.equals("parameter"))
                        return TextAttributesKey.createTextAttributesKey("DC_VARIABLE", DefaultLanguageHighlighterColors.INSTANCE_FIELD);
                    return super.getTextAttributesKey(type, modifiers);
                }
            };
            public LspSemanticTokensSupport getSemanticTokensCustomizer() { return colors; }
        };
        public LspCustomization getLspCustomization() { return features; }
    }
}
