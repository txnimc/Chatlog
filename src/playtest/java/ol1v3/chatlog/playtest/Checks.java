package ol1v3.chatlog.playtest;

import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import ol1v3.chatlog.client.ChatHistory;
import ol1v3.chatlog.client.HistoryFile;
import ol1v3.comparator.api.CheckSet;

/**
 * This mod's playtest checks, run from a script with `java <name> [argument]` (dev/playtest/README.md). This source
 * set (src/playtest) is only part of dev runs: nothing here is in the release jar. It sees all of the mod's code.
 * Comparator calls {@link #register()} once the test world has loaded.
 */
public final class Checks implements CheckSet {
    private static int restoresBefore;
    private static int separatorsBefore;

    private static ChatComponent chat() {
        //? if >=26.3 {
        return Minecraft.getInstance().gui.hud.getChat();
        //?} else {
        /*return Minecraft.getInstance().gui.getChat();
        *///?}
    }

    @Override
    public void register() {
        // java chat_fill 250: adds that many numbered messages and as many sent messages.
        ol1v3.comparator.api.Checks.registerWithArgument("chat_fill", arg -> {
            int n = Integer.parseInt(arg.trim());
            ChatComponent chat = chat();
            for (int i = 1; i <= n; i++) {
                //? if >=26.1 {
                chat.addClientSystemMessage(Component.literal("Chatlog test message " + i));
                //?} else {
                /*chat.addMessage(Component.literal("Chatlog test message " + i));
                *///?}
                chat.addRecentChat("sent " + i);
            }
            return ol1v3.comparator.api.Checks.result(true, "added " + n);
        });
        // java chat_more_than 100: the chat holds more messages than that (read on the last tick).
        ol1v3.comparator.api.Checks.registerWithArgument("chat_more_than", arg -> {
            int n = Integer.parseInt(arg.trim());
            return ol1v3.comparator.api.Checks.result(ChatHistory.messageCount > n && ChatHistory.sentCount > n,
                "messages " + ChatHistory.messageCount + ", sent " + ChatHistory.sentCount + ", limit " + ChatHistory.maxMessages());
        });
        // What the HUD does on disconnect: vanilla clears the chat here, Chatlog keeps it.
        ol1v3.comparator.api.Checks.register("chat_disconnect", () -> {
            restoresBefore = ChatHistory.restores;
            separatorsBefore = ChatHistory.separators;
            chat().clearMessages(true);
            return ol1v3.comparator.api.Checks.result(ChatHistory.restores == restoresBefore + 1, "restores " + ChatHistory.restores);
        });
        ol1v3.comparator.api.Checks.register("chat_saved", () -> ol1v3.comparator.api.Checks.result(
            Files.isRegularFile(HistoryFile.path()) && ChatHistory.saves > 0, HistoryFile.path() + ", saves " + ChatHistory.saves));
        ol1v3.comparator.api.Checks.register("chat_read_back", () -> {
            HistoryFile.Contents contents = HistoryFile.read();
            int messages = contents == null ? -1 : contents.messages().size();
            boolean newest = contents != null && !contents.messages().isEmpty()
                && contents.messages().get(0).content().getString().contains("Chatlog test message");
            return ol1v3.comparator.api.Checks.result(messages > 100 && newest, "read back " + messages);
        });
        ol1v3.comparator.api.Checks.register("chat_separator", () -> ol1v3.comparator.api.Checks.result(
            ChatHistory.separators == separatorsBefore + 1 && ChatHistory.lastSeparatorTime == ChatHistory.OLD,
            "separators " + ChatHistory.separators + ", added at tick " + ChatHistory.lastSeparatorTime));
        // F3+D still clears.
        ol1v3.comparator.api.Checks.register("chat_clear_still_works", () -> {
            chat().clearMessages(false);
            return ol1v3.comparator.api.Checks.result(true, "cleared");
        });
        ol1v3.comparator.api.Checks.register("chat_empty", () -> ol1v3.comparator.api.Checks.result(
            ChatHistory.messageCount == 0, "messages " + ChatHistory.messageCount));
    }
}
