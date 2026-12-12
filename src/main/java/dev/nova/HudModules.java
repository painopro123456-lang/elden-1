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
import net.minecraft.world.level.block.Blocks;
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

        // Inventory counters: compact PvP and survival readouts.
        counter("Diamond counter", "Diamonds", Items.DIAMOND);
        counter("Emerald counter", "Emeralds", Items.EMERALD);
        counter("Gold ingot counter", "Gold", Items.GOLD_INGOT);
        counter("Iron ingot counter", "Iron", Items.IRON_INGOT);
        counter("Netherite ingot counter", "Netherite", Items.NETHERITE_INGOT);
        counter("Netherite scrap counter", "Scrap", Items.NETHERITE_SCRAP);
        counter("Lapis counter", "Lapis", Items.LAPIS_LAZULI);
        counter("Redstone counter", "Redstone", Items.REDSTONE);
        counter("Coal counter", "Coal", Items.COAL);
        counter("Copper counter", "Copper", Items.COPPER_INGOT);
        counter("Quartz counter", "Quartz", Items.QUARTZ);
        counter("Ancient debris counter", "Debris", Items.ANCIENT_DEBRIS);
        counter("Diamond block counter", "Diamond blocks", Items.DIAMOND_BLOCK);
        counter("Gold block counter", "Gold blocks", Items.GOLD_BLOCK);
        counter("Iron block counter", "Iron blocks", Items.IRON_BLOCK);
        counter("Ender chest counter", "Ender chests", Items.ENDER_CHEST);
        counter("Crafting table counter", "Crafting tables", Items.CRAFTING_TABLE);
        counter("Anvil counter", "Anvils", Items.ANVIL);
        counter("Shield counter", "Shields", Items.SHIELD);
        counter("Water bucket counter", "Water buckets", Items.WATER_BUCKET);
        counter("Lava bucket counter", "Lava buckets", Items.LAVA_BUCKET);
        counter("Bucket counter", "Buckets", Items.BUCKET);
        counter("Trident counter", "Tridents", Items.TRIDENT);
        counter("Bow counter", "Bows", Items.BOW);
        counter("Crossbow counter", "Crossbows", Items.CROSSBOW);

        // Player state readouts.
        add("Absorption", mc -> "Absorption %.1f".formatted(mc.player.getAbsorptionAmount()));
        add("World time", mc -> { long t = mc.level.getDayTime() % 24000; return "World time %02d:%02d".formatted((t / 1000 + 6) % 24, (t % 1000) * 60 / 1000); });
        add("On ground", mc -> mc.player.onGround() ? "On ground" : "Airborne");
        add("Sprinting", mc -> mc.player.isSprinting() ? "Sprinting" : "Not sprinting");
        add("Sneaking", mc -> mc.player.isCrouching() ? "Sneaking" : "Not sneaking");
        add("Swimming", mc -> mc.player.isSwimming() ? "Swimming" : null);
        add("In water", mc -> mc.player.isInWater() ? "In water" : null);
        add("In lava", mc -> mc.player.isInLava() ? "In lava" : null);
        add("On fire", mc -> mc.player.isOnFire() ? "On fire" : null);
        add("Riding", mc -> mc.player.isPassenger() ? "Riding" : null);
        add("Using item", mc -> mc.player.isUsingItem()
                ? "Using " + mc.player.getUseItem().getHoverName().getString() : null);
        add("Blocking", mc -> mc.player.isBlocking() ? "Blocking" : null);
        add("Alive", mc -> mc.player.isAlive() ? "Alive" : "Not alive");
        add("Creative mode", mc -> mc.player.isCreative() ? "Creative" : null);
        add("Spectator mode", mc -> mc.player.isSpectator() ? "Spectator" : null);
        add("Underwater", mc -> mc.player.isUnderWater() ? "Underwater" : null);
        add("Powder snow", mc -> mc.level.getBlockState(mc.player.blockPosition()).is(Blocks.POWDER_SNOW) ? "In powder snow" : null);
        add("Inside block", mc -> mc.player.isInWall() ? "Inside block" : null);
        add("Main hand item", mc -> mc.player.getMainHandItem().isEmpty() ? "Main hand empty"
                : "Main hand: " + mc.player.getMainHandItem().getHoverName().getString());
        add("Offhand item", mc -> mc.player.getOffhandItem().isEmpty() ? "Offhand empty"
                : "Offhand: " + mc.player.getOffhandItem().getHoverName().getString());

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
