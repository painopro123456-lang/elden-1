package dev.nova.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NovaSettingsScreen extends Screen {
    public NovaSettingsScreen() { super(Component.literal("NOVA SETTINGS")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        clearWidgets();
        int center=width/2, top=Math.max(36,height/2-95);
        addRenderableWidget(Button.builder(Component.literal("-5"), b -> {
            NovaMenu.MODULES.adjustWideFov(-5); rebuildWidgets();
        }).bounds(center-105,top+48,48,24).build());
        addRenderableWidget(Button.builder(Component.literal("+5"), b -> {
            NovaMenu.MODULES.adjustWideFov(5); rebuildWidgets();
        }).bounds(center+57,top+48,48,24).build());
        addRenderableWidget(Button.builder(Component.literal("Reset FOV"), b -> {
            NovaMenu.MODULES.adjustWideFov(110-NovaMenu.MODULES.wideFov()); rebuildWidgets();
        }).bounds(center-50,top+48,100,24).build());
        addRenderableWidget(Button.builder(Component.literal("HUD editor"), b -> minecraft.gui.setScreen(new HudEditorScreen()))
            .bounds(center-105,top+94,100,24).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(center+5,top+94,100,24).build());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        super.extractRenderState(g,mx,my,delta);
        int center=width/2,top=Math.max(36,height/2-95);
        g.fill(center-140,top,center+140,top+145,0xE916202B);
        g.fill(center-140,top,center-136,top+145,0xFF8CDBFF);
        g.centeredText(font,Component.literal("NOVA SETTINGS"),center,top+14,0xFFF2F7FC);
        g.centeredText(font,Component.literal("Wide FOV: "+NovaMenu.MODULES.wideFov()+"°"),center,top+32,0xFFB8C7D6);
        g.centeredText(font,Component.literal("Applies while the Wide FOV module is enabled."),center,top+78,0xFF91A2B4);
    }

    @Override public void onClose() { minecraft.gui.setScreen(new NovaScreen()); }
}
