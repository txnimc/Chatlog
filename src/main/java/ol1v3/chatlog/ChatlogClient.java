package ol1v3.chatlog;


/** Client-only setup, called by each loader's client entry after {@link Chatlog#init}. Never runs on a dedicated server. */
public final class ChatlogClient {
    private ChatlogClient() {
    }

    public static void init() {
        Chatlog.LOG.info("{} client ready", Chatlog.NAME);
    }
}
