package ol1v3.chatlog;

import ol1v3.chatlog.config.AllConfigs;

/** Client-only setup, called by each loader's client entry after {@link Chatlog#init}. Never runs on a dedicated server. */
public final class ChatlogClient {
    private ChatlogClient() {
    }

    public static void init() {
        AllConfigs.register();
        Chatlog.LOG.info("{} client ready", Chatlog.NAME);
    }
}
