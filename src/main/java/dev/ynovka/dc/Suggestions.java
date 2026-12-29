package dev.ynovka.dc;

import com.intellij.codeInsight.completion.*;
import com.intellij.codeInsight.lookup.AutoCompletionPolicy;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.openapi.project.DumbAware;
import java.util.Locale;
import java.nio.file.Path;
import java.util.regex.Pattern;

/** Only local assets and Discord text shortcuts. Language completion belongs to dcl-lsp. */
public final class Suggestions extends CompletionContributor implements DumbAware {
    private static final Pattern MEDIA = Pattern.compile("\\b(file|media|thumbnail)\\s*\\(\\s*(?:url\\s*=\\s*)?$");

    @Override public void fillCompletionVariants(CompletionParameters p, CompletionResultSet results) {
        var at = p.getPosition().getNode();
        var text = p.getEditor().getDocument().getCharsSequence();
        int start = at.getStartOffset();
        if (start >= text.length() || text.charAt(start) != '"') return;
        int from = start + (DcStrings.triple(text,start,text.length()) ? 3 : 1);
        if (from > p.getOffset()) return;
        String prefix = text.subSequence(from,p.getOffset()).toString();
        var media = MEDIA.matcher(text.subSequence(Math.max(0,start-200),start));
        if (media.find()) {
            attachments(p,results,media.group(1),prefix);
            return;
        }
        var stamp = DiscordTimestamp.prefix(prefix);
        if (stamp != null && DiscordTimestamp.valid(stamp.seconds())) timestamps(results,stamp);
        else emojis(results,Emoji.prefix(prefix));
    }

    private static void timestamps(CompletionResultSet results,DiscordTimestamp.Prefix stamp) {
        var matches=results.withPrefixMatcher(stamp.style());
        for (char style:DiscordTimestamp.STYLES.toCharArray()) {
            var item=LookupElementBuilder.create(String.valueOf(style)).withCaseSensitivity(true)
                    .withTypeText(DiscordTimestamp.format(stamp.seconds(),style),true)
                    .withInsertHandler((ctx,ignored)->{
                        int end=ctx.getTailOffset();
                        var doc=ctx.getDocument();
                        if(end==doc.getTextLength() || doc.getCharsSequence().charAt(end)!='>')doc.insertString(end,">");
                        ctx.getEditor().getCaretModel().moveToOffset(end+1);
                        if(ctx.getCompletionChar()=='>')ctx.setAddCompletionChar(false);
                    });
            matches.addElement(item.withAutoCompletionPolicy(AutoCompletionPolicy.NEVER_AUTOCOMPLETE));
        }
    }

    private static void emojis(CompletionResultSet results,String prefix) {
        if (prefix==null) return;
        var matches=results.withPrefixMatcher(prefix);
        matches.restartCompletionOnAnyPrefixChange();
        String key=prefix.toLowerCase(Locale.ROOT);
        int count=0;
        for (var entry:Emoji.names().entrySet()) {
            String name=entry.getKey();
            if (name.contains("::") || !name.startsWith(key)) continue;
            var item=LookupElementBuilder.create(name).withPresentableText(":"+name+":")
                    .withTypeText(entry.getValue(),false).withCaseSensitivity(false)
                    .withInsertHandler((ctx,ignored)->{
                        int end=ctx.getTailOffset();
                        var doc=ctx.getDocument();
                        if (end<doc.getTextLength() && doc.getCharsSequence().charAt(end)==':')
                            doc.deleteString(end,end+1);
                        doc.insertString(end,":");
                        ctx.setTailOffset(end+1);
                        if (ctx.getCompletionChar()==':') ctx.setAddCompletionChar(false);
                        ctx.getEditor().getCaretModel().moveToOffset(end+1);
                    });
            matches.addElement(item.withAutoCompletionPolicy(AutoCompletionPolicy.NEVER_AUTOCOMPLETE));
            if (++count==100) break;
        }
    }

    private static void attachments(CompletionParameters params,CompletionResultSet results,String kind,String prefix) {
        if (!Attachments.PREFIX.startsWith(prefix) && !prefix.startsWith(Attachments.PREFIX)) return;
        var file=params.getOriginalFile().getVirtualFile();
        String base=params.getOriginalFile().getProject().getBasePath();
        var roots=Attachments.roots(base==null?null:Path.of(base),file!=null && file.isInLocalFileSystem()?file.toNioPath():null);
        var matches=results.withPrefixMatcher(prefix);
        for (var url:Attachments.suggestions(roots,kind)) {
            var item=LookupElementBuilder.create(url).withTypeText("Вложение",true);
            matches.addElement(item.withAutoCompletionPolicy(AutoCompletionPolicy.NEVER_AUTOCOMPLETE));
        }
    }

}
