package dev.nova.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class NovaScreen extends Screen {
    private static final int BG = 0xF20B1018;
    private static final int PANEL = 0xF216202B;
    private static final int CARD = 0xF21C2835;
    private static final int ACCENT = 0xFF8CDBFF;
    private static final int MUTED = 0xFF91A2B4;
    private ModuleRegistry.Category selected = ModuleRegistry.Category.HUD;
    private String query = "";
    private int scroll;
    private boolean searchFocused;

    public NovaScreen() { super(Component.literal("NOVA")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int w = Math.min(900, width - 36), h = Math.min(560, height - 36);
        int x = (width - w) / 2, y = (height - h) / 2;
        ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + 5, y + h, ACCENT);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 62, PANEL);
        ctx.drawText(textRenderer, "NOVA", x + 24, y + 17, 0xFFF2F7FC, false);
        ctx.drawText(textRenderer, "MODULE CONTROL  /  " + NovaMenu.MODULES.count() + " MODULES", x + 24, y + 34, MUTED, false);
        ctx.drawText(textRenderer, "RIGHT SHIFT  /  CLOSE", x + w - 154, y + 25, MUTED, false);

        int sideX = x + 18, sideY = y + 78;
        ctx.fill(sideX, sideY, sideX + 154, y + h - 18, PANEL);
        int i = 0;
        for (ModuleRegistry.Category category : ModuleRegistry.Category.values()) {
            int cy = sideY + 12 + i * 42;
            boolean active = selected == category;
            if (active) ctx.fill(sideX + 7, cy - 6, sideX + 147, cy + 25, 0xFF263B4B);
            ctx.drawText(textRenderer, category.name(), sideX + 17, cy + 3,
                active ? ACCENT : MUTED, false);
            i++;
        }

        int contentX = sideX + 172, contentW = w - 208;
        long categoryCount = NovaMenu.MODULES.all().stream().filter(m -> m.category() == selected).count();
        ctx.drawText(textRenderer, selected.name() + " MODULES  /  " + categoryCount, contentX, sideY + 3, 0xFFF2F7FC, false);
        int searchY = sideY + 20;
        ctx.fill(contentX, searchY, contentX + contentW, searchY + 22,
            searchFocused ? 0xFF263B4B : 0xFF18232E);
        ctx.drawText(textRenderer, "SEARCH  " + (query.isEmpty() ? "Type to filter modules..." : query),
            contentX + 8, searchY + 7, searchFocused ? 0xFFF2F7FC : MUTED, false);

        int rowY = sideY + 53;
        for (ModuleRegistry.Module module : NovaMenu.MODULES.all()) {
            if (module.category() != selected ||
                !module.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            int cy = rowY - scroll;
            if (cy >= sideY + 48 && cy + 54 <= y + h - 48) {
                ctx.fill(contentX, cy, contentX + contentW, cy + 54, CARD);
                ctx.drawText(textRenderer, module.name(), contentX + 14, cy + 10, 0xFFF2F7FC, false);
                ctx.drawText(textRenderer, module.description(), contentX + 14, cy + 29, MUTED, false);
                int sx = contentX + contentW - 58, sy = cy + 17;
                ctx.fill(sx, sy, sx + 42, sy + 20, module.enabled() ? 0xFF2F7895 : 0xFF394653);
                ctx.fill(sx + (module.enabled() ? 24 : 3), sy + 3,
                    sx + (module.enabled() ? 39 : 18), sy + 17, 0xFFF4F8FB);
            }
            rowY += 62;
        }
        ctx.drawText(textRenderer, "Click a module to toggle  •  Search by typing  •  Scroll to explore  •  ESC to close",
            contentX, y + h - 27, MUTED, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int w = Math.min(900, width - 36), h = Math.min(560, height - 36);
        int x = (width - w) / 2, y = (height - h) / 2;
        int sideX = x + 18, sideY = y + 78;
        int contentX = sideX + 172, contentW = w - 208;
        searchFocused = mouseX >= contentX && mouseX <= contentX + contentW
            && mouseY >= sideY + 20 && mouseY <= sideY + 42;
        if (mouseX >= sideX && mouseX <= sideX + 154 && mouseY >= sideY && mouseY < y + h - 18) {
            int index = (int)((mouseY - (sideY + 6)) / 42);
            if (index >= 0 && index < ModuleRegistry.Category.values().length) {
                selected = ModuleRegistry.Category.values()[index]; scroll = 0; return true;
            }
        }
        int rowY = sideY + 53;
        for (ModuleRegistry.Module module : NovaMenu.MODULES.all()) {
            if (module.category() != selected ||
                !module.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            int cy = rowY - scroll;
            if (cy >= sideY + 48 && cy + 54 <= y + h - 48 &&
                mouseX >= contentX && mouseX <= contentX + contentW &&
                mouseY >= cy && mouseY <= cy + 54) { module.toggle(); return true; }
            rowY += 62;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int w = Math.min(900, width - 36), h = Math.min(560, height - 36);
        int x = (width - w) / 2, y = (height - h) / 2;
        int contentX = x + 190, contentW = w - 208;
        int top = y + 126, bottom = y + h - 48;
        if (mouseX < contentX || mouseX > contentX + contentW || mouseY < top || mouseY > bottom) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        long count = NovaMenu.MODULES.all().stream().filter(m -> m.category() == selected && m.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).count();
        int maxScroll = Math.max(0, (int)count * 62 - (bottom - top));
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int)Math.round(verticalAmount * 28)));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32 && chr != 127 && query.length() < 48) { query += chr; scroll = 0; return true; }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && searchFocused && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1); scroll = 0; return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (searchFocused) { searchFocused = false; return true; }
            close(); return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
