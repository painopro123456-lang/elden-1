package dev.nova;

import dev.nova.module.Module;
import dev.nova.module.TextModule;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Batch 2: information shown on the HUD. */
public final class HudModules {
    private static final long START = Util.getMillis();
    private static final List<Module> LIST = new ArrayList<>();

    static List<Module> all() {
        if (!LIST.isEmpty()) return LIST;

        add("Health", mc -> "Health %.1f / %.0f".formatted(mc.player.getHealth(), mc.player.getMaxHealth()));
        add("Hunger", mc -> "Hunger " + mc.player.getFoodData().getFoodLevel());
        add("Saturation", mc -> "Saturation %.1f".formatted(mc.player.getFoodData().getSaturationLevel()));
        add("Armor points", mc -> "Armor " + mc.player.getArmorValue());
        add("Air supply", mc -> mc.player.getAirSupply() >= mc.player.getMaxAirSupply() ? null
                : "Air " + Math.max(0, mc.player.getAirSupply() / 20) + "s");
        add("XP level", mc -> "Level " + mc.player.experienceLevel);
        add("XP progress", mc -> "XP %.0f%%".formatted(mc.player.experienceProgress * 100));

        durability("Helmet durability", EquipmentSlot.HEAD);
        durability("Chestplate durability", EquipmentSlot.CHEST);
        durability("Leggings durability", EquipmentSlot.LEGS);
        durability("Boots durability", EquipmentSlot.FEET);
        durability("Main hand durability", EquipmentSlot.MAINHAND);
        durability("Offhand durability", EquipmentSlot.OFFHAND);

        counter("Totem counter", "Totems", Items.TOTEM_OF_UNDYING);
        counter("Arrow counter", "Arrows", Items.ARROW);
        counter("Golden apple counter", "Gapples", Items.GOLDEN_APPLE);
        counter("Ender pearl counter", "Pearls", Items.ENDER_PEARL);
        counter("XP bottle counter", "XP bottles", Items.EXPERIENCE_BOTTLE);
        counter("Rocket counter", "Rockets", Items.FIREWORK_ROCKET);
        counter("Obsidian counter", "Obsidian", Items.OBSIDIAN);
        counter("Torch counter", "Torches", Items.TORCH);

        add("Held item", mc -> {
            ItemStack s = mc.player.getMainHandItem();
            return s.isEmpty() ? null : s.getHoverName().getString() + " x" + s.getCount();
        });
        add("Speed meter", mc -> "%.1f blocks/s".formatted(
                Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20));
        add("Vertical speed", mc -> "Vertical %.1f".formatted((mc.player.getY() - mc.player.yo) * 20));
        add("Fall distance", mc -> mc.player.fallDistance < 1 ? null
                : "Falling %.1f".formatted((double) mc.player.fallDistance));
        add("Yaw", mc -> "Yaw %.1f".formatted(Mth.wrapDegrees(mc.player.getYRot())));
        add("Pitch", mc -> "Pitch %.1f".formatted(mc.player.getXRot()));
        add("Elytra info", mc -> mc.player.isFallFlying() ? "Gliding, pitch %.0f".formatted(mc.player.getXRot()) : null);

        add("Nether coords", mc -> {
            String dimension = mc.level.dimension().identifier().getPath();
            if (!dimension.equals("overworld") && !dimension.equals("the_nether")) return null;
            boolean nether = dimension.equals("the_nether");
            double scale = nether ? 8.0 : 0.125;
            return (nether ? "Overworld " : "Nether ") + "X %.0f Z %.0f".formatted(
                    mc.player.getX() * scale, mc.player.getZ() * scale);
        });
        add("Chunk position", mc -> "Chunk " + (mc.player.getBlockX() >> 4) + ", " + (mc.player.getBlockZ() >> 4));
        add("Dimension", mc -> mc.level.dimension().identifier().getPath().replace('_', ' '));
        add("Block light", mc -> "Block light " + mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition()));
        add("Sky light", mc -> "Sky light " + mc.level.getBrightness(LightLayer.SKY, mc.player.blockPosition()));
        add("Looking at block", mc -> mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString() : null);
        add("Looking at entity", mc -> mc.hitResult instanceof EntityHitResult hit
                ? hit.getEntity().getName().getString() : null);

        add("Memory usage", mc -> {
            Runtime r = Runtime.getRuntime();
            return "Memory " + ((r.totalMemory() - r.freeMemory()) >> 20) + " / " + (r.maxMemory() >> 20) + " MB";
        });
        add("Session time", mc -> {
            long s = (Util.getMillis() - START) / 1000;
            return "Session %d:%02d:%02d".formatted(s / 3600, s / 60 % 60, s % 60);
        });
        add("Date", mc -> LocalDate.now().toString());
        add("Server address", mc -> mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip);
        add("Players online", mc -> mc.getConnection() == null ? null
                : mc.getConnection().getOnlinePlayers().size() + " online");

        add("Low health alert", mc -> mc.player.getHealth() <= 6 ? "LOW HEALTH" : null);
        add("Hunger alert", mc -> mc.player.getFoodData().getFoodLevel() <= 6 ? "EAT SOMETHING" : null);
        add("Durability alert", mc -> {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack s = mc.player.getItemBySlot(slot);
                if (s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= Math.max(1, s.getMaxDamage() / 10)) {
                    return s.getHoverName().getString() + " is nearly broken";
                }
            }
            return null;
        });
        return LIST;
    }

    private static void add(String name, Function<Minecraft, String> text) {
        LIST.add(new TextModule(name, text));
    }
    private static void durability(String name, EquipmentSlot slot) {
        add(name, mc -> {
            ItemStack s = mc.player.getItemBySlot(slot);
            return s.isDamageableItem()
                    ? s.getHoverName().getString() + " " + (s.getMaxDamage() - s.getDamageValue()) : null;
        });
    }
    private static void counter(String name, String label, Item item) {
        add(name, mc -> {
            var inv = mc.player.getInventory();
            int n = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(item)) n += inv.getItem(i).getCount();
            }
            return label + " " + n;
        });
    }
}
