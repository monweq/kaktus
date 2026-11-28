package net.kaktus.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Messages {
    public static void show(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[KAKTUS] " + text), true);
        }
    }
}
