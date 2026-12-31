package dev.ynovka.dc;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.intellij.platform.lsp.api.*;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.codeInsight.lookup.LookupManager;
import com.intellij.openapi.editor.event.*;
import com.intellij.openapi.fileEditor.*;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.*;
import com.intellij.openapi.util.*;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import java.util.concurrent.Future;
import com.intellij.psi.*;

import com.intellij.ide.BrowserUtil;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.progress.ProcessCanceledException;
import com.intellij.util.concurrency.AppExecutorUtil;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.beans.PropertyChangeListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;
import static dev.ynovka.dc.DcProtocol.*;

final class Preview extends UserDataHolderBase implements FileEditor {
    private final Project project;
    private final VirtualFile file;
    private final Document document;
    private final Editor editor;
    private List<String> lastNames = List.of();
    private final JPanel panel = new JPanel(new BorderLayout());
    private static final Logger LOG = Logger.getInstance(Preview.class);
    private final CardLayout layout = new CardLayout();
    private final JPanel views = new JPanel(layout);
    private final NativePreview local = new NativePreview();
    private PreviewBrowser.View browser;
    private long revision;
    private boolean showingWeb;
    private final Timer watchdog = new Timer(2500, e -> fallback());
    private Path snapshot;
    private final JComboBox<String> names = new ComboBox<>();
    private final JComboBox<String> device = new ComboBox<>(new String[]{"Desktop", "Mobile"});
    private final JComboBox<String> theme = new ComboBox<>(new String[]{"Светлая", "Пепельная", "Тёмная", "Оникс"});
    private final JButton edit = new JButton("Данные"), copy = new JButton("JSON");
    private final Timer timer = new Timer(250, e -> update(false));
    private final Map<String,Map<String,Object>> inputs = new HashMap<>();
    private boolean syncing, disposed;
    private Result current;
    private Future<?> loading;
    private Attachments.Bundle attachments = Attachments.Bundle.EMPTY;
    private Map<String,java.awt.image.BufferedImage> icons=Map.of();
    private final Timer refreshFiles = new Timer(180, e -> render());

    Preview(Project project, VirtualFile file, Editor editor) {
        this.project = project;
        this.file = file;
        this.editor = editor;
        document = editor.getDocument();
        views.add(local, "local");
        watchdog.setRepeats(false);
        local.open.addActionListener(e -> openSnapshot());
        try {
            for (var provider : PreviewBrowser.EP.getExtensionList()) {
                browser = provider.create(this, this::ready);
                if (browser == null) continue;
                browser.component().setName("Discord HTML");
                views.add(browser.component(), "web");
                break;
            }
        } catch (ProcessCanceledException ex) { throw ex; }
        catch (RuntimeException | LinkageError ex) {
            LOG.warn("Cannot start Discord HTML preview", ex);
            browser = null;
        }
        var bar = new JPanel(new BorderLayout(3, 2));
        var actions = new JPanel(new BorderLayout(3, 0));
        var firstLine = new JPanel(new BorderLayout(3, 0));
        var modes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        var buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        JButton refresh = new JButton("↻");
        refresh.setToolTipText("Обновить превью");
        copy.setToolTipText("Скопировать JSON Discord");
        edit.setToolTipText("Изменить параметры превью");
        names.setMinimumSize(new Dimension(48, 24));
        bar.add(firstLine);
        firstLine.add(names);
        firstLine.add(actions, BorderLayout.EAST);
        theme.setSelectedIndex(2);
        theme.setToolTipText("Тема Discord");
        refresh.setPreferredSize(new Dimension(38, edit.getPreferredSize().height));
        for (var c : new JComponent[]{device, theme}) modes.add(c);
        for (var c : new JComponent[]{refresh, edit, copy}) buttons.add(c);
        actions.add(modes);
        actions.add(buttons, BorderLayout.EAST);
        bar.addComponentListener(new java.awt.event.ComponentAdapter() {
            private boolean compact;
            public void componentResized(java.awt.event.ComponentEvent e) {
                int minWidth = buttons.getPreferredSize().width + device.getPreferredSize().width
                        + theme.getPreferredSize().width + 2 * names.getMinimumSize().width + 20;
                boolean narrow = bar.getWidth() < minWidth;
                if (compact == narrow) return;
                compact = narrow;
                if (narrow) bar.add(modes, BorderLayout.SOUTH);
                else actions.add(modes);
                bar.revalidate();
            }
        });
        panel.add(bar, BorderLayout.NORTH);
        panel.add(views);
        panel.setMinimumSize(new Dimension(150, 100));
        names.addActionListener(e -> { if (!syncing) update(true); });
        theme.addActionListener(e -> render());
        device.addActionListener(e -> render());
        refresh.addActionListener(e -> update(true));
        edit.addActionListener(e -> parameters());
        copy.addActionListener(e -> {
            if (current != null) CopyPasteManager.getInstance().setContents(new StringSelection(current.json()));
        });
        timer.setRepeats(false);
        com.intellij.openapi.editor.EditorFactory.getInstance().getEventMulticaster().addDocumentListener(new DocumentListener() {
            public void documentChanged(DocumentEvent event) {
                var changed = FileDocumentManager.getInstance().getFile(event.getDocument());
                if (event.getDocument() != document && (changed == null || !"dc".equals(changed.getExtension()))) return;
                generation++;
                copy.setEnabled(false);
                timer.restart();
            }
        }, this);
        refreshFiles.setRepeats(false);
        project.getMessageBus().connect(this).subscribe(VirtualFileManager.VFS_CHANGES,new BulkFileListener() {
            @Override public void after(List<? extends VFileEvent> events) {
                if (disposed) return;
                if (events.stream().anyMatch(e -> e.getPath().endsWith(".dc") ||
                        e.getFile() != null && "dc".equals(e.getFile().getExtension()))) {
                    for (var server : LspServerManager.getInstance(project).getServersForProvider(DcLsp.class)) {
                        if (server.getState() == LspServerState.Running) server.sendNotification(s -> {
                            s.getWorkspaceService().didChangeWatchedFiles(new org.eclipse.lsp4j.DidChangeWatchedFilesParams(List.of()));
                            return kotlin.Unit.INSTANCE;
                        });
                    }
                    timer.restart();
                }
                if (current==null) return;
                for (var event : events) {
                    if (event.getPath().contains("/attachments/") || event.getPath().endsWith("/attachments")) {
                        if (!Attachments.urls(current.data()).isEmpty()) refreshFiles.restart();
                        return;
                    }
                }
            }
        });
        copy.setEnabled(false);
        edit.setEnabled(false);
        update(true);
    }

    private volatile long generation;
    private int retries;

    private void update(boolean force) {
        if (disposed || project.isDisposed()) return;
        if (!force && LookupManager.getActiveLookup(editor)!=null) {
            timer.restart();
            return;
        }
        if (force) timer.stop();
        String selected = (String)names.getSelectedItem();
        var values = new HashMap<>(inputs);
        long ticket = ++generation;
        copy.setEnabled(false);
        AppExecutorUtil.getAppExecutorService().submit(() -> {
            if (ticket != generation || project.isDisposed()) return;
            try {
                var server = LspServerManager.getInstance(project).getServersForProvider(DcLsp.class)
                    .stream().filter(it -> it.getState() == LspServerState.Running).findFirst().orElseThrow();
                int version = server.getDocumentVersion(document);
                if (version < 0) throw new NoSuchElementException("Waiting for dcl-lsp to open the document");
                var protocol = new DcProtocol(fn -> server.sendRequestSync(5000, s -> fn.apply((Server)s)),
                    server.getDescriptor().getFileUri(file),version);
                var page = protocol.load(selected,values);
                SwingUtilities.invokeLater(() -> {
                    if (ticket != generation || disposed) return;
                    retries = 0;
                    display(page);
                });
            } catch (RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    if (ticket != generation || disposed) return;
                    if (++retries < (e instanceof NoSuchElementException ? 40 : 3)) timer.restart();
                    else display(new Page(lastNames,DcProtocol.error(selected,Map.of(),"",e)));
                });
            }
        });
    }

    private void display(Page page) {
        if (disposed) return;
        syncing = true;
        Result r = page.result();
        if (!page.names().equals(lastNames)) {
            names.setModel(new DefaultComboBoxModel<>(page.names().toArray(String[]::new)));
            lastNames = page.names();
        }
        if (r != null) names.setSelectedItem(r.name());
        syncing = false;

        current = r;
        render();
    }

    private void render() {
        if (disposed) return;
        refreshFiles.stop();
        if (loading!=null) loading.cancel(true);
        edit.setEnabled(current != null && (!current.parameters().isEmpty() || !current.inputs().isEmpty()));
        copy.setEnabled(current != null && current.problems().isEmpty());
        copy.setToolTipText(copy.isEnabled() ? "Скопировать JSON Discord" : "Сначала исправьте ошибки");
        long request=++revision;
        watchdog.stop();
        var result=current;
        var urls=result==null ? Set.<String>of() : Attachments.urls(result.data());
        var phone=device.getSelectedIndex()==1;
        int palette=theme.getSelectedIndex();
        attachments=Attachments.Bundle.EMPTY;
        icons=Map.of();
        local.open.setEnabled(false);
        String base=project.getBasePath();
        var roots=Attachments.roots(base==null?null:Path.of(base),file.isInLocalFileSystem()?file.toNioPath():null);
        loading=AppExecutorUtil.getAppExecutorService().submit(()->{
            var bundle=Attachments.load(roots,urls);
            var symbols=EmojiArt.used(result==null?null:result.data());
            var pictures=EmojiArt.pictures(symbols);
            if (Thread.currentThread().isInterrupted()) return;
            String content=browser==null?null:html(result,phone,palette,request,bundle.assets(),symbols);
            SwingUtilities.invokeLater(()->showPage(request,bundle,pictures,content));
        });
    }

    private void showPage(long request,Attachments.Bundle bundle,Map<String,java.awt.image.BufferedImage> pictures,String content) {
        if (disposed || request!=revision) return;
        loading=null;
        attachments=bundle;
        icons=pictures;
        if (!showingWeb) fallback();
        if (browser == null) return;
        try {
            if (!watchdog.isRunning()) watchdog.start();
            browser.load(content);
        } catch (ProcessCanceledException ex) { throw ex; }
        catch (RuntimeException | LinkageError ex) {
            LOG.warn("Cannot load Discord HTML preview", ex);
            watchdog.stop();
            fallback();
        }
    }

    private void ready(long rendered) {
        if (disposed || rendered != revision) return;
        watchdog.stop();
        showingWeb = true;
        layout.show(views, "web");
    }

    private void fallback() {
        if (disposed) return;
        showingWeb = false;
        local.display(current, device.getSelectedIndex()==1, theme.getSelectedIndex(),attachments,icons);
        layout.show(views, "local");
    }

    private void openSnapshot() {
        String page = html(current,device.getSelectedIndex()==1,theme.getSelectedIndex(),0,attachments.assets());
        try {
            if (snapshot == null) snapshot = Files.createTempFile("discord-preview-", ".html");
            Files.writeString(snapshot, page);
            BrowserUtil.browse(snapshot.toUri());
        } catch (IOException ex) {
            Messages.showErrorDialog(project,ex.getMessage(),"Не удалось открыть превью");
        }
    }

    static String html(Result r, boolean mobile) { return html(r,mobile,2); }

    static String html(Result r, boolean mobile, int theme) {
        return html(r,mobile,theme,0,Map.of());
    }

    static String html(Result r, boolean mobile, int theme, long revision, Map<String,Attachments.Asset> assets) {
        return html(r,mobile,theme,revision,assets,EmojiArt.used(r==null?null:r.data()));
    }

    private static String html(Result r, boolean mobile, int theme, long revision, Map<String,Attachments.Asset> assets,Set<String> emoji) {
        try (InputStream stream = Preview.class.getResourceAsStream("/preview.html")) {
            String template = new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8);
            Map<String,Object> page = new HashMap<>();
            page.put("mobile", mobile);
            if (!assets.isEmpty()) page.put("attachments",assets);
            if (revision > 0) page.put("revision",revision);
            page.put("theme", List.of("light","dark","darker","midnight").get(theme));
            if (r != null) {
                page.put("payload", r.rendered());
                if (!emoji.isEmpty()) page.put("emoji",EmojiArt.sources(emoji));
                page.put("count", r.count());
                page.put("errors", r.problems().stream().map(Problem::message).toList());
            }
            // Gson's HTML escaping prevents user data from closing the script element.
            return template.replace("/*DATA*/", JSON.toJson(page));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private void parameters() {
        if (current == null) return;
        var area = new JTextArea(JSON.toJson(current.inputs()), 12, 38);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        String key = current.name();
        DialogWrapper dialog = new DialogWrapper(project) {
            { setTitle("Параметры " + key + " · JSON"); init(); }
            protected JComponent createCenterPanel() {
                var content = new JPanel(new BorderLayout());
                content.add(new JLabel(current.parameters()),BorderLayout.NORTH);
                content.add(new JScrollPane(area));
                return content;
            }
            protected void doOKAction() {
                try {
                    var gson = new GsonBuilder().setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE).create();
                    Map<String,Object> map = gson.fromJson(area.getText(), new TypeToken<Map<String,Object>>() {});
                    if (map == null) throw new JsonSyntaxException("Ожидается объект JSON");
                    inputs.put(key, map);
                    super.doOKAction();
                } catch (JsonParseException ex) { setErrorText(ex.getMessage()); }
            }
        };
        if (dialog.showAndGet()) update(true);
    }

    public JComponent getComponent() { return panel; }
    public JComponent getPreferredFocusedComponent() { return showingWeb ? browser.component() : local.open; }
    public String getName() { return "Discord"; }
    public VirtualFile getFile() { return file; }
    public boolean isModified() { return false; }
    public boolean isValid() { return !disposed && file.isValid(); }
    public void addPropertyChangeListener(PropertyChangeListener l) { panel.addPropertyChangeListener(l); }
    public void removePropertyChangeListener(PropertyChangeListener l) { panel.removePropertyChangeListener(l); }
    public void setState(FileEditorState state) {}
    public void dispose() {
        generation++;
        disposed = true;
        if (loading!=null) loading.cancel(true);
        refreshFiles.stop();
        timer.stop();
        watchdog.stop();
        if (snapshot != null) {
            try { Files.deleteIfExists(snapshot); }
            catch (IOException ex) { LOG.warn("Cannot remove preview snapshot",ex); }
        }
    }
}
