package dev.nova.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class NovaScreen extends Screen {
    private ModuleRegistry.Category selected = ModuleRegistry.Category.HUD;
    private int page = 0;
    private static final int PAGE_SIZE = 12;

    public NovaScreen() { super(Component.literal("NOVA")); }
    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        clearWidgets();
        int panelW = Math.min(820, width - 32);
        int left = (width - panelW) / 2;
        int top = Math.max(20, (height - 440) / 2);
        int tabY = top + 42;
        int tabW = (panelW - 32) / ModuleRegistry.Category.values().length;
        for (int i = 0; i < ModuleRegistry.Category.values().length; i++) {
            ModuleRegistry.Category category = ModuleRegistry.Category.values()[i];
            addRenderableWidget(Button.builder(Component.literal(category.name()), b -> {
                selected = category; page = 0; rebuildWidgets();
            }).bounds(left + 16 + i * tabW, tabY, tabW - 4, 22).build());
        }

        List<ModuleRegistry.Module> modules = filteredModules();
        int pages = Math.max(1, (modules.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int start = page * PAGE_SIZE;
        for (int i = start; i < Math.min(modules.size(), start + PAGE_SIZE); i++) {
            ModuleRegistry.Module module = modules.get(i);
            int col = (i - start) / 6;
            int row = (i - start) % 6;
            int x = left + 18 + col * ((panelW - 44) / 2);
            int y = top + 84 + row * 42;
            addRenderableWidget(Button.builder(
                Component.literal((module.implemented() ? (module.enabled() ? "ON   " : "OFF  ") : "SOON  ") + module.name()),
                b -> { if (module.implemented()) { module.toggle(); rebuildWidgets(); } }
            ).bounds(x, y, (panelW - 56) / 2, 30).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Previous"), b -> { page = Math.max(0, page - 1); rebuildWidgets(); })
            .bounds(left + 18, top + 350, 90, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Next"), b -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); })
            .bounds(left + panelW - 108, top + 350, 90, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Settings"), b -> minecraft.gui.setScreen(new NovaSettingsScreen()))
            .bounds(left + panelW / 2 - 145, top + 390, 90, 22).build());
        addRenderableWidget(Button.builder(Component.literal("HUD editor"), b -> minecraft.gui.setScreen(new HudEditorScreen()))
            .bounds(left + panelW / 2 - 45, top + 390, 90, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(left + panelW / 2 + 55, top + 390, 90, 22).build());
    }

    private List<ModuleRegistry.Module> filteredModules() {
        List<ModuleRegistry.Module> result = new ArrayList<>();
        for (ModuleRegistry.Module module : NovaMenu.MODULES.all()) if (module.category() == selected) result.add(module);
        return result;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelW = Math.min(820, width - 32);
        int left = (width - panelW) / 2;
        int top = Math.max(20, (height - 440) / 2);
        graphics.fill(left, top, left + panelW, top + 430, 0xF20B1018);
        graphics.fill(left, top, left + 4, top + 430, 0xFF8CDBFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(font, Component.literal("NOVA  /  " + NovaMenu.MODULES.readyCount() + " READY  •  " + NovaMenu.MODULES.count() + " TOTAL"), left + 18, top + 14, 0xFFF2F7FC);
        graphics.text(font, Component.literal("Right Shift: menu     Right Alt: HUD editor"), left + 18, top + 28, 0xFF91A2B4);
    }

    @Override public void onClose() { minecraft.gui.setScreen(null); }
}
