package dev.nova.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class HudEditorScreen extends Screen {
    private static final List<String> IDS = List.of("INFO","ARMOR","KEYS");
    private String selected = "INFO";
    public HudEditorScreen() { super(Component.literal("NOVA HUD EDITOR")); }
    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        clearWidgets();
        int y = Math.max(40, height / 2 - 100);
        for (int i = 0; i < IDS.size(); i++) {
            String id = IDS.get(i);
            addRenderableWidget(Button.builder(Component.literal((HudLayout.visible(id) ? "VISIBLE  " : "HIDDEN  ") + id), b -> {
                selected = id; HudLayout.toggleVisible(id); rebuildWidgets();
            }).bounds(width / 2 - 105, y + i * 34, 210, 26).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Move left"), b -> move(-8, 0)).bounds(width / 2 - 105, y + 185, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Move right"), b -> move(8, 0)).bounds(width / 2 + 5, y + 185, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Move up"), b -> move(0, -8)).bounds(width / 2 - 105, y + 213, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Move down"), b -> move(0, 8)).bounds(width / 2 + 5, y + 213, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Reset layout"), b -> { HudLayout.reset(); rebuildWidgets(); }).bounds(width / 2 - 105, y + 245, 100, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width / 2 + 5, y + 245, 100, 22).build());
    }

    private void move(int dx, int dy) {
        int defaultX = selected.equals("KEYS") ? width - 82 : 6;
        int defaultY = selected.equals("KEYS") ? height - 62 : selected.equals("ARMOR") ? 76 : 6;
        int x = HudLayout.x(selected, defaultX) + dx;
        int y = HudLayout.y(selected, defaultY) + dy;
        int widgetW = selected.equals("KEYS") ? 64 : 160;
        int widgetH = selected.equals("KEYS") ? 58 : 48;
        HudLayout.move(selected, Math.max(0, Math.min(width - widgetW, x)), Math.max(0, Math.min(height - widgetH, y)));
        HudLayout.save();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(width / 2 - 130, height / 2 - 145, width / 2 + 130, height / 2 + 150, 0xE916202B);
        super.extractRenderState(g, mx, my, delta);
        g.centeredText(font, Component.literal("NOVA / HUD EDITOR"), width / 2, height / 2 - 132, 0xFFF2F7FC);
        g.centeredText(font, Component.literal("Choose a HUD, show/hide it, then move it in 8px steps."), width / 2, height / 2 - 118, 0xFF91A2B4);
    }

    @Override public void onClose() { minecraft.gui.setScreen(null); }
}
