package dev.nova.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class NovaHud {
    private NovaHud() {}

    public static void register() {
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("nova_menu", "nova_hud"), NovaHud::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int x = HudLayout.x("INFO", 6);
        int y = HudLayout.y("INFO", 6);
        int white = 0xFFFFFFFF;
        int row = 0;

        if (HudLayout.visible("INFO")) {
            if (NovaMenu.MODULES.enabled("Coordinates") || NovaMenu.MODULES.enabled("Block Coordinates")) {
                var pos = mc.player.blockPosition();
                graphics.text(mc.font, Component.literal("XYZ: " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ()), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Health") || NovaMenu.MODULES.enabled("Current Health")) {
                graphics.text(mc.font, Component.literal("Health: " + Math.round(mc.player.getHealth()) + " / " + Math.round(mc.player.getMaxHealth())), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Hunger") || NovaMenu.MODULES.enabled("Food Level")) {
                graphics.text(mc.font, Component.literal("Hunger: " + mc.player.getFoodData().getFoodLevel() + " / 20"), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Direction")) {
                graphics.text(mc.font, Component.literal("Yaw: " + Math.round(mc.player.getYRot())), x, y + row * 11, white);
            }
        }

        if (HudLayout.visible("ARMOR") && (NovaMenu.MODULES.enabled("Armor Status") || NovaMenu.MODULES.enabled("Armor Helmet") || NovaMenu.MODULES.enabled("Armor Chestplate") || NovaMenu.MODULES.enabled("Armor Leggings") || NovaMenu.MODULES.enabled("Armor Boots"))) {\n            renderArmor(graphics, mc);\n        }\n\n        if (HudLayout.visible("KEYS") && NovaMenu.MODULES.enabled("Keystrokes")) {
            int kx = HudLayout.x("KEYS", graphics.guiWidth() - 82);
            int ky = HudLayout.y("KEYS", graphics.guiHeight() - 62);
            drawKey(graphics, mc, "W", mc.options.keyUp.isDown(), kx + 22, ky);
            drawKey(graphics, mc, "A", mc.options.keyLeft.isDown(), kx, ky + 20);
            drawKey(graphics, mc, "S", mc.options.keyDown.isDown(), kx + 22, ky + 20);
            drawKey(graphics, mc, "D", mc.options.keyRight.isDown(), kx + 44, ky + 20);
        }
    }

    private static void renderArmor(GuiGraphicsExtractor g, Minecraft mc) {\n        int x=HudLayout.x("ARMOR", 6), y=HudLayout.y("ARMOR", 76);\n        EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};\n        String[] names={"Helmet","Chest","Legs","Boots"};\n        String[] modules={"Armor Helmet","Armor Chestplate","Armor Leggings","Armor Boots"};\n        int row=0;\n        for(int i=0;i<slots.length;i++){\n            if(!NovaMenu.MODULES.enabled("Armor Status")&&!NovaMenu.MODULES.enabled(modules[i]))continue;\n            ItemStack stack=mc.player.getItemBySlot(slots[i]);\n            String value=stack.isEmpty()?names[i]+": --":names[i]+": "+Math.max(0,stack.getMaxDamage()-stack.getDamageValue())+"/"+stack.getMaxDamage();\n            g.text(mc.font,Component.literal(value),x,y+row++*11,0xFFFFFFFF);\n        }\n    }\n\n    private static void drawKey(GuiGraphicsExtractor g, Minecraft mc, String label, boolean down, int x, int y) {
        g.fill(x, y, x + 20, y + 18, down ? 0xFF347C9B : 0xC91B2733);
        g.centeredText(mc.font, Component.literal(label), x + 10, y + 5, 0xFFF4F8FC);
    }
}
