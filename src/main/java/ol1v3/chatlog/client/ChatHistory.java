package ol1v3.chatlog.client;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import ol1v3.chatlog.Chatlog;
import ol1v3.chatlog.config.AllConfigs;
import ol1v3.chatlog.config.CClient;

/**
 * What Chatlog does with the chat, called from {@code ChatComponentMixin}.
 *
 * <ul>
 * <li>Longer history: the mixin swaps vanilla's limit of 100 for {@link #maxMessages()} / {@link #maxSentMessages()}.</li>
 * <li>Kept on disconnect: vanilla clears the chat when you leave a world or server ({@code clearMessages(true)}, only
 * called from the HUD's {@code onDisconnected}). The messages and sent history are copied before that and put back
 * after it, aged so they do not flash up again.</li>
 * <li>Saved between restarts: written to {@code chatlog/history.json} on every disconnect and every few minutes while
 * playing, read back on the first tick in a world.</li>
 * <li>One shared log for every world and server, with a separator line ("World name · time") where each new session
 * starts.</li>
 * </ul>
 */
public final class ChatHistory {
    public static final int VANILLA_LIMIT = 100;
    /** addedTime for messages from earlier sessions: long faded, so they only show with the chat open. */
    public static final int OLD = -1_000_000;
    private static final int AUTOSAVE_TICKS = 20 * 60 * 3;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT);

    private static boolean loaded;
    /** Messages at the old end of the chat that came from an earlier session (kept or loaded). */
    private static int previousCount;
    private static boolean separatorPending;
    private static Object savedHead;
    private static int savedSize = -1;
    private static int ticksSinceSave;

    // Counters for the playtest checks.
    public static int restores;
    public static int saves;
    public static int separators;
    public static int lastSeparatorTime = Integer.MAX_VALUE;
    public static int messageCount;
    public static int sentCount;

    private ChatHistory() {
    }

    private static CClient config() {
        return AllConfigs.client();
    }

    public static int maxMessages() {
        CClient c = config();
        return c == null ? VANILLA_LIMIT : c.maxMessages.get();
    }

    public static int maxSentMessages() {
        CClient c = config();
        return c == null ? VANILLA_LIMIT : c.maxSentMessages.get();
    }

    public static boolean keep() {
        CClient c = config();
        return c != null && c.keepOnDisconnect.get();
    }

    public static boolean saveToDisk() {
        CClient c = config();
        return keep() && c.saveToDisk.get();
    }

    private static boolean separator() {
        CClient c = config();
        return c != null && c.sessionSeparator.get();
    }

    /** Reads the saved history once per game, behind whatever this session already has. */
    public static void ensureLoaded(List<GuiMessage> messages, List<String> sent) {
        if (loaded || !saveToDisk()) return;
        loaded = true;
        HistoryFile.Contents contents = HistoryFile.read();
        if (contents == null) return;
        int room = Math.max(0, maxMessages() - messages.size());
        List<GuiMessage> old = contents.messages().subList(0, Math.min(room, contents.messages().size()));
        messages.addAll(old);
        previousCount += old.size();
        if (!old.isEmpty()) separatorPending = true;
        if (!contents.sent().isEmpty()) {
            List<String> keptSent = new ArrayList<>(contents.sent());
            // A command typed this session before the first tick (none in practice) stays at the new end.
            for (String s : sent) if (keptSent.isEmpty() || !keptSent.get(keptSent.size() - 1).equals(s)) keptSent.add(s);
            replace(sent, keptSent, maxSentMessages());
        }
        // Remember what is on disk now, so the autosave does not rewrite it unchanged.
        markSaved(messages);
        Chatlog.LOG.info("Loaded {} chat messages and {} sent messages from {}", old.size(), contents.sent().size(), HistoryFile.path());
    }

    /** After vanilla cleared the chat on disconnect: put the kept messages back, aged, and save them. */
    public static void restore(ChatComponent chat, List<GuiMessage> messages, List<String> sent, List<GuiMessage> keptMessages, List<String> keptSent) {
        int max = maxMessages();
        for (GuiMessage message : keptMessages) {
            if (messages.size() >= max) break;
            messages.add(ChatMessages.aged(message));
        }
        replace(sent, keptSent, maxSentMessages());
        previousCount = messages.size();
        separatorPending = previousCount > 0;
        restores++;
        chat.rescaleChat();
        if (saveToDisk()) save(messages, sent);
    }

    /** Every client tick: load the saved history, add the session separator, autosave. */
    public static void tick(ChatComponent chat, List<GuiMessage> messages, List<String> sent) {
        messageCount = messages.size();
        sentCount = sent.size();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ChatMessages.rememberRegistries(mc);
        if (!loaded && saveToDisk()) {
            ensureLoaded(messages, sent);
            chat.rescaleChat();
        }
        if (separatorPending) {
            separatorPending = false;
            if (previousCount > 0 && separator()) {
                int at = Math.max(0, Math.min(messages.size(), messages.size() - previousCount));
                messages.add(at, ChatMessages.create(OLD, separatorText(mc), true));
                separators++;
                lastSeparatorTime = OLD;
                chat.rescaleChat();
            }
            previousCount = 0;
        }
        if (++ticksSinceSave >= AUTOSAVE_TICKS) {
            ticksSinceSave = 0;
            if (saveToDisk() && changed(messages)) save(messages, sent);
        }
    }

    public static void save(List<GuiMessage> messages, List<String> sent) {
        int from = Math.max(0, sent.size() - maxSentMessages());
        HistoryFile.write(messages.subList(0, Math.min(messages.size(), maxMessages())), sent.subList(from, sent.size()));
        markSaved(messages);
        ticksSinceSave = 0;
        saves++;
    }

    private static boolean changed(List<GuiMessage> messages) {
        return messages.size() != savedSize || (!messages.isEmpty() && messages.get(0) != savedHead);
    }

    private static void markSaved(List<GuiMessage> messages) {
        savedSize = messages.size();
        savedHead = messages.isEmpty() ? null : messages.get(0);
    }

    private static void replace(List<String> sent, List<String> with, int max) {
        List<String> copy = new ArrayList<>(with.subList(Math.max(0, with.size() - max), with.size()));
        sent.clear();
        sent.addAll(copy);
    }

    public static Component separatorText(Minecraft mc) {
        String name;
        if (mc.getSingleplayerServer() != null) {
            name = mc.getSingleplayerServer().getWorldData().getLevelName();
        } else {
            ServerData server = mc.getCurrentServer();
            name = server != null ? server.name : null;
        }
        Component where = name != null ? Component.literal(name) : Component.translatable("chatlog.separator.multiplayer");
        return Component.translatable("chatlog.separator", where, TIME.format(LocalDateTime.now())).withStyle(ChatFormatting.GRAY);
    }
}
