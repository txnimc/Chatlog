package ol1v3.chatlog.platform.fabric;

//? fabric {
import ol1v3.chatlog.ChatlogClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ChatlogClient.init();
    }
}
//?}
