package dev.nova;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Simple text-based preview of a held container item using vanilla-style HUD text. */
public final class NovaInventoryPreview {
    private NovaInventoryPreview() {}

    public static List<String> hudLines(Player player) {
        List<String> lines = new ArrayList<>();
        if (!NovaClient.isEnabled("shulker-preview")) return lines;

        ItemStack held = player.getMainHandItem();
        ItemContainerContents contents = held.get(DataComponents.CONTAINER);
        if (contents == null) {
            held = player.getOffhandItem();
            contents = held.get(DataComponents.CONTAINER);
        }
        if (contents == null) return lines;

        lines.add(held.getHoverName().getString() + " contents");
        NonNullList<ItemStack> copiedContents = NonNullList.withSize(27, ItemStack.EMPTY);
        contents.copyInto(copiedContents);
        int displayed = 0;
        for (ItemStack stack : copiedContents) {
            if (displayed >= 9) break;
            lines.add("  " + stack.getHoverName().getString() + " x" + stack.getCount());
            displayed++;
        }
        if (displayed == 0) lines.add("  Empty");
        return lines;
    }
}
