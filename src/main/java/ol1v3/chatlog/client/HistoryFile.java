package ol1v3.chatlog.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import ol1v3.chatlog.Chatlog;
import ol1v3.chatlog.platform.Platform;
import org.jetbrains.annotations.Nullable;

/**
 * {@code chatlog/history.json} in the game folder:
 * {@code {"version": 1, "messages": [newest first: {"json": <component>, "text": "plain", "source": "PLAYER"}], "sent": [oldest first]}}.
 * The plain text is the fallback when a message can't be read back as a component (a registry it names is missing).
 */
public final class HistoryFile {
    private static final int VERSION = 1;
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private HistoryFile() {
    }

    public record Contents(List<GuiMessage> messages, List<String> sent) {
    }

    public static Path path() {
        return Platform.get().gameDir().resolve(Chatlog.MOD_ID).resolve("history.json");
    }

    public static void write(List<GuiMessage> messages, List<String> sent) {
        JsonObject root = new JsonObject();
        root.addProperty("version", VERSION);
        JsonArray list = new JsonArray();
        for (GuiMessage message : messages) {
            JsonObject entry = new JsonObject();
            try {
                entry.add("json", ChatMessages.toJson(message.content()));
            } catch (RuntimeException e) {
                // Plain text only, below.
            }
            entry.addProperty("text", message.content().getString());
            String source = ChatMessages.source(message);
            if (source != null) entry.addProperty("source", source);
            list.add(entry);
        }
        root.add("messages", list);
        JsonArray sentList = new JsonArray();
        for (String s : sent) sentList.add(s);
        root.add("sent", sentList);

        Path file = path();
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("history.json.tmp");
            Files.writeString(tmp, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Chatlog.LOG.warn("Could not save the chat history to {}", file, e);
        }
    }

    public static @Nullable Contents read() {
        Path file = path();
        if (!Files.isRegularFile(file)) return null;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            List<GuiMessage> messages = new ArrayList<>();
            int unreadable = 0;
            if (root.has("messages")) {
                for (JsonElement element : root.getAsJsonArray("messages")) {
                    JsonObject entry = element.getAsJsonObject();
                    Component content = null;
                    if (entry.has("json")) {
                        try {
                            content = ChatMessages.fromJson(entry.get("json"));
                        } catch (RuntimeException e) {
                            unreadable++;
                        }
                    }
                    if (content == null && entry.has("text")) content = Component.literal(entry.get("text").getAsString());
                    if (content == null) continue;
                    String source = entry.has("source") ? entry.get("source").getAsString() : null;
                    messages.add(ChatMessages.create(ChatHistory.OLD, content, source));
                }
            }
            if (unreadable > 0) Chatlog.LOG.info("{} saved chat messages were read back as plain text", unreadable);
            List<String> sent = new ArrayList<>();
            if (root.has("sent")) for (JsonElement element : root.getAsJsonArray("sent")) sent.add(element.getAsString());
            return new Contents(messages, sent);
        } catch (IOException | RuntimeException e) {
            Chatlog.LOG.warn("Could not read the chat history from {}", file, e);
            return null;
        }
    }
}
