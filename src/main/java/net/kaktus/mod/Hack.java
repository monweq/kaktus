package net.kaktus.mod;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Keeps the fake hack running until /helpme is typed. */
public final class Hack {
    private static final SoundEvent SOUND = SoundEvent.createVariableRangeEvent(
        Identifier.fromNamespaceAndPath("kaktus", "hack"));

    private static boolean active;
    private static int ticks;
    private static HackScreen screen;
    private static SoundInstance sound;

    public static void start() {
        if (active) return;
        active = true;
        ticks = 0;
        screen = new HackScreen();
        // The screen opens on the next tick, after the chat box has closed.
    }

    public static void stop() {
        if (!active) return;
        active = false;
        Minecraft mc = Minecraft.getInstance();
        if (sound != null) mc.getSoundManager().stop(sound);
        sound = null;
        if (mc.screen == screen) mc.setScreen(null);
        screen = null;
    }

    public static int ticks() {
        return ticks;
    }

    static void tick(Minecraft mc) {
        if (!active || mc.player == null) return;
        ticks++;

        // An open screen blocks walking, jumping, crouching, sneaking and looking around.
        if (mc.screen != screen) {
            KeyMapping.releaseAll();
            mc.setScreen(screen);
        }

        // Start the sound, and restart it each time it ends (it is 20 seconds long).
        if (sound == null || (ticks % 20 == 0 && !mc.getSoundManager().isActive(sound))) {
            mc.getMusicManager().stopPlaying();
            sound = SimpleSoundInstance.forUI(SOUND, 1.0F, 1.0F);
            mc.getSoundManager().play(sound);
        }
    }
}
