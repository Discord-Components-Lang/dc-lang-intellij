package dev.ynovka.dc;

import com.intellij.ide.plugins.DynamicPluginListener;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.ex.EditorEx;
import com.intellij.openapi.editor.highlighter.EditorHighlighterFactory;
import com.intellij.openapi.fileTypes.PlainTextFileType;

// Detach token storage before IDEA invalidates DcElementType indices during unload.
public final class DcUnloadListener implements DynamicPluginListener {
    @Override public void beforePluginUnload(IdeaPluginDescriptor plugin, boolean update) {
        if (!plugin.getPluginId().getIdString().equals("dev.ynovka.discord.component")) return;
        for (var editor : EditorFactory.getInstance().getAllEditors()) {
            if (!(editor instanceof EditorEx ex) || editor.isDisposed()) continue;
            var file=ex.getVirtualFile();
            if (file!=null && file.getFileType()==DcLanguage.FileType.INSTANCE)
                ex.setHighlighter(EditorHighlighterFactory.getInstance().createEditorHighlighter(
                        PlainTextFileType.INSTANCE,editor.getColorsScheme(),editor.getProject()));
        }
    }
}
