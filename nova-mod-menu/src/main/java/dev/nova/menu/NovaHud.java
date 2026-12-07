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
            if (NovaMenu.MODULES.enabled("FPS") || NovaMenu.MODULES.enabled("Current FPS")) {
                graphics.text(mc.font, Component.literal("FPS: " + mc.getFps()), x, y + row++ * 11, white);
            }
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
            if (NovaMenu.MODULES.enabled("Absorption")) {
                graphics.text(mc.font, Component.literal("Absorption: " + Math.round(mc.player.getAbsorptionAmount())), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Air") || NovaMenu.MODULES.enabled("Air Supply")) {
                graphics.text(mc.font, Component.literal("Air: " + mc.player.getAirSupply()), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Direction")) {
                String[] compass = {"S","SW","W","NW","N","NE","E","SE"};
                int index = Math.floorMod((int)Math.floor(mc.player.getYRot() / 45.0f + 0.5f), 8);
                graphics.text(mc.font, Component.literal("Direction: " + compass[index]), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Saturation")) {
                graphics.text(mc.font, Component.literal("Saturation: " + String.format(java.util.Locale.ROOT, "%.1f", mc.player.getFoodData().getSaturationLevel())), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Experience")) {
                graphics.text(mc.font, Component.literal("XP Level: " + mc.player.experienceLevel + " (" + Math.round(mc.player.experienceProgress * 100) + "%)"), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Sprinting")) {
                graphics.text(mc.font, Component.literal("Sprinting: " + (mc.player.isSprinting() ? "YES" : "NO")), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Horizontal Speed")) {
                double speed = mc.player.getDeltaMovement().horizontalDistance() * 20.0;
                graphics.text(mc.font, Component.literal("Speed: " + String.format(java.util.Locale.ROOT, "%.2f", speed) + " m/s"), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Yaw")) {
                graphics.text(mc.font, Component.literal("Yaw: " + String.format(java.util.Locale.ROOT, "%.1f", mc.player.getYRot())), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Pitch")) {
                graphics.text(mc.font, Component.literal("Pitch: " + String.format(java.util.Locale.ROOT, "%.1f", mc.player.getXRot())), x, y + row++ * 11, white);
            }
            var velocity = mc.player.getDeltaMovement();
            if (NovaMenu.MODULES.enabled("Velocity X")) graphics.text(mc.font, Component.literal("Velocity X: " + String.format(java.util.Locale.ROOT, "%.2f", velocity.x)), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Velocity Y")) graphics.text(mc.font, Component.literal("Velocity Y: " + String.format(java.util.Locale.ROOT, "%.2f", velocity.y)), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Velocity Z")) graphics.text(mc.font, Component.literal("Velocity Z: " + String.format(java.util.Locale.ROOT, "%.2f", velocity.z)), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("On Ground")) graphics.text(mc.font, Component.literal("On Ground: " + (mc.player.onGround() ? "YES" : "NO")), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Sneaking")) graphics.text(mc.font, Component.literal("Sneaking: " + (mc.player.isCrouching() ? "YES" : "NO")), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Swimming")) graphics.text(mc.font, Component.literal("Swimming: " + (mc.player.isSwimming() ? "YES" : "NO")), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Fall Distance")) graphics.text(mc.font, Component.literal("Fall: " + String.format(java.util.Locale.ROOT, "%.1f", mc.player.fallDistance) + " blocks"), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Health Percentage")) {
                int percent = Math.round(mc.player.getHealth() / mc.player.getMaxHealth() * 100.0f);
                graphics.text(mc.font, Component.literal("Health: " + percent + "%"), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Hunger Percentage")) {
                int percent = mc.player.getFoodData().getFoodLevel() * 5;
                graphics.text(mc.font, Component.literal("Hunger: " + percent + "%"), x, y + row++ * 11, white);
            }
            if (NovaMenu.MODULES.enabled("Max Health")) graphics.text(mc.font, Component.literal("Max Health: " + Math.round(mc.player.getMaxHealth())), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Health Missing")) graphics.text(mc.font, Component.literal("Missing Health: " + Math.round(mc.player.getMaxHealth()-mc.player.getHealth())), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Position X")) graphics.text(mc.font, Component.literal("X: " + String.format(java.util.Locale.ROOT, "%.2f", mc.player.getX())), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Position Y")) graphics.text(mc.font, Component.literal("Y: " + String.format(java.util.Locale.ROOT, "%.2f", mc.player.getY())), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Position Z")) graphics.text(mc.font, Component.literal("Z: " + String.format(java.util.Locale.ROOT, "%.2f", mc.player.getZ())), x, y + row++ * 11, white);
            var blockPos = mc.player.blockPosition();
            if (NovaMenu.MODULES.enabled("Block X")) graphics.text(mc.font, Component.literal("Block X: " + blockPos.getX()), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Block Y")) graphics.text(mc.font, Component.literal("Block Y: " + blockPos.getY()), x, y + row++ * 11, white);
            if (NovaMenu.MODULES.enabled("Block Z")) graphics.text(mc.font, Component.literal("Block Z: " + blockPos.getZ()), x, y + row++ * 11, white);
        }

        if (HudLayout.visible("ARMOR") && (NovaMenu.MODULES.enabled("Armor Status") || NovaMenu.MODULES.enabled("Armor Helmet") || NovaMenu.MODULES.enabled("Armor Chestplate") || NovaMenu.MODULES.enabled("Armor Leggings") || NovaMenu.MODULES.enabled("Armor Boots"))) {
            renderArmor(graphics, mc);
        }

        if (HudLayout.visible("KEYS") && NovaMenu.MODULES.enabled("Keystrokes")) {
            int kx = HudLayout.x("KEYS", graphics.guiWidth() - 82);
            int ky = HudLayout.y("KEYS", graphics.guiHeight() - 62);
            drawKey(graphics, mc, "W", mc.options.keyUp.isDown(), kx + 22, ky);
            drawKey(graphics, mc, "A", mc.options.keyLeft.isDown(), kx, ky + 20);
            drawKey(graphics, mc, "S", mc.options.keyDown.isDown(), kx + 22, ky + 20);
            drawKey(graphics, mc, "D", mc.options.keyRight.isDown(), kx + 44, ky + 20);
        }
    }

    private static void renderArmor(GuiGraphicsExtractor g, Minecraft mc) {
        int x=HudLayout.x("ARMOR", 6), y=HudLayout.y("ARMOR", 76);
        EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
        String[] names={"Helmet","Chest","Legs","Boots"};
        String[] modules={"Armor Helmet","Armor Chestplate","Armor Leggings","Armor Boots"};
        int row=0;
        for(int i=0;i<slots.length;i++){
            if(!NovaMenu.MODULES.enabled("Armor Status")&&!NovaMenu.MODULES.enabled(modules[i]))continue;
            ItemStack stack=mc.player.getItemBySlot(slots[i]);
            String value=stack.isEmpty()?names[i]+": --":names[i]+": "+Math.max(0,stack.getMaxDamage()-stack.getDamageValue())+"/"+stack.getMaxDamage();
            g.text(mc.font,Component.literal(value),x,y+row++*11,0xFFFFFFFF);
        }
    }

    private static void drawKey(GuiGraphicsExtractor g, Minecraft mc, String label, boolean down, int x, int y) {
        g.fill(x, y, x + 20, y + 18, down ? 0xFF347C9B : 0xC91B2733);
        g.centeredText(mc.font, Component.literal(label), x + 10, y + 5, 0xFFF4F8FC);
    }
}
