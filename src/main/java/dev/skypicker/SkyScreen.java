package dev.skypicker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class SkyScreen extends Screen {
    private static final int COLS = 4, W = 88, H = 24, GAP = 4;
    private static final int PANEL_W = COLS * W + (COLS - 1) * GAP + 16;

    public SkyScreen() {
        super(Component.literal("Sky Picker"));
    }

    private int panelH() {
        int rows = (Sky.values().length + COLS - 1) / COLS;
        return 30 + rows * (H + GAP) + 4;
    }

    private int left() { return (width - PANEL_W) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int cardX(int i) { return left() + 8 + (i % COLS) * (W + GAP); }
    private int cardY(int i) { return top() + 28 + (i / COLS) * (H + GAP); }

    private boolean over(int i, double mx, double my) {
        return mx >= cardX(i) && mx < cardX(i) + W && my >= cardY(i) && my < cardY(i) + H;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int accent = SkyPicker.current.horizon;

        neonBox(g, left(), top(), PANEL_W, panelH(), accent, 0xE60B0B14);
        g.centeredText(font, "SKY PICKER", width / 2, top() + 9, 0xFFFFFFFF);
        g.fill(left() + 30, top() + 21, left() + PANEL_W - 30, top() + 22, accent);

        g.centeredText(font, "X", left() + PANEL_W - 13, top() + 9, 0xFFFF6B7A);

        Sky[] skies = Sky.values();
        for (int i = 0; i < skies.length; i++) {
            Sky sky = skies[i];
            int x = cardX(i), y = cardY(i);
            boolean selected = sky == SkyPicker.current;
            boolean hover = over(i, mouseX, mouseY);

            if (selected || hover) neonBox(g, x, y, W, H, sky.horizon, hover ? 0xFF23233A : 0xFF17172A);
            else rounded(g, x, y, W, H, 0xFF17172A);

            g.centeredText(font, sky.label, x + W / 2, y + 5, selected ? 0xFFFFFFFF : 0xFFC9C9D6);
            // color preview bar: top color fading into horizon color
            for (int px = 0; px < W - 16; px++) {
                g.fill(x + 8 + px, y + 17, x + 9 + px, y + 20, mix(sky.top, sky.horizon, px / (float) (W - 17)));
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int right = left() + PANEL_W;
            if (event.x() >= right - 22 && event.x() < right - 4 && event.y() >= top() + 4 && event.y() < top() + 20) {
                minecraft.setScreen(null);
                return true;
            }
            Sky[] skies = Sky.values();
            for (int i = 0; i < skies.length; i++) {
                if (over(i, event.x(), event.y())) {
                    SkyPicker.select(skies[i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // one press of Esc or the menu key goes straight back to the game
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || SkyPicker.openKey.matches(event)) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Rounded rectangle with a neon outline and soft glow. */
    private static void neonBox(GuiGraphicsExtractor g, int x, int y, int w, int h, int color, int inside) {
        int rgb = color & 0xFFFFFF;
        rounded(g, x - 3, y - 3, w + 6, h + 6, 0x18000000 | rgb);
        rounded(g, x - 2, y - 2, w + 4, h + 4, 0x30000000 | rgb);
        rounded(g, x - 1, y - 1, w + 2, h + 2, 0xFF000000 | rgb);
        rounded(g, x, y, w, h, inside);
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        int[] inset = {4, 2, 1, 1};
        for (int i = 0; i < inset.length; i++) {
            g.fill(x + inset[i], y + i, x + w - inset[i], y + i + 1, color);
            g.fill(x + inset[i], y + h - 1 - i, x + w - inset[i], y + h - i, color);
        }
        g.fill(x, y + inset.length, x + w, y + h - inset.length, color);
    }

    private static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (a >> shift) & 0xFF, to = (b >> shift) & 0xFF;
            out |= (int) (from + (to - from) * t) << shift;
        }
        return out;
    }
}
