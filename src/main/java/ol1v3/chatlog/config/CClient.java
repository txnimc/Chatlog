package ol1v3.chatlog.config;

import toni.lib.config.ConfigBase;

public class CClient extends ConfigBase {

    public final ConfigInt maxMessages = i(2000, 100, 32768, "Max Messages",
        "How many chat messages are kept and can be scrolled back to. Vanilla keeps 100.");
    public final ConfigInt maxSentMessages = i(500, 100, 32768, "Max Sent Messages",
        "How many of your own sent messages and commands the up arrow can bring back. Vanilla keeps 100.");
    public final ConfigBool keepOnDisconnect = b(true, "Keep On Disconnect",
        "Keep the chat and your sent messages when you leave a world or server, instead of clearing them.");
    public final ConfigBool saveToDisk = b(true, "Save Between Restarts",
        "Also save the chat to chatlog/history.json in the game folder, so it is still there after a restart.",
        "Needs Keep On Disconnect.");
    public final ConfigBool sessionSeparator = b(true, "Session Separator",
        "Mark where each session starts in the chat history with a line naming the world or server and the time.",
        "It is added quietly: it only shows when you open the chat and scroll back, never as a new message.");

    @Override
    public String getName() {
        return "client";
    }
}
