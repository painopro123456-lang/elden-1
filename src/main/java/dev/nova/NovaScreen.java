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
        int editX = x + w - 88;
        int editY = y + 5;
        g.fill(editX, editY, editX + 78, editY + 20, 0xFF24476B);
        g.centeredText(font, "EDIT HUD", editX + 39, editY + 6, 0xFFFFFFFF);
        g.enableScissor(x, y + HEADER, x + w, y + h - GAP);
        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int tx = tileX(i), ty = tileY(i), tw = tileW();
            g.fill(tx, ty, tx + tw, ty + TILE_H, 0xFF1A2744);
            String name = m.name;
            // Plain, readable module tiles: no decorative initials or invented icons.
            int textY = ty + 9;
            String shown = name;
            while (!shown.isEmpty() && font.width(shown) > tw - 16) {
                shown = shown.substring(0, shown.length() - 1);
            }
            if (!shown.equals(name)) shown = shown.length() > 2 ? shown.substring(0, shown.length() - 2) + ".." : shown;
            g.text(font, shown, tx + 8, textY, 0xFFFFFFFF, true);
            g.fill(tx, ty + TILE_H - 16, tx + tw, ty + TILE_H, m.enabled ? 0xFF287FC1 : 0xFF35446A);
            g.centeredText(font, m.enabled ? "ON" : "OFF", tx + tw / 2, ty + TILE_H - 12, 0xFFFFFFFF);
        }
        g.disableScissor();
    }


    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int editX = left() + panelW() - 88;
        int editY = top() + 5;
        if (event.button() == 0 && mx >= editX && mx <= editX + 78
                && my >= editY && my <= editY + 20) {
            minecraft.setScreen(new HudEditorScreen());
            return true;
        }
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
