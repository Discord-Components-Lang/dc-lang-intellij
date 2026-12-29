package dev.ynovka.dc;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.extensions.ExtensionPointName;
import javax.swing.JComponent;
import java.util.function.LongConsumer;

/** Keep all references to the optional JCEF module out of the editor class. */
public interface PreviewBrowser {
    ExtensionPointName<PreviewBrowser> EP = ExtensionPointName.create("dev.ynovka.discord.component.previewBrowser");

    interface View {
        JComponent component();
        void load(String html);
    }

    View create(Disposable parent, LongConsumer rendered);
}
