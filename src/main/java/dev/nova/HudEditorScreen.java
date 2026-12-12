package dev.nova;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Grid editor for moving the existing traditional HUD groups. */
public final class HudEditorScreen extends Screen {
    private static final int GRID = 8;
    private String dragging;
    private int startMouseX, startMouseY, startOffsetX, startOffsetY;

    public HudEditorScreen() { super(Component.literal("NOVA HUD Editor")); }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99060910);

        for (int x = 0; x <= width; x += GRID) {
            g.fill(x, 0, x + 1, height, 0x223D6688);
        }
        for (int y = 0; y <= height; y += GRID) {
            g.fill(0, y, width, y + 1, 0x223D6688);
        }

        g.fill(8, 8, width - 8, 30, 0xD9101725);
        g.text(font, "NOVA HUD EDITOR", 16, 15, 0xFFFFFFFF, true);
        g.text(font, "DRAG TO MOVE  ·  SNAPS TO GRID  ·  ESC TO SAVE", 150, 15, 0xFF9BAAC0, true);

        drawGroup(g, "array", "HUD ARRAY", width - 178, 38, 166, 48,
                new String[]{"FPS  144", "Ping  32 ms", "Coordinates  120  64  -40"});
        drawGroup(g, "armor", "ARMOR STATUS", width - 154, 96, 142, 30,
                new String[]{"[■] [■] [■] [■]"});
        drawGroup(g, "keystrokes", "KEYSTROKES", 8, height - 126, 100, 112,
                new String[]{"      W", "   A  S  D", "     SPACE", " LMB       RMB"});
        drawGroup(g, "cps", "CPS", 8, height - 148, 54, 16,
                new String[]{"8 CPS"});

        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void drawGroup(GuiGraphicsExtractor g, String id, String title,
                           int baseX, int baseY, int w, int h, String[] preview) {
        int x = baseX + HudLayout.x(id);
        int y = baseY + HudLayout.y(id);
        boolean active = id.equals(dragging);
        g.fill(x, y, x + w, y + h, active ? 0xEE244B70 : 0xD9162030);
        g.fill(x, y, x + w, y + 2, active ? 0xFF73C5FF : 0xFF477FA8);
        g.text(font, title, x + 6, y + 5, 0xFF9DC9E8, true);
        int lineY = y + 17;
        for (String line : preview) {
            if (lineY + font.lineHeight > y + h) break;
            g.text(font, line, x + 6, lineY, 0xFFFFFFFF, true);
            lineY += font.lineHeight + 1;
        }
        if (active) g.fill(x + w - 4, y + h - 4, x + w, y + h, 0xFF9AD7FF);
    }

    private int[] bounds(String id) {
        return switch (id) {
            case "array" -> new int[]{width - 178 + HudLayout.x(id), 38 + HudLayout.y(id), 166, 48};
            case "armor" -> new int[]{width - 154 + HudLayout.x(id), 96 + HudLayout.y(id), 142, 30};
            case "keystrokes" -> new int[]{8 + HudLayout.x(id), height - 126 + HudLayout.y(id), 100, 112};
            case "cps" -> new int[]{8 + HudLayout.x(id), height - 148 + HudLayout.y(id), 54, 16};
            default -> new int[]{0, 0, 0, 0};
        };
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            String[] ids = {"cps", "keystrokes", "armor", "array"};
            for (String id : ids) {
                int[] b = bounds(id);
                if (event.x() >= b[0] && event.x() <= b[0] + b[2]
                        && event.y() >= b[1] && event.y() <= b[1] + b[3]) {
                    dragging = id;
                    startMouseX = (int) event.x();
                    startMouseY = (int) event.y();
                    startOffsetX = HudLayout.x(id);
                    startOffsetY = HudLayout.y(id);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null && event.button() == 0) {
            HudLayout.set(dragging, startOffsetX + (int) Math.round(event.x() - startMouseX),
                    startOffsetY + (int) Math.round(event.y() - startMouseY));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && dragging != null) {
            dragging = null;
            Config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}
