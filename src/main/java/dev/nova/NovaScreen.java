package dev.nova;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

public final class NovaScreen extends Screen {
    private static final int WHITE = 0xFFF0F3FA;
    private static final int MUTED = 0xFF8A94A8;
    private static final int PANEL = 0xF20D111B;
    private static final int TILE = 0xD9141B28;
    private static final int LINE = 0x332D3749;
    private static final String[] CATEGORIES = {"All", "Enabled", "Visual", "HUD", "Utility", "Performance", "World", "Chat", "Audio", "Input"};

    private String category = "All";
    private String profile = "PvP";
    private String search = "";
    private boolean searchFocused;
    private boolean capturingKey;
    private int lastSearchCharacter = -1;
    private long lastSearchCharacterNanos;
    private long lastSearchBackspaceNanos;
    private NovaModule selected = NovaModules.get("zoom");
    private int scrollRow;
    private int windowX, windowY, windowW, windowH;
    private int gridX, gridY, gridW, gridH, tileW, columns, visibleRows;
    private final List<TileBounds> tileBounds = new ArrayList<>();
    private final List<TileBounds> quickBounds = new ArrayList<>();
    private final List<TileBounds> categoryBounds = new ArrayList<>();
    private TileBounds searchBounds, enabledBounds, keybindBounds, resetBounds;

    public NovaScreen() {
        super(Component.literal("Nova Studio"));
        if (selected == null && !NovaModules.all().isEmpty()) selected = NovaModules.all().get(0);
        profile = NovaClient.CONFIG.activeProfile;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, width, height, 0x76050A12);
        windowW = Math.min(1160, Math.max(620, width - 20));
        windowH = Math.min(720, Math.max(390, height - 18));
        windowX = (width - windowW) / 2;
        windowY = (height - windowH) / 2;
        round(graphics, windowX - 4, windowY + 10, windowW + 8, windowH + 8, 0x33000000);
        round(graphics, windowX, windowY, windowW, windowH, PANEL);
        outline(graphics, windowX, windowY, windowW, windowH, 0x445A6A82);
        graphics.fill(windowX + 1, windowY + 1, windowX + windowW - 1, windowY + 3, 0xFF8B7BFF);
        drawHeader(graphics);
        drawQuickAccess(graphics);
        drawCategories(graphics);
        drawModuleGrid(graphics);
        drawInspector(graphics);
        drawFooter(graphics);
    }

    private void drawHeader(GuiGraphicsExtractor g) {
        g.text(font, "N", windowX + 20, windowY + 17, 0xFF8B7BFF);
        g.text(font, "NOVA", windowX + 39, windowY + 16, WHITE);
        g.text(font, "CLIENT", windowX + 40, windowY + 29, MUTED);
        int profileX = windowX + 114;
        int profileY = windowY + 13;
        for (String name : new String[]{"PvP", "Survival", "Builder"}) {
            int w = font.width(name) + 24;
            boolean active = profile.equals(name);
            pill(g, profileX, profileY, w, 26, active ? 0xFF252D42 : 0x33283143, active ? 0xFF444E6A : LINE);
            g.text(font, name, profileX + (w - font.width(name)) / 2, profileY + 8, active ? WHITE : MUTED);
            profileX += w + 4;
        }
        int searchW = 196;
        int searchX = windowX + windowW - searchW - 18;
        pill(g, searchX, profileY - 1, searchW, 28, 0x33212A3B, searchFocused ? 0xFF8B7BFF : LINE);
        String value = search.isEmpty() ? "Search modules..." : fit(search, searchW - 38);
        g.text(font, value, searchX + 11, profileY + 8, search.isEmpty() ? MUTED : WHITE);
        g.text(font, "⌕", searchX + searchW - 19, profileY + 7, MUTED);
        searchBounds = new TileBounds(searchX, profileY - 1, searchW, 28, null);
    }

    private void drawQuickAccess(GuiGraphicsExtractor g) {
        quickBounds.clear();
        int x = windowX + 18;
        int y = windowY + 54;
        int leftW = windowW - 320;
        g.text(font, "Quick access", x, y, MUTED);
        int active = (int) NovaModules.all().stream().filter(m -> m.implemented && NovaClient.isEnabled(m.id)).count();
        String activeText = active + " active";
        g.text(font, activeText, x + leftW - font.width(activeText), y, MUTED);
        List<NovaModule> quick = new ArrayList<>();
        for (String id : NovaClient.CONFIG.pinned) {
            NovaModule m = NovaModules.get(id);
            if (m != null && m.implemented && NovaClient.isEnabled(id) && !quick.contains(m)) quick.add(m);
        }
        for (NovaModule m : NovaModules.all()) {
            if (quick.size() >= 4) break;
            if (m.implemented && NovaClient.isEnabled(m.id) && !quick.contains(m)) quick.add(m);
        }
        int cardY = y + 17, gap = 8;
        int cardW = Math.max(96, (leftW - gap * 3) / 4);
        for (int i = 0; i < 4; i++) {
            int cardX = x + i * (cardW + gap);
            round(g, cardX, cardY, cardW, 54, 0x66212B3D);
            outline(g, cardX, cardY, cardW, 54, 0x303D4A61);
            if (i < quick.size()) {
                NovaModule m = quick.get(i);
                g.text(font, m.icon, cardX + 10, cardY + 9, categoryColor(m.category));
                g.text(font, fit(m.name, cardW - 34), cardX + 31, cardY + 10, WHITE);
                g.text(font, "Enabled", cardX + 10, cardY + 34, 0xFF71D8B0);
                quickBounds.add(new TileBounds(cardX, cardY, cardW, 54, m));
            } else {
                g.text(font, "Pin an active module", cardX + 8, cardY + 22, MUTED);
            }
        }
    }

    private void drawCategories(GuiGraphicsExtractor g) {
        categoryBounds.clear();
        int x = windowX + 18, y = windowY + 137;
        for (String name : CATEGORIES) {
            int count = countFor(name);
            String label = name + "  " + count;
            int w = font.width(label) + 22;
            boolean active = category.equals(name);
            pill(g, x, y, w, 27, active ? 0xFF232B3D : 0x221D2636, active ? 0xFF4C5872 : LINE);
            if (!name.equals("All") && !name.equals("Enabled")) g.fill(x + 8, y + 10, x + 13, y + 15, categoryColor(name));
            g.text(font, label, x + (name.equals("All") || name.equals("Enabled") ? 10 : 18), y + 8, active ? WHITE : MUTED);
            categoryBounds.add(new TileBounds(x, y, w, 27, null, name));
            x += w + 6;
        }
    }

    private int countFor(String filter) {
        if (filter.equals("All")) return NovaModules.all().size();
        if (filter.equals("Enabled")) return (int) NovaModules.all().stream().filter(m -> m.implemented && NovaClient.isEnabled(m.id)).count();
        return (int) NovaModules.all().stream().filter(m -> m.category.equals(filter)).count();
    }

    private void drawModuleGrid(GuiGraphicsExtractor g) {
        int rightW = 278;
        gridX = windowX + 18;
        gridY = windowY + 174;
        gridW = windowW - rightW - 48;
        gridH = windowH - 212;
        round(g, gridX - 4, gridY - 3, gridW + 8, gridH + 8, 0x25121A29);
        outline(g, gridX - 4, gridY - 3, gridW + 8, gridH + 8, 0x202A3448);
        columns = gridW >= 650 ? 4 : gridW >= 470 ? 3 : 2;
        int gap = 8;
        tileW = (gridW - gap * (columns - 1)) / columns;
        int tileH = 72;
        visibleRows = Math.max(1, (gridH - 12) / (tileH + gap));
        List<NovaModule> visible = visibleModules();
        int maxRows = (visible.size() + columns - 1) / columns;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, maxRows - visibleRows)));
        tileBounds.clear();
        enabledBounds = null;
        keybindBounds = null;
        resetBounds = null;
        int start = scrollRow * columns;
        int end = Math.min(visible.size(), (scrollRow + visibleRows) * columns);
        for (int i = start; i < end; i++) {
            NovaModule module = visible.get(i);
            int col = (i - start) % columns, row = (i - start) / columns;
            int tx = gridX + col * (tileW + gap), ty = gridY + 5 + row * (tileH + gap);
            boolean enabled = NovaClient.isEnabled(module.id);
            boolean selectedTile = selected != null && selected.id.equals(module.id);
            int color = categoryColor(module.category);
            round(g, tx, ty, tileW, tileH, enabled ? withAlpha(color, 0x25) : TILE);
            outline(g, tx, ty, tileW, tileH, selectedTile ? 0xFF8B7BFF : enabled ? withAlpha(color, 0x99) : LINE);
            round(g, tx + 9, ty + 9, 30, 30, enabled ? withAlpha(color, 0x35) : 0x223A465B);
            g.text(font, module.icon, tx + 18, ty + 19, enabled ? color : 0xFF7F899C);
            g.text(font, fit(module.name, tileW - 53), tx + 47, ty + 14, WHITE);
            g.text(font, fit(module.description, tileW - 18), tx + 10, ty + 47, MUTED);
            if (module.implemented) toggle(g, tx + tileW - 33, ty + 16, enabled);
            else g.text(font, "—", tx + tileW - 20, ty + 15, 0xFF687386);
            tileBounds.add(new TileBounds(tx, ty, tileW, tileH, module));
        }
        g.text(font, visible.size() + " modules", gridX, gridY + gridH - 8, MUTED);
        if (maxRows > visibleRows) {
            String scrollInfo = "Scroll to browse  •  " + (scrollRow + 1) + "/" + (maxRows - visibleRows + 1);
            g.text(font, scrollInfo, gridX + gridW - font.width(scrollInfo), gridY + gridH - 8, MUTED);
        }
    }

    private List<NovaModule> visibleModules() {
        List<NovaModule> visible = new ArrayList<>();
        for (NovaModule module : NovaModules.all()) {
            boolean categoryMatch = category.equals("All")
                    || (category.equals("Enabled") && module.implemented && NovaClient.isEnabled(module.id))
                    || module.category.equals(category);
            boolean searchMatch = search.isBlank()
                    || module.name.toLowerCase().contains(search.toLowerCase())
                    || module.description.toLowerCase().contains(search.toLowerCase())
                    || module.category.toLowerCase().contains(search.toLowerCase());
            if (categoryMatch && searchMatch) visible.add(module);
        }
        return visible;
    }

    private void drawInspector(GuiGraphicsExtractor g) {
        int rightW = 278;
        int x = windowX + windowW - rightW - 18, y = windowY + 174, h = windowH - 202;
        round(g, x, y - 3, rightW, h + 8, 0x55101520);
        outline(g, x, y - 3, rightW, h + 8, 0x26313E54);
        if (selected == null) { g.text(font, "Select a module", x + 18, y + 22, WHITE); return; }
        int color = categoryColor(selected.category);
        round(g, x + 16, y + 16, 44, 44, withAlpha(color, 0x35));
        g.text(font, selected.icon, x + 30, y + 31, color);
        g.text(font, fit(selected.name, rightW - 92), x + 72, y + 20, WHITE);
        g.text(font, selected.category, x + 72, y + 39, color);
        textWrap(g, selected.description, x + 16, y + 75, rightW - 32, MUTED, 12);
        int rowY = y + 132;
        g.fill(x + 14, rowY - 8, x + rightW - 14, rowY - 7, LINE);
        g.text(font, "Implementation", x + 16, rowY + 5, MUTED);
        String state = selected.implemented ? "READY" : "NOT WIRED";
        g.text(font, state, x + rightW - 16 - font.width(state), rowY + 5, selected.implemented ? 0xFF71D8B0 : 0xFFFFC36A);
        rowY += 36;
        if (selected.implemented) {
            g.fill(x + 14, rowY - 8, x + rightW - 14, rowY - 7, LINE);
            g.text(font, "Enabled", x + 16, rowY + 5, WHITE);
            toggle(g, x + rightW - 42, rowY + 1, NovaClient.isEnabled(selected.id));
            enabledBounds = new TileBounds(x + 14, rowY - 4, rightW - 28, 27, selected);
            rowY += 42;
            g.fill(x + 14, rowY - 8, x + rightW - 14, rowY - 7, LINE);
            g.text(font, "Keybind", x + 16, rowY + 5, WHITE);
            int key = NovaClient.CONFIG.getKeybind(selected.id);
            String label = capturingKey ? "Press a key" : NovaPlatform.isUnboundKey(key) ? "None" : keyLabel(key);
            int keyW = Math.max(76, font.width(label) + 20);
            pill(g, x + rightW - keyW - 16, rowY - 1, keyW, 26, capturingKey ? 0x553A315C : 0x44252F43, capturingKey ? 0xFF8B7BFF : LINE);
            g.text(font, label, x + rightW - keyW - 16 + (keyW - font.width(label)) / 2, rowY + 7, capturingKey ? 0xFFC4B8FF : WHITE);
            keybindBounds = new TileBounds(x + 14, rowY - 4, rightW - 28, 28, selected);
            rowY += 48;
        } else {
            g.text(font, "This catalogue entry is preserved", x + 16, rowY + 5, MUTED);
            g.text(font, "but has no Minecraft behavior yet.", x + 16, rowY + 20, MUTED);
            rowY += 56;
        }
        if ("fullbright".equals(selected.id)) g.text(font, "Gamma override: maximum brightness", x + 16, rowY, MUTED);
        else if ("crosshair".equals(selected.id)) g.text(font, "Classic compact crosshair", x + 16, rowY, MUTED);
        else if ("armor".equals(selected.id)) g.text(font, "Traditional armor durability row", x + 16, rowY, MUTED);
        else if ("keystrokes".equals(selected.id)) g.text(font, "W A S D + jump + mouse buttons", x + 16, rowY, MUTED);

        g.fill(x + 14, y + h - 48, x + rightW - 14, y + h - 47, LINE);
        pill(g, x + 16, y + h - 36, rightW - 32, 26, 0x33232D40, LINE);
        String reset = "Reset keybind";
        g.text(font, reset, x + (rightW - font.width(reset)) / 2, y + h - 28, MUTED);
        resetBounds = new TileBounds(x + 16, y + h - 36, rightW - 32, 26, selected);
    }

    private void drawFooter(GuiGraphicsExtractor g) {
        int y = windowY + windowH - 18;
        String left = NovaModules.implementedCount() + " working modules  •  " + NovaModules.all().size() + " catalogue entries";
        String right = "Right-click tile to pin  •  Right Shift to reopen";
        g.text(font, left, windowX + 18, y, MUTED);
        g.text(font, right, windowX + windowW - 18 - font.width(right), y, MUTED);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == NovaPlatform.inputCode("MOUSE_BUTTON_LEFT")) NovaAudioModules.playUiClick();
        double mx = click.x(), my = click.y();
        if (click.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            if (searchBounds != null && searchBounds.contains(mx, my)) { setSearchFocused(true); return true; }
            setSearchFocused(false);
            int px = windowX + 114;
            for (String name : new String[]{"PvP", "Survival", "Builder"}) {
                int w = font.width(name) + 24;
                if (inside(mx, my, px, windowY + 13, w, 26)) {
                    profile = name; NovaClient.CONFIG.applyProfile(name); scrollRow = 0; return true;
                }
                px += w + 4;
            }
            for (TileBounds b : categoryBounds) if (b.contains(mx, my)) { category = b.extra; scrollRow = 0; return true; }
            for (TileBounds b : quickBounds) if (b.contains(mx, my)) { selected = b.module; return true; }
            for (TileBounds b : tileBounds) {
                if (b.contains(mx, my)) {
                    selected = b.module;
                    if (b.module.implemented && mx >= b.x + b.w - 42) NovaClient.setEnabled(b.module.id, !NovaClient.isEnabled(b.module.id));
                    return true;
                }
            }
            if (enabledBounds != null && enabledBounds.contains(mx, my) && selected != null && selected.implemented) {
                NovaClient.setEnabled(selected.id, !NovaClient.isEnabled(selected.id)); return true;
            }
            if (keybindBounds != null && keybindBounds.contains(mx, my) && selected != null && selected.implemented) {
                capturingKey = true; return true;
            }
            if (resetBounds != null && resetBounds.contains(mx, my) && selected != null) {
                NovaClient.CONFIG.setKeybind(selected.id, -1); capturingKey = false; return true;
            }
        } else if (click.button() == NovaPlatform.inputCode("MOUSE_BUTTON_RIGHT")) {
            for (TileBounds b : tileBounds) {
                if (b.contains(mx, my)) {
                    if (NovaClient.CONFIG.pinned.contains(b.module.id)) NovaClient.CONFIG.pinned.remove(b.module.id);
                    else NovaClient.CONFIG.pinned.add(0, b.module.id);
                    NovaClient.CONFIG.save(); return true;
                }
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (inside(mouseX, mouseY, gridX, gridY, gridW, gridH)) {
            scrollRow = Math.max(0, scrollRow - (int) Math.signum(verticalAmount)); return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (searchFocused && NovaClient.isEnabled("key-repeat-delay") && key == NovaPlatform.inputCode("KEY_BACKSPACE")) {
            long now = System.nanoTime();
            if (now - lastSearchBackspaceNanos < 140_000_000L) return true;
            lastSearchBackspaceNanos = now;
        }
        if (capturingKey && selected != null && selected.implemented) {
            NovaClient.CONFIG.setKeybind(selected.id, key == NovaPlatform.inputCode("KEY_ESCAPE") ? NovaPlatform.unboundKeyCode() : key);
            capturingKey = false; return true;
        }
        if (searchFocused) {
            if (key == InputConstants.KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scrollRow = 0; return true; }
            if (key == NovaPlatform.inputCode("KEY_RETURN")) { setSearchFocused(false); return true; }
        }
        if (key == InputConstants.KEY_ESCAPE) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocused && !capturingKey) {
            int codepoint = event.codepoint();
            if (Character.isValidCodePoint(codepoint) && !Character.isISOControl(codepoint)) {
                if (NovaClient.isEnabled("key-repeat-delay")) {
                    long now = System.nanoTime();
                    if (codepoint == lastSearchCharacter
                            && now - lastSearchCharacterNanos < 85_000_000L) return true;
                    lastSearchCharacter = codepoint;
                    lastSearchCharacterNanos = now;
                }
                search += new String(Character.toChars(codepoint)); scrollRow = 0; return true;
            }
        }
        return super.charTyped(event);
    }

    @Override
    public void onClose() { setSearchFocused(false); NovaClient.CONFIG.save(); super.onClose(); }

    private void setSearchFocused(boolean focused) {
        if (searchFocused == focused) return;
        searchFocused = focused;
        NovaPlatform.updateTextInputFocus(focused);
    }
    private String keyLabel(int key) {
        if (key == NovaPlatform.inputCode("KEY_SPACE")) return "SPACE";
        if (key == NovaPlatform.inputCode("KEY_LSHIFT")) return "L-SHIFT";
        if (key == NovaPlatform.inputCode("KEY_RSHIFT")) return "R-SHIFT";
        if (key == NovaPlatform.inputCode("KEY_LCONTROL")) return "L-CTRL";
        if (key == NovaPlatform.inputCode("KEY_RCONTROL")) return "R-CTRL";
        if (key == NovaPlatform.inputCode("KEY_LALT")) return "L-ALT";
        if (key == NovaPlatform.inputCode("KEY_RALT")) return "R-ALT";
        return "KEY " + key;
    }
    private int categoryColor(String name) {
        return switch (name) {
            case "Visual" -> 0xFF9B7BFF;
            case "HUD" -> 0xFF38BDF8;
            case "Utility" -> 0xFF34D399;
            case "Performance" -> 0xFFFBBF24;
            case "World" -> 0xFFFB7185;
            case "Chat" -> 0xFFF472B6;
            case "Audio" -> 0xFFFB923C;
            case "Input" -> 0xFFA3E635;
            default -> 0xFF8B7BFF;
        };
    }

    private void textWrap(GuiGraphicsExtractor g, String value, int x, int y, int maxWidth, int color, int lineHeight) {
        StringBuilder line = new StringBuilder(); int cy = y;
        for (String word : value.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (font.width(candidate) > maxWidth && !line.isEmpty()) {
                g.text(font, line.toString(), x, cy, color); cy += lineHeight; line = new StringBuilder(word);
            } else line = new StringBuilder(candidate);
        }
        if (!line.isEmpty()) g.text(font, line.toString(), x, cy, color);
    }

    private String fit(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) return value;
        return font.plainSubstrByWidth(value, Math.max(8, maxWidth - font.width("…"))) + "…";
    }

    private static void toggle(GuiGraphicsExtractor g, int x, int y, boolean enabled) {
        round(g, x, y, 28, 15, enabled ? 0xFF38BDF8 : 0xFF30394B);
        round(g, enabled ? x + 14 : x + 2, y + 2, 11, 11, enabled ? 0xFFFFFFFF : 0xFF9AA5B8);
    }
    private static void pill(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg, int edge) { round(g, x, y, w, h, bg); outline(g, x, y, w, h, edge); }
    private static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }
    private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color); g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color); g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
    private static int withAlpha(int color, int alpha) { return alpha << 24 | color & 0xFFFFFF; }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private static final class TileBounds {
        final int x, y, w, h;
        final NovaModule module;
        final String extra;
        TileBounds(int x, int y, int w, int h, NovaModule module) { this(x, y, w, h, module, null); }
        TileBounds(int x, int y, int w, int h, NovaModule module, String extra) {
            this.x=x; this.y=y; this.w=w; this.h=h; this.module=module; this.extra=extra;
        }
        boolean contains(double mx, double my) { return inside(mx, my, x, y, w, h); }
    }
}
