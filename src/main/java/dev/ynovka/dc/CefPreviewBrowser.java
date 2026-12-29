package dev.ynovka.dc;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.jcef.JBCefApp;
import com.intellij.ui.jcef.JBCefBrowser;
import org.cef.browser.CefBrowser;
import org.cef.handler.CefDisplayHandlerAdapter;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.util.function.LongConsumer;

public final class CefPreviewBrowser implements PreviewBrowser {
    @Override public View create(Disposable parent, LongConsumer rendered) {
        if (!JBCefApp.isSupported()) return null;
        var browser = new JBCefBrowser();
        Disposer.register(parent, browser);
        var handler = new CefDisplayHandlerAdapter() {
            @Override public void onTitleChange(CefBrowser source, String title) {
                if (title == null) return;
                // Wayland OSR can miss dirty rectangles when an overlay or a card shrinks.
                if (title.startsWith("dc-paint-")) {
                    if (source.isWindowless()) source.invalidate();
                    return;
                }
                if (!title.matches("dc-ready-[0-9]+")) return;
                long revision = Long.parseLong(title.substring("dc-ready-".length()));
                SwingUtilities.invokeLater(() -> rendered.accept(revision));
            }
        };
        browser.getJBCefClient().addDisplayHandler(handler, browser.getCefBrowser());
        Disposer.register(browser, () -> browser.getJBCefClient().removeDisplayHandler(handler, browser.getCefBrowser()));
        return new View() {
            public JComponent component() { return browser.getComponent(); }
            public void load(String html) { browser.loadHTML(html); }
        };
    }
}
