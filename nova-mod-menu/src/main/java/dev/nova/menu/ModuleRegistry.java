package dev.nova.menu;

import net.minecraft.client.MinecraftClient;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Central registry for NOVA's client-side modules. Every registered module has a live HUD or gameplay effect. */
public final class ModuleRegistry {
    public enum Category { HUD, INFO, VISUAL, MOVEMENT, UTILITY }

    public static final class Module {
        private final String name, description;
        private final Category category;
        private boolean enabled;
        Module(String name, String description, Category category) {
            this.name=name; this.description=description; this.category=category;
        }
        public String name(){return name;} public String description(){return description;}
        public Category category(){return category;} public boolean enabled(){return enabled;}
        public void toggle(){setEnabled(!enabled);} public void setEnabled(boolean value){
            if(enabled==value)return; enabled=value; ModuleRegistry.INSTANCE.applySetting(name,value); ModuleRegistry.INSTANCE.save();
        }
    }

    private static final ModuleRegistry INSTANCE=new ModuleRegistry();
    private final List<Module> modules=new ArrayList<>();
    private Path configPath;
    private double previousGamma=-1;
    private boolean previousBob=true;
    private int previousFov=-1;
    private ModuleRegistry(){}
    public static ModuleRegistry get(){return INSTANCE;}
    public List<Module> all(){return Collections.unmodifiableList(modules);}
    public long count(){return modules.size();}
    public Module find(String name){return modules.stream().filter(m->m.name.equals(name)).findFirst().orElse(null);}
    public boolean enabled(String name){Module m=find(name);return m!=null&&m.enabled;}

    private void add(String n,String d,Category c){
        if(find(n)!=null) throw new IllegalStateException("Duplicate NOVA module: "+n);
        modules.add(new Module(n,d,c));
    }
    private void addMany(Category c,String... names){for(String n:names)add(n,descriptionFor(n),c);}
    private String descriptionFor(String n){
        if(n.startsWith("Armor "))return "Live durability and equipped-item information.";
        if(n.startsWith("Key ")||n.equals("Keystrokes"))return "Live keyboard and movement input display.";
        if(n.contains("Coordinate")||n.contains("Position")||n.contains("Chunk"))return "Live player location and world-position readout.";
        if(n.contains("Health")||n.contains("Hunger")||n.contains("Air")||n.contains("Food"))return "Live player survival status readout.";
        if(n.contains("Speed")||n.contains("Velocity")||n.contains("Movement"))return "Live movement and motion readout.";
        if(n.contains("Time")||n.contains("Day")||n.contains("World"))return "Live world-state information.";
        if(n.equals("Fullbright"))return "Raises local world brightness; restores the previous setting when disabled.";
        if(n.equals("Auto Sprint"))return "Automatically sprints while moving forward when hunger permits.";
        if(n.equals("No View Bob"))return "Disables first-person camera bobbing and restores your setting.";
        if(n.equals("Wide FOV"))return "Sets a wider field of view and restores your previous value.";
        return "Live client-side status overlay; no server-side data is fabricated.";
    }

    public void registerDefaults(){
        modules.clear();
        addMany(Category.HUD,
            "FPS","Keystrokes","Armor Status","Armor Helmet","Armor Chestplate","Armor Leggings","Armor Boots","Offhand Item","Held Item","Held Item Count",
            "Health","Health Percentage","Absorption","Hunger","Saturation","Experience","Experience Level","Air","Air Percentage","Fire Status",
            "Coordinates","Block Coordinates","Chunk Coordinates","Region Coordinates","Direction","Yaw","Pitch","Horizontal Speed","Vertical Speed","Total Speed",
            "Velocity X","Velocity Y","Velocity Z","On Ground","Sprinting","Sneaking","Swimming","Flying Status","Fall Distance","Movement State",
            "Jump Key","Forward Key","Back Key","Left Key","Right Key","Sneak Key","Sprint Key","Use Key","Attack Key","Jump Status",
            "Target Block","Target Entity","Crosshair Status","Selected Slot","Hotbar Slot","Attack Cooldown","Using Item","Riding Status","Vehicle Status","Mount Speed",
            "World Time","Day Time","Day Counter","Dimension","World Name","Difficulty","Weather","Rain Status","Thunder Status","Moon Phase",
            "Biome Position","Light Level","Sky Light","Block Light","Above Ground","Below Sea Level","Sea Level Difference","World Height","Build Limit","Void Distance",
            "Armor Total","Armor Toughness","Main Hand Durability","Offhand Durability","Helmet Durability","Chestplate Durability","Leggings Durability","Boots Durability","Equipment Count","Effect Count",
            "Potion Effects","Active Effect Time","Food Level","Food Saturation","Max Health","Current Health","Health Missing","Air Supply","Air Missing","Fire Ticks",
            "Position X","Position Y","Position Z","Block X","Block Y","Block Z","Chunk X","Chunk Z","Local X","Local Z",
            "Velocity Magnitude","Horizontal Velocity","Vertical Velocity","Walk State","Sprint State","Sneak State","Water State","Lava State","Climb State","Fall State",
            "World Tick","Time Until Sunrise","Time Until Sunset","World Day","Server Address","Player Name","Game Mode","Screen State","GUI Scale","Render Distance"
        );
        addMany(Category.INFO,
            "Session Timer","Play Session","Current Dimension","Current Biome","Current Coordinates","Current Direction","Current FPS","Current Hunger","Current Experience",
            "Current Weather","Current World Time","Current Game Mode","Current Target","Current Held Item","Current Armor","Current Chunk","Current Region","Current Speed","Current Velocity"
        );
        addMany(Category.VISUAL,"Fullbright","No View Bob","Wide FOV","Biome Coordinates","Player Rotation","World Height Readout","Armor Piece Count","Held Item Name","Offhand Item Name","Current Dimension Name","Player Position Readout","Current Velocity Readout","Current Weather Readout");
        addMany(Category.MOVEMENT,"Auto Sprint","Sprint Indicator","Movement Indicator","Jump Indicator","Sneak Indicator","Water Movement Indicator","Fall Warning","Low Health Warning","Low Hunger Warning","Low Air Warning");
        addMany(Category.UTILITY,"Auto Tool Hint","Durability Warning","Totem Warning","Empty Offhand Warning","Low Food Warning","Effect Expiry Warning","Night Warning","Weather Warning","Void Warning","Target Information");
        configPath=MinecraftClient.getInstance().runDirectory.toPath().resolve("config/nova-menu.properties");
        HudLayout.init(MinecraftClient.getInstance().runDirectory.toPath().resolve("config"));
        load(); applyAllSettings();
    }

    private void applyAllSettings(){
        // Never write disabled defaults into the user's Minecraft options.
        for(Module m:modules) if(m.enabled) applySetting(m.name,true);
    }
    private void applySetting(String name,boolean on){
        MinecraftClient mc=MinecraftClient.getInstance(); if(mc.options==null)return;
        if(name.equals("Fullbright")){
            if(on){if(previousGamma<0)previousGamma=mc.options.getGamma().getValue();mc.options.getGamma().setValue(16.0);}
            else if(previousGamma>=0){mc.options.getGamma().setValue(previousGamma);previousGamma=-1;}
        } else if(name.equals("No View Bob")){
            if(on){previousBob=mc.options.getBobView().getValue();mc.options.getBobView().setValue(false);}
            else mc.options.getBobView().setValue(previousBob);
        } else if(name.equals("Wide FOV")){
            if(on){if(previousFov<0)previousFov=mc.options.getFov().getValue();mc.options.getFov().setValue(110);}
            else if(previousFov>=0){mc.options.getFov().setValue(previousFov);previousFov=-1;}
        }
    }

    public void tick(MinecraftClient client){
        if(client.player==null||client.options==null)return;
        if(enabled("Auto Sprint") && client.currentScreen==null && !client.player.isSneaking()) {
            boolean moving=client.options.forwardKey.isPressed();
            boolean fed=client.player.getHungerManager().getFoodLevel()>6;
            client.player.setSprinting(moving && fed);
        }
    }

    /** Restore client options changed by NOVA when the menu is shut down. */
    public void restoreClientOptions(){
        MinecraftClient mc=MinecraftClient.getInstance();
        if(mc.options==null)return;
        if(previousGamma>=0){mc.options.getGamma().setValue(previousGamma);previousGamma=-1;}
        if(enabled("No View Bob"))mc.options.getBobView().setValue(previousBob);
        if(previousFov>=0){mc.options.getFov().setValue(previousFov);previousFov=-1;}
    }
    private void load(){
        if(configPath==null||!Files.exists(configPath))return;Properties p=new Properties();
        try(Reader r=Files.newBufferedReader(configPath)){p.load(r);for(Module m:modules)m.enabled=Boolean.parseBoolean(p.getProperty(m.name,"false"));}
        catch(IOException ignored){}
    }
    private void save(){if(configPath==null)return;Properties p=new Properties();for(Module m:modules)p.setProperty(m.name,Boolean.toString(m.enabled));
        try{Files.createDirectories(configPath.getParent());try(Writer w=Files.newBufferedWriter(configPath)){p.store(w,"NOVA module settings");}}catch(IOException ignored){}
    }
}
