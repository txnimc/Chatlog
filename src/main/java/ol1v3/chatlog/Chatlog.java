package ol1v3.chatlog;

import ol1v3.chatlog.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class Chatlog {
    public static final String MOD_ID = "chatlog";
    public static final String NAME = "Chatlog";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private Chatlog() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
