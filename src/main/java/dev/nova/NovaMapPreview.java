package dev.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.material.MapColor;

/** Draws a compact, pixel-accurate sample of the held filled map. */
public final class NovaMapPreview {
    private static final int PIXELS = 32;
    private static final int SAMPLE_STEP = 4;
    private static final int PIXEL_SIZE = 3;
    private NovaMapPreview() {}

    public static void render(GuiGraphicsExtractor graphics, Minecraft client, int screenWidth) {
        if (!NovaClient.isEnabled("map-preview") || client.player == null || client.level == null) return;

        Player player = client.player;
        ItemStack held = player.getMainHandItem();
        var mapId = held.get(DataComponents.MAP_ID);
        if (mapId == null) {
            held = player.getOffhandItem();
            mapId = held.get(DataComponents.MAP_ID);
        }
        if (mapId == null) return;

        MapItemSavedData map = client.level.getMapData(mapId);
        if (map == null || map.colors == null || map.colors.length < 128 * 128) return;

        int size = PIXELS * PIXEL_SIZE;
        int x = screenWidth - size - 12;
        int y = 18;
        graphics.fill(x - 4, y - 16, x + size + 4, y + size + 4, 0xCC101722);
        graphics.fill(x - 4, y - 16, x + size + 4, y - 15, 0xFF38BDF8);
        graphics.text(client.font, held.getHoverName(), x, y - 12, 0xFFF0F3FA);

        byte[] colors = map.colors;
        for (int py = 0; py < PIXELS; py++) {
            int sourceY = Math.min(127, py * SAMPLE_STEP + SAMPLE_STEP / 2);
            for (int px = 0; px < PIXELS; px++) {
                int sourceX = Math.min(127, px * SAMPLE_STEP + SAMPLE_STEP / 2);
                int packed = colors[sourceY * 128 + sourceX] & 0xFF;
                int color = packed == 0 ? 0xFF202832 : MapColor.getColorFromPackedId(packed);
                int drawX = x + px * PIXEL_SIZE;
                int drawY = y + py * PIXEL_SIZE;
                graphics.fill(drawX, drawY, drawX + PIXEL_SIZE, drawY + PIXEL_SIZE, color);
            }
        }
        graphics.fill(x - 1, y - 1, x + size + 1, y, 0xFF68778B);
        graphics.fill(x - 1, y + size, x + size + 1, y + size + 1, 0xFF68778B);
        graphics.fill(x - 1, y, x, y + size, 0xFF68778B);
        graphics.fill(x + size, y, x + size + 1, y + size, 0xFF68778B);
    }
}
