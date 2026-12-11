package ol1v3.chatlog.mixin.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import ol1v3.chatlog.client.ChatHistory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The chat itself. Vanilla's 100-message limits become the configured ones, and the chat that vanilla clears on
 * disconnect ({@code clearMessages(true)}, called only from the HUD's {@code onDisconnected}) is copied first and put
 * back after ({@link ChatHistory}). F3+D ({@code clearMessages(false)}) still clears the chat.
 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @Shadow @Final private List<GuiMessage> allMessages;

    @Unique private List<GuiMessage> chatlog$keptMessages;
    @Unique private List<String> chatlog$keptSent;

    @Unique
    private ChatComponent chatlog$self() {
        return (ChatComponent) (Object) this;
    }

    @Unique
    private List<String> chatlog$sent() {
        return chatlog$self().getRecentChat();
    }

    //? if >=1.20.5 {
    @ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue"}, constant = @Constant(intValue = 100))
    //?} else {
    /*@ModifyConstant(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V", constant = @Constant(intValue = 100))
    *///?}
    private int chatlog$messageLimit(int vanilla) {
        return ChatHistory.maxMessages();
    }

    // Before 1.20.5 the sent history had no limit at all; Chatlog trims it when saving.
    //? if >=1.20.5 {
    @ModifyConstant(method = "addRecentChat", constant = @Constant(intValue = 100))
    private int chatlog$sentLimit(int vanilla) {
        return ChatHistory.maxSentMessages();
    }
    //?}

    @Inject(method = "clearMessages", at = @At("HEAD"))
    private void chatlog$keep(boolean history, CallbackInfo ci) {
        if (!history || !ChatHistory.keep()) return;
        ChatHistory.ensureLoaded(allMessages, chatlog$sent());
        chatlog$keptMessages = new ArrayList<>(allMessages);
        chatlog$keptSent = new ArrayList<>(chatlog$sent());
    }

    @Inject(method = "clearMessages", at = @At("RETURN"))
    private void chatlog$restore(boolean history, CallbackInfo ci) {
        if (chatlog$keptMessages == null) return;
        List<GuiMessage> kept = chatlog$keptMessages;
        List<String> keptSent = chatlog$keptSent;
        chatlog$keptMessages = null;
        chatlog$keptSent = null;
        ChatHistory.restore(chatlog$self(), allMessages, chatlog$sent(), kept, keptSent);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void chatlog$tick(CallbackInfo ci) {
        ChatHistory.tick(chatlog$self(), allMessages, chatlog$sent());
    }
}
