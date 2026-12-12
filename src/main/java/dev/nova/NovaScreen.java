package dev.nova;

import dev.nova.module.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class NovaScreen extends Screen {
    private static final int COLS = 3, TILE_H = 46, GAP = 6, HEADER = 30;
    private int scroll;

    public NovaScreen() { super(Component.literal("Nova")); }

    private int panelW() { return Math.max(120, Math.min(400, width - 20)); }
    private int panelH() { return Math.max(120, Math.min(230, height - 20)); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int tileW() { return Math.max(1, (panelW() - GAP * (COLS + 1)) / COLS); }
    private int tileX(int i) { return left() + GAP + (i % COLS) * (tileW() + GAP); }
    private int tileY(int i) { return top() + HEADER + (i / COLS) * (TILE_H + GAP) - scroll; }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), w = panelW(), h = panelH();
        g.fill(x, y, x + w, y + h, 0xF0111A2E);
        g.text(font, "NOVA", x + 10, y + 7, 0xFF5AB4FF, true);
        String count = Modules.ALL.size() + " MODULES  |  CLICK TO TOGGLE";
        g.text(font, count, x + 10, y + 19, 0xFF9AAAC4, true);
        g.enableScissor(x, y + HEADER, x + w, y + h - GAP);
        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int tx = tileX(i), ty = tileY(i), tw = tileW();
            g.fill(tx, ty, tx + tw, ty + TILE_H, 0xFF1A2744);
            String name = m.name;
            g.text(font, mark(name), tx + 5, ty + 5, 0xFF7186A8, false);
            int split = name.length();
            while (split > 0 && font.width(name.substring(0, split)) > tw - 8) {
                split = name.lastIndexOf(' ', split - 1);
                if (split < 0) { split = name.length(); break; }
            }
            if (split < name.length() && split > 0) {
                g.centeredText(font, name.substring(0, split), tx + tw / 2, ty + 5, 0xFFFFFFFF);
                g.centeredText(font, name.substring(split + 1), tx + tw / 2, ty + 16, 0xFFFFFFFF);
            } else {
                g.centeredText(font, name, tx + tw / 2, ty + 10, 0xFFFFFFFF);
            }
            g.fill(tx, ty + TILE_H - 16, tx + tw, ty + TILE_H, m.enabled ? 0xFF287FC1 : 0xFF35446A);
            g.centeredText(font, m.enabled ? "ON" : "OFF", tx + tw / 2, ty + TILE_H - 12, 0xFFFFFFFF);
        }
        g.disableScissor();
    }

    private String mark(String name) {
        String[] words = name.split(" ");
        if (words.length == 1) return words[0].substring(0, 1).toUpperCase();
        return (words[0].substring(0, 1) + words[1].substring(0, 1)).toUpperCase();
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0 && my >= top() + HEADER && my < top() + panelH() - GAP) {
            for (int i = 0; i < Modules.ALL.size(); i++) {
                if (mx >= tileX(i) && mx < tileX(i) + tileW() && my >= tileY(i) && my < tileY(i) + TILE_H) {
                    Modules.ALL.get(i).toggle(minecraft);
                    Config.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int rows = (Modules.ALL.size() + COLS - 1) / COLS;
        int max = Math.max(0, rows * (TILE_H + GAP) - (panelH() - HEADER - GAP));
        scroll = Math.clamp(scroll - (int) (scrollY * 20), 0, max);
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
