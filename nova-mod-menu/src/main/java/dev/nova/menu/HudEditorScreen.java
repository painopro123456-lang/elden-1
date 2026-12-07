package dev.nova.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class HudEditorScreen extends Screen {
    private static final List<String> IDS = List.of("INFO","ARMOR","KEYS","EFFECTS","TARGET");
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
        int x = HudLayout.x(selected, 8) + dx;
        int y = HudLayout.y(selected, 8) + dy;
        HudLayout.move(selected, Math.max(0, Math.min(width - 20, x)), Math.max(0, Math.min(height - 20, y)));
        HudLayout.save();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        g.fill(width / 2 - 130, height / 2 - 145, width / 2 + 130, height / 2 + 150, 0xE916202B);
        g.centeredText(font, Component.literal("NOVA / HUD EDITOR"), width / 2, height / 2 - 132, 0xFFF2F7FC);
        g.centeredText(font, Component.literal("Choose a HUD, show/hide it, then move it in 8px steps."), width / 2, height / 2 - 118, 0xFF91A2B4);
    }

    @Override public void onClose() { minecraft.gui.setScreen(null); }
}
