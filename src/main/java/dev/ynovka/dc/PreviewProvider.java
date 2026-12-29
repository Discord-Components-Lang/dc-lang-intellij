package dev.ynovka.dc;

import com.intellij.openapi.fileEditor.*;
import com.intellij.openapi.fileEditor.impl.text.TextEditorProvider;
import com.intellij.openapi.project.*;
import com.intellij.openapi.vfs.VirtualFile;

public final class PreviewProvider implements FileEditorProvider, DumbAware {
    public boolean accept(Project project, VirtualFile file) {
        return file.getFileType() == DcLanguage.FileType.INSTANCE;
    }

    public FileEditor createEditor(Project project, VirtualFile file) {
        TextEditor text = (TextEditor)TextEditorProvider.getInstance().createEditor(project, file);
        var preview = new Preview(project, file, text.getEditor());
        return new TextEditorWithPreview(text, preview, "Discord Components Lang",
                TextEditorWithPreview.Layout.SHOW_EDITOR_AND_PREVIEW);
    }

    public String getEditorTypeId() { return "discord-component-split"; }
    public FileEditorPolicy getPolicy() { return FileEditorPolicy.HIDE_DEFAULT_EDITOR; }
}
