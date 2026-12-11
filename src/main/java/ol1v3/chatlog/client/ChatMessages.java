package ol1v3.chatlog.client;

import com.google.gson.JsonElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
//?}
//? if >=1.20.5 {
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ComponentSerialization;
//?}

/** The version-specific parts: making chat messages and turning their text into JSON and back. */
public final class ChatMessages {
    //? if >=1.20.5 {
    private static @Nullable RegistryAccess registries;
    //?}

    private ChatMessages() {
    }

    /** A copy of a message from an earlier session, long faded. */
    public static GuiMessage aged(GuiMessage message) {
        //? if >=26.1 {
        return new GuiMessage(ChatHistory.OLD, message.content(), message.signature(), message.source(), message.tag());
        //?} else {
        /*return new GuiMessage(ChatHistory.OLD, message.content(), message.signature(), message.tag());
        *///?}
    }

    /** A message Chatlog adds itself: the separator (system), or one read back from disk. */
    public static GuiMessage create(int addedTime, Component content, boolean system) {
        return create(addedTime, content, system ? "SYSTEM_CLIENT" : null);
    }

    public static GuiMessage create(int addedTime, Component content, @Nullable String source) {
        //? if >=26.1 {
        GuiMessageSource parsed = GuiMessageSource.SYSTEM_SERVER;
        if (source != null) {
            try {
                parsed = GuiMessageSource.valueOf(source);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return new GuiMessage(addedTime, content, null, parsed, null);
        //?} else {
        /*return new GuiMessage(addedTime, content, null, null);
        *///?}
    }

    /** Where the message came from (player, server, client), for the chat visibility filter of 26.1+. */
    public static @Nullable String source(GuiMessage message) {
        //? if >=26.1 {
        return message.source().name();
        //?} else {
        /*return null;
        *///?}
    }

    /** Keeps the registries of the world being played, so hover items with enchantments can be written. */
    public static void rememberRegistries(Minecraft mc) {
        //? if >=1.20.5 {
        if (mc.level != null) registries = mc.level.registryAccess();
        //?}
    }

    //? if >=1.20.5 {
    private static RegistryAccess registries() {
        RegistryAccess access = registries;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) access = mc.level.registryAccess();
        return access != null ? access : RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }
    //?}

    public static JsonElement toJson(Component component) {
        //? if >=1.20.5 {
        return ComponentSerialization.CODEC.encodeStart(registries().createSerializationContext(JsonOps.INSTANCE), component).getOrThrow();
        //?} else {
        /*return Component.Serializer.toJsonTree(component);
        *///?}
    }

    public static Component fromJson(JsonElement json) {
        //? if >=1.20.5 {
        return ComponentSerialization.CODEC.parse(registries().createSerializationContext(JsonOps.INSTANCE), json).getOrThrow();
        //?} else {
        /*Component component = Component.Serializer.fromJson(json);
        if (component == null) throw new IllegalArgumentException("empty component");
        return component;
        *///?}
    }
}
