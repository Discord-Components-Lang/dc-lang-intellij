package dev.ynovka.dc;

import com.intellij.core.CoreApplicationEnvironment;
import com.intellij.lang.ASTNode;
import com.intellij.lang.impl.PsiBuilderFactoryImpl;
import com.intellij.openapi.util.Disposer;
import com.intellij.psi.TokenType;
import java.nio.file.*;
import java.util.*;
import static dev.ynovka.dc.DcTypes.*;

import org.eclipse.lsp4j.*;
import org.eclipse.lsp4j.jsonrpc.Launcher;
import org.eclipse.lsp4j.services.LanguageClient;
import java.util.concurrent.*;
import static dev.ynovka.dc.DcProtocol.*;

public final class Tests {
    static int checks;
    static Server server;
    static int version;
    static final Path modules = Path.of("build/modules").toAbsolutePath();
    static final String uri = modules.resolve("unsaved-🌟.dc").toUri().toASCIIString();
    static final BlockingQueue<PublishDiagnosticsParams> diagnostics = new LinkedBlockingQueue<>();
    static void check(boolean yes, Object reason) {
        if (!yes) throw new AssertionError(reason);
        checks++;
    }

    static void layout(java.awt.Container root) {
        root.doLayout();
        for (var c:root.getComponents()) if(c instanceof java.awt.Container nested) layout(nested);
    }

    static void testFallback(DcProtocol.Result result) throws Exception {
        testFallback(result, Attachments.Bundle.EMPTY);
    }

    static void testFallback(DcProtocol.Result result, Attachments.Bundle assets) throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            var view=new NativePreview();
            for (boolean phone:List.of(false,true)) {
                int width=phone?390:700;
                view.setSize(width,720);
                view.display(result,phone,phone?3:2,assets);
                layout(view);
                var image=new java.awt.image.BufferedImage(width,720,java.awt.image.BufferedImage.TYPE_INT_RGB);
                var g=image.createGraphics();
                try { view.printAll(g); }
                finally { g.dispose(); }
                int ink=0;
                for(int y=40;y<520;y+=2) for(int x=20;x<width-20;x+=2)
                    if ((image.getRGB(x,y)&255)>105) ink++;
                check(ink>10 && view.open.isEnabled(),"empty native view "+result.name());
            }
        });
    }

    static void attachments() throws Exception {
        Path project=Path.of("build/fixture/project");
        Path assets=Files.createDirectories(project.resolve("attachments"));
        Path local=Files.createDirectories(project.resolve("components/attachments"));
        Path file=project.resolve("components/Files.dc");
        Files.copy(Path.of("src/main/resources/docs/media.png"),assets.resolve("map.png"),StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(local.resolve("rules.txt"),"Local fallback");
        Files.writeString(assets.resolve("rules.txt"),"Rules");
        Files.writeString(file,"""
                message LocalFiles {
                    container {
                        section {
                            text("## Вложения")
                            text("Пример локального изображения")
                            thumbnail("attachment://map.png",size=MEDIUM)
                        }
                        media_gallery { media("attachment://map.png") }
                        file("attachment://rules.txt")
                        file("attachment://map.png",spoiler=true)
                    }
                }
                """);
        var result=evaluate(Files.readString(file));
        check(result.problems().isEmpty(),result.problems());
        var roots=Attachments.roots(project,file);
        check(roots.equals(List.of(assets,local)),roots);
        check(Attachments.resolve(Attachments.roots(null,file),"rules.txt").equals(local.resolve("rules.txt")),"sibling");
        for (String invalid:List.of("../components/Files.dc","/etc/passwd","..\\Files.dc","C:/Users","./map.png","x//y","", "missing"))
            check(Attachments.resolve(roots,invalid)==null,invalid);
        String pic="attachment://map.png",doc="attachment://rules.txt";
        var urls=Attachments.urls(result.data());
        check(urls.equals(Set.of(pic,doc)),urls);
        check(Attachments.suggestions(roots,"file").equals(urls),"file completion");
        check(Attachments.suggestions(roots,"thumbnail").equals(Set.of(pic)),"image completion");
        var bundle=Attachments.load(roots,urls);
        check(bundle.assets().get(doc).size()==5 && bundle.assets().get(doc).src()==null,"file metadata and root priority");
        check(bundle.assets().get(pic).src().startsWith("data:image/png;base64,") && bundle.pictures().containsKey(pic),"image preview");
        var json=DcProtocol.JSON.toJson(result.data());
        check(json.contains(pic) && !json.contains("data:image/"),"preview must not change exported JSON");
        testFallback(result,bundle);
        for (boolean phone:List.of(false,true))
            Files.writeString(Path.of("build/previews/LocalFiles"+(phone?"-mobile":"")+".html"),
                    Preview.html(result,phone,2,0,bundle.assets()));
    }

    static void markdownPrefixes() {
        for (String line:List.of("# > Совет","> # Совет")) {
            var block=MarkdownLine.parse(line,false);
            check(block.quote() && block.bold() && block.heading().equals("#") && block.text().equals("Совет"),block);
        }
        for (String line:List.of("## 2. > Совет","2. > ## Совет","> ## 2. Совет")) {
            var block=MarkdownLine.parse(line,false);
            check(block.quote() && block.numbered() && block.heading().equals("##") && block.text().equals("Совет"),block);
            check(block.outerQuote()==line.startsWith(">"),block);
        }
        check(MarkdownLine.parse("### - Пункт",false).bullet(),"heading and bullet");
        check(MarkdownLine.parse("# > Совет",true).text().equals("# > Совет"),"fenced prefixes");
        check(MarkdownLine.parse("# >Совет",false).text().equals(">Совет"),"space required");
    }

    static void timestamps() {
        String tag="<t:1793974800:f>";
        check(DiscordTimestamp.render(tag).equals(DiscordTimestamp.render("<t:1793974800>")),"default timestamp");
        for (char style:DiscordTimestamp.STYLES.toCharArray()) {
            String input="<t:1793974800:"+style+">";
            check(!DiscordTimestamp.render(input).contains("<t:"),input);
        }
        String literals="`<t:123:f>` <t:wrong> <t:123:x> <t:9999999999999>";
        check(DiscordTimestamp.render(literals).equals(literals),"literal timestamps");
        check(DiscordTimestamp.prefix("Встреча <t:1793974800:").seconds()==1793974800L,"style completion");
        check(DiscordTimestamp.prefix("`<t:1793974800:")==null,"no styles in code");
        Locale ru=Locale.forLanguageTag("ru");
        check(DiscordTimestamp.relative(120,ru).equals("через 2 минуты"),"future");
        check(DiscordTimestamp.relative(-11,ru).equals("11 секунд назад"),"past");
        var result=evaluate("message X(at:Int=1793974800) { text(\"<t:$at:f>\") }");
        check(result.data().toString().contains(tag) && result.problems().isEmpty(),result);
    }


    static DcProtocol change(String source, boolean valid) {
        server.getTextDocumentService().didChange(new DidChangeTextDocumentParams(
            new VersionedTextDocumentIdentifier(uri,++version),List.of(new TextDocumentContentChangeEvent(source))));
        try {
            var report = diagnostics.poll(5,TimeUnit.SECONDS);
            check(report != null && report.getVersion() == version && report.getDiagnostics().isEmpty() == valid,report);
        } catch (InterruptedException e) { throw new AssertionError(e); }
        return new DcProtocol(fn -> fn.apply(server).orTimeout(5,TimeUnit.SECONDS).join(),uri,version);
    }

    static Result evaluate(String source) {
        return change(source,true).load(null,Map.of()).result();
    }

    static void typing() {
        for(String gap: List.of("","  ","\t","   \t")) {
            String input="    action_row {"+gap+"}";
            var split=DcFormatting.split(input,0,16+gap.length()/2);
            check(split!=null && split.replacement().equals("\n\t\t\n\t") && split.caret()==19,split);
        }
        String quoted="text(\"{  }\")";
        check(DcFormatting.split(quoted,0,8)==null,"interpolation is not a block");
        check(DcFormatting.tabs("    text(\"    \")\n        text(x)").equals("\ttext(\"    \")\n\t\ttext(x)"),"tabs");
    }


    public static void main(String[] args) throws Exception {
        var root = Disposer.newDisposable();
        var process = new ProcessBuilder(System.getProperty("dcl.server")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        var pool = Executors.newCachedThreadPool();
        try {
            new CoreApplicationEnvironment(root);
            var client = new LanguageClient() {
                public void telemetryEvent(Object event) {}
                public void publishDiagnostics(PublishDiagnosticsParams params) { diagnostics.add(params); }
                public void showMessage(MessageParams msg) {}
                public CompletableFuture<MessageActionItem> showMessageRequest(ShowMessageRequestParams params) {
                    return CompletableFuture.completedFuture(null);
                }
                public void logMessage(MessageParams msg) {}
            };
            var launcher = new Launcher.Builder<Server>().setRemoteInterface(Server.class).setLocalService(client)
                .setInput(process.getInputStream()).setOutput(process.getOutputStream()).setExecutorService(pool).create();
            launcher.startListening();
            server = launcher.getRemoteProxy();
            var init = new InitializeParams();
            Files.createDirectories(modules);
            Files.writeString(modules.resolve("shared.dc"), "const BRAND = \"DC\" struct Player { name:String } component Greeting(who:String) { text(who) }");
            init.setWorkspaceFolders(List.of(new WorkspaceFolder(modules.toUri().toString(),"modules")));
            init.setCapabilities(new ClientCapabilities());
            server.initialize(init).get(5,TimeUnit.SECONDS);
            server.initialized(new InitializedParams());
            check(server.version().join().get("protocol").getAsInt()==1,"protocol");
            server.getTextDocumentService().didOpen(new DidOpenTextDocumentParams(new TextDocumentItem(uri,"dc",0,"message A { text(\"Hi\") }")));
            check(diagnostics.poll(5,TimeUnit.SECONDS).getDiagnostics().isEmpty(),"open");
            change("message A { text() }",false);
            var imported = change("""
                import { BRAND, Player, Greeting } from "./shared.dc"
                message Main(p: Player) { Greeting(BRAND) }
                """,true).load(null,Map.of());
            check(imported.result().json().contains("DC"),imported);
            var reusable = change("""
                component Greeting(who: String) { text(who) }
                message A { Greeting("Ada") Greeting(who="Lin") }
                """,true).load(null,Map.of());
            check(reusable.names().equals(List.of("A")) && reusable.result().json().contains("Ada")
                && reusable.result().json().contains("Lin"), reusable);
            var result=evaluate("message A(name: String) { text(\"🌟 Привет $name\") }");
            check(result.json().contains("🌟 Привет name"),result);
            check(evaluate("message A { text(\":heart:\") }").json().contains("❤"),"emoji");
            Files.createDirectories(Path.of("build/previews"));
            attachments();
            GalleryTests.run();
            markdownPrefixes();
            timestamps();
            typing();
            for (int i=0;i<4;i++) for(boolean mobile:List.of(false,true))
                Files.writeString(Path.of("build/previews/Theme"+i+(mobile?"-mobile":"")+".html"),
                    Preview.html(evaluate(Files.readString(Path.of("examples/Reference.dc"))),mobile,i));
            try (var files = Files.newDirectoryStream(Path.of("examples"),"*.dc")) {
                for (var file : files) {
                    var protocol = change(Files.readString(file),true);
                    for (String name : protocol.load(null,Map.of()).names()) {
                        var r = protocol.load(name,Map.of()).result();
                        check(r.problems().isEmpty(),r);
                        testFallback(r);
                        int theme = Set.of("Comparison.dc","Feedback.dc").contains(file.getFileName().toString())
                            || Set.of("TaskGuide","TaskFaq").contains(name) ? 3 : 2;
                        for (boolean phone : List.of(false,true))
                            Files.writeString(Path.of("build/previews",name+(phone?"-mobile":"")+".html"),Preview.html(r,phone,theme));
                        if (name.equals("Menus"))
                            Files.writeString(Path.of("build/previews/Menus-embedded.html"),Preview.html(r,false,2,7,Map.of()));
                    }
                }
            }
            server.getTextDocumentService().didClose(new DidCloseTextDocumentParams(new TextDocumentIdentifier(uri)));
            server.shutdown().get(5,TimeUnit.SECONDS);
            server.exit();
            check(process.waitFor(5,TimeUnit.SECONDS) && process.exitValue()==0,"exit");
            System.out.println(checks+" checks passed");
        } finally {
            process.destroyForcibly();
            pool.shutdownNow();
            Disposer.dispose(root);
        }
    }
}
