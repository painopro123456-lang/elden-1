package dev.nova.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import java.util.*;

/** Lightweight, live client overlays. Each HUD/info module reads actual local game state. */
public final class NovaHud {
    private static final long SESSION_STARTED_AT = System.currentTimeMillis();
    private static int warningRow;
    private NovaHud(){}
    public static void render(DrawContext ctx){
        MinecraftClient mc=MinecraftClient.getInstance();
        warningRow=0;
        if(mc.player==null||mc.world==null||mc.options.hudHidden)return;
        int screenW=mc.getWindow().getScaledWidth();
        int screenH=mc.getWindow().getScaledHeight();
        int left=HudLayout.x("INFO",6), top=HudLayout.y("INFO",6);

        // Traditional client HUDs: small, independent overlays with no dashboard cards.
        if (HudLayout.visible("INFO") && NovaMenu.MODULES.enabled("FPS")) plain(ctx,mc,"FPS: "+mc.getCurrentFps(),left,top,0xFFFFFFFF);
        if (HudLayout.visible("INFO") && (NovaMenu.MODULES.enabled("Coordinates")||NovaMenu.MODULES.enabled("Block Coordinates")||NovaMenu.MODULES.enabled("Current Coordinates"))) {
            var p=mc.player.getBlockPos(); plain(ctx,mc,"XYZ: "+p.getX()+" / "+p.getY()+" / "+p.getZ(),left,top+11,0xFFFFFFFF);
        }
        if (HudLayout.visible("INFO") && (NovaMenu.MODULES.enabled("Direction")||NovaMenu.MODULES.enabled("Current Direction")))
            plain(ctx,mc,"Facing: "+direction(mc.player.getYaw()),left,top+22,0xFFFFFFFF);

        if(HudLayout.visible("ARMOR")&&(NovaMenu.MODULES.enabled("Armor Status")||NovaMenu.MODULES.enabled("Armor Total"))) drawArmor(ctx,mc,HudLayout.x("ARMOR",8),HudLayout.y("ARMOR",screenH-76));
        if(HudLayout.visible("KEYS")&&NovaMenu.MODULES.enabled("Keystrokes")) drawKeys(ctx,mc,HudLayout.x("KEYS",screenW-82),HudLayout.y("KEYS",screenH-78));
        if(HudLayout.visible("EFFECTS")&&NovaMenu.MODULES.enabled("Potion Effects")) drawEffects(ctx,mc,HudLayout.x("EFFECTS",screenW-6),HudLayout.y("EFFECTS",8));
        if(HudLayout.visible("TARGET")&&(NovaMenu.MODULES.enabled("Target Information")||NovaMenu.MODULES.enabled("Current Target"))) drawTarget(ctx,mc,HudLayout.x("TARGET",screenW/2),HudLayout.y("TARGET",screenH-54));

        int row=3;
        for(ModuleRegistry.Module module:NovaMenu.MODULES.all()){
            if(!HudLayout.visible("INFO")||!module.enabled()||module.category()!=ModuleRegistry.Category.HUD&&module.category()!=ModuleRegistry.Category.INFO)continue;
            String n=module.name();
            if(isDedicated(n))continue;
            String value=valueFor(n,mc); if(value==null)continue;
            // Small vanilla-style text readouts; avoid repeating identical values in a pile.
            String line=n+": "+value;
            plain(ctx,mc,line,left,top+row*11,0xFFFFFFFF); row++;
        }
        if(warning("Low Health Warning",mc.player.getHealth()<=6))warningText(ctx,mc,"LOW HEALTH",0xFFFF6565);
        if(warning("Low Hunger Warning",mc.player.getHungerManager().getFoodLevel()<=6))warningText(ctx,mc,"LOW HUNGER",0xFFFFC46B);
        if(warning("Low Air Warning",mc.player.getAir()<60))warningText(ctx,mc,"LOW AIR",0xFF73DFFF);
        if(warning("Fall Warning",mc.player.fallDistance>5))warningText(ctx,mc,"FALL WARNING",0xFFFFA45D);
        if(warning("Void Warning",mc.player.getY()<5))warningText(ctx,mc,"VOID WARNING",0xFFFF6969);
        if(warning("Durability Warning",lowDurability(mc.player.getEquippedStack(EquipmentSlot.HEAD),mc.player.getEquippedStack(EquipmentSlot.CHEST),mc.player.getEquippedStack(EquipmentSlot.LEGS),mc.player.getEquippedStack(EquipmentSlot.FEET))))warningText(ctx,mc,"LOW ARMOR DURABILITY",0xFFFFB86B);
        if(warning("Totem Warning",!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)))warningText(ctx,mc,"NO TOTEM IN OFFHAND",0xFFFFB86B);
        if(warning("Empty Offhand Warning",mc.player.getOffHandStack().isEmpty()))warningText(ctx,mc,"OFFHAND EMPTY",0xFFFFB86B);
    }
    private static boolean isDedicated(String n){return n.equals("FPS")||n.equals("Current FPS")||n.equals("Coordinates")||n.equals("Block Coordinates")||n.equals("Current Coordinates")||n.equals("Direction")||n.equals("Current Direction")||n.equals("Armor Status")||n.equals("Armor Total")||n.equals("Keystrokes")||n.equals("Potion Effects")||n.equals("Target Information")||n.equals("Current Target");}
    private static void plain(DrawContext c,MinecraftClient mc,String text,int x,int y,int color){c.drawTextWithShadow(mc.textRenderer,text,x,y,color);}
    private static void drawArmor(DrawContext c,MinecraftClient mc,int x,int y){
        EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
        for(int i=0;i<slots.length;i++){
            ItemStack stack=mc.player.getEquippedStack(slots[i]); int px=x+i*22;
            if(!stack.isEmpty()){c.drawItem(stack,px,y); if(stack.isDamageable()){
                int remaining=stack.getMaxDamage()-stack.getDamage(); int bar=Math.max(0,Math.min(13,(int)(13f*remaining/stack.getMaxDamage())));
                int color=remaining<stack.getMaxDamage()*.15?0xFFFF5555:0xFF55DD66;
                c.fill(px+2,y+17,px+15,y+19,0xFF333333); c.fill(px+2,y+17,px+2+bar,y+19,color);
                String pct=stack.getMaxDamage()>0?Integer.toString(Math.round(100f*remaining/stack.getMaxDamage()))+"%":"∞"; c.drawTextWithShadow(mc.textRenderer,pct,px+1,y+20,color);
            }} else {c.fill(px+3,y+4,px+15,y+16,0x66555555);}
        }
    }
    private static void drawEffects(DrawContext c,MinecraftClient mc,int right,int y){
        int row=0; for(var effect:mc.player.getStatusEffects()){
            String name=effect.getEffectType().value().getName().getString();
            String duration=net.minecraft.entity.effect.StatusEffectUtil.getDurationText(effect,1,mc.world.getTickManager().getTickRate()).getString();
            String line=name+" "+duration; plain(c,mc,line,right-mc.textRenderer.getWidth(line),y+row*11,0xFFFFFFFF); row++;
        }
    }
    private static void drawTarget(DrawContext c,MinecraftClient mc,int center,int y){
        String target="";
        if(mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit)target=hit.getEntity().getName().getString();
        else if(mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit)target=mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
        if(!target.isEmpty())c.drawCenteredTextWithShadow(mc.textRenderer,target,center,y,0xFFFFFFFF);
    }
    private static boolean warning(String n,boolean condition){return NovaMenu.MODULES.enabled(n)&&condition;}
    private static void warningText(DrawContext c,MinecraftClient mc,String s,int color){int w=mc.getWindow().getScaledWidth();c.drawCenteredTextWithShadow(mc.textRenderer,s,w/2,18+warningRow++*12,color);}
    private static boolean lowDurability(ItemStack... stacks){for(ItemStack s:stacks)if(!s.isEmpty()&&s.isDamageable()&&s.getMaxDamage()-s.getDamage()<=s.getMaxDamage()*0.15)return true;return false;}
    private static void drawKeys(DrawContext c,MinecraftClient mc,int x,int y){key(c,mc,"W",mc.options.forwardKey.isPressed(),x+24,y);key(c,mc,"A",mc.options.leftKey.isPressed(),x,y+20);key(c,mc,"S",mc.options.backKey.isPressed(),x+24,y+20);key(c,mc,"D",mc.options.rightKey.isPressed(),x+48,y+20);key(c,mc,"JUMP",mc.options.jumpKey.isPressed(),x,y+40);}
    private static void key(DrawContext c,MinecraftClient mc,String s,boolean down,int x,int y){int w=s.length()>1?48:22;c.fill(x,y,x+w,y+18,down?0xFF347C9B:0xC91B2733);c.drawCenteredTextWithShadow(mc.textRenderer,s,x+w/2,y+5,0xFFF4F8FC);}

    private static String valueFor(String n,MinecraftClient mc){
        var p=mc.player;var pos=p.getBlockPos();var v=p.getVelocity();var hunger=p.getHungerManager();
        int armor=0;for(ItemStack s:p.getArmorItems())if(!s.isEmpty())armor++;
        int damageable=0;for(ItemStack s:p.getArmorItems())if(!s.isEmpty()&&s.isDamageable())damageable++;
        switch(n){
            case "FPS":case "Current FPS":return Integer.toString(mc.getCurrentFps());
            case "Keystrokes":return "WASD + JUMP";
            case "Armor Status":case "Armor Total":return armor+" PIECES";
            case "Armor Helmet":return durability(p.getEquippedStack(EquipmentSlot.HEAD));
            case "Armor Chestplate":return durability(p.getEquippedStack(EquipmentSlot.CHEST));
            case "Armor Leggings":return durability(p.getEquippedStack(EquipmentSlot.LEGS));
            case "Armor Boots":return durability(p.getEquippedStack(EquipmentSlot.FEET));
            case "Offhand Item":return item(p.getOffHandStack());
            case "Held Item":case "Current Held Item":return item(p.getMainHandStack());
            case "Held Item Count":return Integer.toString(p.getMainHandStack().getCount());
            case "Health":case "Current Health":return fmt(p.getHealth())+" / "+fmt(p.getMaxHealth());
            case "Health Percentage":return Math.round(p.getHealth()/Math.max(1,p.getMaxHealth())*100)+"%";
            case "Max Health":return fmt(p.getMaxHealth());case "Health Missing":return fmt(p.getMaxHealth()-p.getHealth());
            case "Absorption":return fmt(p.getAbsorptionAmount());
            case "Hunger":case "Food Level":case "Current Hunger":return hunger.getFoodLevel()+" / 20";
            case "Saturation":case "Food Saturation":return fmt(hunger.getSaturationLevel());
            case "Experience":case "Current Experience":return Math.round(p.experienceProgress*100)+"%";
            case "Experience Level":return Integer.toString(p.experienceLevel);
            case "Air":case "Air Supply":return p.getAir()+" / "+p.getMaxAir();case "Air Percentage":return Math.round(p.getAir()*100f/p.getMaxAir())+"%";case "Air Missing":return Integer.toString(p.getMaxAir()-p.getAir());
            case "Fire Status":return p.isOnFire()?"BURNING":"SAFE";case "Fire Ticks":return Integer.toString(p.getFireTicks());
            case "Coordinates":case "Block Coordinates":case "Current Coordinates":return pos.getX()+", "+pos.getY()+", "+pos.getZ();
            case "Position X":return Integer.toString(pos.getX());case "Position Y":return Integer.toString(pos.getY());case "Position Z":return Integer.toString(pos.getZ());
            case "Block X":return Integer.toString(pos.getX());case "Block Y":return Integer.toString(pos.getY());case "Block Z":return Integer.toString(pos.getZ());
            case "Chunk Coordinates":case "Current Chunk":return (pos.getX()>>4)+", "+(pos.getZ()>>4);case "Chunk X":return Integer.toString(pos.getX()>>4);case "Chunk Z":return Integer.toString(pos.getZ()>>4);
            case "Region Coordinates":case "Current Region":return (pos.getX()>>9)+", "+(pos.getZ()>>9);
            case "Direction":case "Current Direction":return direction(p.getYaw());case "Yaw":return fmt(p.getYaw());case "Pitch":return fmt(p.getPitch());
            case "Horizontal Speed":case "Speed":case "Current Speed":return fmt(Math.sqrt(v.x*v.x+v.z*v.z)*20)+" m/s";
            case "Vertical Speed":return fmt(v.y*20)+" m/s";case "Total Speed":case "Velocity Magnitude":case "Current Velocity":return fmt(v.length()*20)+" m/s";
            case "Velocity X":return fmt(v.x*20);case "Velocity Y":return fmt(v.y*20);case "Velocity Z":return fmt(v.z*20);case "Horizontal Velocity":return fmt(Math.sqrt(v.x*v.x+v.z*v.z)*20)+" m/s";
            case "Vertical Velocity":return fmt(v.y*20)+" m/s";case "On Ground":return yes(p.isOnGround());case "Sprinting":case "Sprint State":return yes(p.isSprinting());case "Sneaking":case "Sneak State":return yes(p.isSneaking());
            case "Swimming":case "Water State":return yes(p.isTouchingWater());case "Lava State":return yes(p.isInLava());case "Flying Status":case "Fall Flying":return yes(p.isGliding());
            case "Fall Distance":return fmt(p.fallDistance)+" blocks";case "Movement State":case "Walk State":return p.isSprinting()?"SPRINT":p.isSneaking()?"SNEAK":p.isSwimming()?"SWIM":p.isOnGround()?"WALK":"AIRBORNE";
            case "Jump Key":case "Jump Status":return yes(mc.options.jumpKey.isPressed());case "Forward Key":return yes(mc.options.forwardKey.isPressed());case "Back Key":return yes(mc.options.backKey.isPressed());case "Left Key":return yes(mc.options.leftKey.isPressed());case "Right Key":return yes(mc.options.rightKey.isPressed());case "Sneak Key":return yes(mc.options.sneakKey.isPressed());case "Sprint Key":return yes(mc.options.sprintKey.isPressed());case "Use Key":return yes(mc.options.useKey.isPressed());case "Attack Key":return yes(mc.options.attackKey.isPressed());
            case "Selected Slot":case "Hotbar Slot":return Integer.toString(p.getInventory().selectedSlot+1);
            case "Using Item":return yes(p.isUsingItem());case "Riding Status":case "Vehicle Status":return yes(p.hasVehicle());
            case "World Time":case "Day Time":case "Current World Time":return String.format(Locale.ROOT,"%02d:%02d",(mc.world.getTimeOfDay()/1000+6)%24,(mc.world.getTimeOfDay()%1000)*60/1000);
            case "Day Counter":case "World Day":return Long.toString(mc.world.getTimeOfDay()/24000L+1);case "World Tick":return Long.toString(mc.world.getTime());
            case "Dimension":case "Current Dimension":return mc.world.getRegistryKey().getValue().getPath().toUpperCase(Locale.ROOT);
            case "World Name":return mc.isInSingleplayer() && mc.getServer()!=null
                ? mc.getServer().getSaveProperties().getLevelName()
                : (mc.getCurrentServerEntry()==null?"MULTIPLAYER":mc.getCurrentServerEntry().name);
            case "Difficulty":return mc.world.getDifficulty().getName().toUpperCase(Locale.ROOT);
            case "Weather":case "Current Weather":return mc.world.isThundering()?"THUNDER":mc.world.isRaining()?"RAIN":"CLEAR";
            case "Rain Status":return yes(mc.world.isRaining());case "Thunder Status":return yes(mc.world.isThundering());
            case "Light Level":case "Block Light":return Integer.toString(mc.world.getLightLevel(pos));
            case "Above Ground":return yes(pos.getY()>mc.world.getSeaLevel());case "Below Sea Level":return Integer.toString(Math.max(0,mc.world.getSeaLevel()-pos.getY()));case "Sea Level Difference":return Integer.toString(pos.getY()-mc.world.getSeaLevel());
            case "World Height":case "Build Limit":return Integer.toString(mc.world.getHeight());case "Void Distance":return Integer.toString(Math.max(0,pos.getY()-mc.world.getBottomY()));
            case "Armor Toughness":return fmt(p.getArmor());case "Equipment Count":return armor+" / 4";case "Effect Count":case "Potion Effects":return Integer.toString(p.getStatusEffects().size());
            case "Main Hand Durability":return durability(p.getMainHandStack());case "Offhand Durability":return durability(p.getOffHandStack());
            case "Helmet Durability":return durability(p.getEquippedStack(EquipmentSlot.HEAD));case "Chestplate Durability":return durability(p.getEquippedStack(EquipmentSlot.CHEST));case "Leggings Durability":return durability(p.getEquippedStack(EquipmentSlot.LEGS));case "Boots Durability":return durability(p.getEquippedStack(EquipmentSlot.FEET));
            case "Current Armor":return armor+" pieces";case "Current Game Mode":return mc.interactionManager==null?"UNKNOWN":mc.interactionManager.getCurrentGameMode().getName().toUpperCase(Locale.ROOT);
            case "Player Name":return p.getName().getString();
            case "Session Timer":case "Play Session":return formatMillis(System.currentTimeMillis()-SESSION_STARTED_AT);
            case "Current Biome":return mc.world.getBiome(pos).getKey().map(key->key.getValue().toString()).orElse("UNKNOWN");
            case "Biome Position":case "Biome Coordinates":return "AT "+pos.getX()+", "+pos.getZ();
            case "Player Rotation":return fmt(p.getYaw())+" / "+fmt(p.getPitch());case "World Height Readout":return Integer.toString(mc.world.getHeight());case "Armor Piece Count":return armor+" / 4";case "Held Item Name":return item(p.getMainHandStack());case "Offhand Item Name":return item(p.getOffHandStack());case "Current Dimension Name":return mc.world.getRegistryKey().getValue().getPath();case "Player Position Readout":return pos.getX()+", "+pos.getY()+", "+pos.getZ();case "Current Velocity Readout":return fmt(v.length()*20)+" m/s";case "Current Weather Readout":return mc.world.isThundering()?"THUNDER":mc.world.isRaining()?"RAIN":"CLEAR";
            case "Screen State":return mc.currentScreen==null?"GAMEPLAY":"GUI OPEN";case "GUI Scale":return Integer.toString(mc.options.getGuiScale().getValue());case "Render Distance":return Integer.toString(mc.options.getViewDistance().getValue());
            case "Target Block":return mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult
                ? mc.world.getBlockState(((net.minecraft.util.hit.BlockHitResult)mc.crosshairTarget).getBlockPos()).getBlock().getName().getString() : "NONE";
            case "Target Entity":return mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult
                ? ((net.minecraft.util.hit.EntityHitResult)mc.crosshairTarget).getEntity().getName().getString() : "NONE";
            case "Current Target":return mc.crosshairTarget==null?"NONE":mc.crosshairTarget.getType().name();
            case "Crosshair Status":return mc.crosshairTarget==null?"NONE":"TARGETED";case "Attack Cooldown":return Math.round(p.getAttackCooldownProgress(0)*100)+"%";
            case "Fall Warning":return p.fallDistance>5?"ACTIVE":"OK";
            case "Low Health Warning":return p.getHealth()<=6?"ACTIVE":"OK";case "Low Hunger Warning":case "Low Food Warning":return hunger.getFoodLevel()<=6?"ACTIVE":"OK";case "Low Air Warning":return p.getAir()<60?"ACTIVE":"OK";
            case "Mount Speed":return p.hasVehicle()?fmt(p.getVehicle().getVelocity().length()*20)+" m/s":"NO VEHICLE";
            case "Moon Phase":return "DAY "+((mc.world.getTimeOfDay()/24000L)%8);
            case "Sky Light":return Integer.toString(mc.world.getLightLevel(pos));
            case "Active Effect Time":return p.getStatusEffects().isEmpty()?"NONE":p.getStatusEffects().stream().mapToInt(e->e.getDuration()).min().orElse(0)+" TICKS";
            case "Local X":return Integer.toString(Math.floorMod(pos.getX(),16));case "Local Z":return Integer.toString(Math.floorMod(pos.getZ(),16));
            case "Climb State":return yes(p.isClimbing());case "Fall State":return p.fallDistance>0?"FALLING":"STABLE";
            case "Time Until Sunrise":return Long.toString(Math.floorMod(24000-mc.world.getTimeOfDay(),24000));case "Time Until Sunset":return Long.toString(Math.floorMod(12000-mc.world.getTimeOfDay(),24000));
            case "Server Address":return mc.getCurrentServerEntry()==null?"SINGLEPLAYER":mc.getCurrentServerEntry().address;
            case "Game Mode":return mc.interactionManager==null?"UNKNOWN":mc.interactionManager.getCurrentGameMode().getName().toUpperCase(Locale.ROOT);
            case "Sprint Indicator":return p.isSprinting()?"SPRINTING":"NOT SPRINTING";case "Movement Indicator":return p.isSprinting()?"SPRINT":p.isSneaking()?"SNEAK":p.isSwimming()?"SWIM":p.isOnGround()?"WALK":"AIRBORNE";
            case "Jump Indicator":return yes(mc.options.jumpKey.isPressed());case "Sneak Indicator":return yes(mc.options.sneakKey.isPressed());case "Water Movement Indicator":return yes(p.isTouchingWater());
            case "Auto Tool Hint":return item(p.getMainHandStack());case "Durability Warning":return lowDurability(p.getEquippedStack(EquipmentSlot.HEAD),p.getEquippedStack(EquipmentSlot.CHEST),p.getEquippedStack(EquipmentSlot.LEGS),p.getEquippedStack(EquipmentSlot.FEET))?"LOW":"OK";
            case "Totem Warning":case "Empty Offhand Warning":return p.getOffHandStack().isEmpty()?"OFFHAND EMPTY":"READY";case "Effect Expiry Warning":return p.getStatusEffects().isEmpty()?"NONE":(p.getStatusEffects().stream().mapToInt(e->e.getDuration()).min().orElse(Integer.MAX_VALUE)<=200?"EXPIRING SOON":"OK");
            case "Night Warning":return mc.world.getTimeOfDay()%24000>=12000?"NIGHT":"DAY";case "Weather Warning":return mc.world.isThundering()?"THUNDER":mc.world.isRaining()?"RAIN":"CLEAR";case "Void Warning":return p.getY()<5?"DANGER":"SAFE";case "Target Information":return mc.crosshairTarget==null?"NONE":mc.crosshairTarget.getType().name();
            default:return null;
        }
    }
    private static String durability(ItemStack s){if(s.isEmpty())return "EMPTY";return s.isDamageable()?(s.getMaxDamage()-s.getDamage())+" / "+s.getMaxDamage():"UNBREAKABLE";}
    private static String item(ItemStack s){return s.isEmpty()?"EMPTY":s.getName().getString();}
    private static String fmt(double d){return String.format(Locale.ROOT,"%.2f",d);}
    private static String yes(boolean b){return b?"YES":"NO";}
    private static String direction(float yaw){String[] d={"SOUTH","WEST","NORTH","EAST"};return d[MathHelper.floor(yaw/90.0F+0.5F)&3];}
    private static String formatTicks(long t){long sec=t/20;return String.format(Locale.ROOT,"%02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60);}
    private static String formatMillis(long millis){long sec=Math.max(0,millis/1000);return String.format(Locale.ROOT,"%02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60);}
}
