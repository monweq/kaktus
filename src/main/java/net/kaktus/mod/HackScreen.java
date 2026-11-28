package net.kaktus.mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class HackScreen extends Screen {
    private static final Identifier FACE =
        Identifier.fromNamespaceAndPath("kaktus", "textures/gui/face.png");
    private static final int FACE_PIXELS = 256;
    private static final String TITLE = "U HAVE BEEN HACKED BY KAKTUS";
    private static final String GLITCH = "#$%&@!?/\\<>=+*01";
    private static final String[] LINES = {
        "> connection hijacked...",
        "> movement controls: DISABLED",
        "> camera: LOCKED",
        "> i can see you",
        "> don't look behind you",
        "> KAKTUS is inside your world",
        "> there is no escape",
        "> ...type /helpme if you dare"
    };

    private final Random random = new Random();
    private final StringBuilder typed = new StringBuilder();

    public HackScreen() {
        super(Component.literal("KAKTUS"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Everything is drawn in render().
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int t = Hack.ticks();
        float time = t + delta;

        // The world fades into darkness over the first 3 seconds.
        int dark = (int) Math.min(235, 90 + time * 2.4F);
        g.fill(0, 0, width, height, dark << 24);

        drawFace(g, time);

        // Slow red pulse, like a heartbeat.
        int pulse = (int) (22 + 20 * Math.sin(time * 0.3F));
        g.fill(0, 0, width, height, (pulse << 24) | 0x550000);

        // Scanlines and random tearing bars.
        for (int y = t % 4; y < height; y += 4) g.fill(0, y, width, y + 1, 0x55000000);
        if (random.nextInt(5) == 0) {
            int y = random.nextInt(Math.max(1, height));
            g.fill(0, y, width, y + 1 + random.nextInt(5), 0x66FF0000);
        }

        drawTitle(g, t);
        drawTerminal(g, t);

        String input = "> " + typed + (t / 8 % 2 == 0 ? "_" : "");
        g.drawCenteredString(font, input, width / 2, height - 18, 0xFF55FF55);
    }

    /** The face starts tiny and creeps toward you for 40 seconds, then stays there. */
    private void drawFace(GuiGraphics g, float time) {
        float progress = Math.min(1.0F, time / 800.0F);
        float size = height * (0.08F + 1.5F * progress * progress);
        float shake = progress * 3.0F;
        float x = width / 2.0F - size / 2 + (random.nextFloat() - 0.5F) * shake;
        float y = height / 2.0F - size / 2 + (random.nextFloat() - 0.5F) * shake;
        int alpha = (int) Math.min(255, 40 + time * 2);

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size / FACE_PIXELS, size / FACE_PIXELS);
        g.blit(RenderPipelines.GUI_TEXTURED, FACE, 0, 0, 0.0F, 0.0F,
            FACE_PIXELS, FACE_PIXELS, FACE_PIXELS, FACE_PIXELS, FACE_PIXELS, FACE_PIXELS,
            (alpha << 24) | 0xFFFFFF);
        g.pose().popMatrix();
    }

    /** Big shaking title with a red/cyan split and corrupted letters. */
    private void drawTitle(GuiGraphics g, int t) {
        StringBuilder text = new StringBuilder(TITLE);
        // The words type themselves out, then keep glitching.
        text.setLength(Math.min(TITLE.length(), t / 2));
        if (t % 50 > 38) {
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) != ' ' && random.nextInt(6) == 0) {
                    text.setCharAt(i, GLITCH.charAt(random.nextInt(GLITCH.length())));
                }
            }
        }

        String shown = text.toString();
        float scale = Math.min(3.0F, (width - 20) / (float) font.width(TITLE));
        int jx = random.nextInt(3) - 1;
        int jy = random.nextInt(3) - 1;
        int split = random.nextInt(12) == 0 ? 4 : 1;
        int left = -font.width(TITLE) / 2;

        g.pose().pushMatrix();
        g.pose().translate(width / 2.0F, height * 0.18F);
        g.pose().scale(scale, scale);
        g.drawString(font, shown, left - split + jx, jy, 0xAA00FFFF, false);
        g.drawString(font, shown, left + split + jx, jy, 0xCCFF0000, false);
        g.drawString(font, shown, left + jx, jy, 0xFFFFFFFF, false);
        g.pose().popMatrix();
    }

    private void drawTerminal(GuiGraphics g, int t) {
        int count = Math.min(LINES.length, t / 50);
        for (int i = 0; i < count; i++) {
            g.drawString(font, LINES[i], 8, height - 125 + i * 12, 0xFFCC2222, true);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int c = event.codepoint();
        if (typed.length() < 32 && c >= 32 && c < 127) typed.append((char) c);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_BACKSPACE && !typed.isEmpty()) {
            typed.deleteCharAt(typed.length() - 1);
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            if (typed.toString().trim().equalsIgnoreCase("/helpme")) {
                Hack.stop();
                Messages.show("You escaped... for now.");
            } else {
                typed.setLength(0);
            }
        }
        return true; // swallow every other key
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
