package dev.nova.menu;

import net.minecraft.client.Minecraft;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Central registry for NOVA modules. Unimplemented entries are visibly marked SOON in the menu. */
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
        public boolean implemented(){return ModuleRegistry.isImplemented(name);}
        public void toggle(){setEnabled(!enabled);} public void setEnabled(boolean value){
            if(enabled==value)return; enabled=value; ModuleRegistry.INSTANCE.applySetting(name,value); ModuleRegistry.INSTANCE.save();
        }
    }

    private static final ModuleRegistry INSTANCE=new ModuleRegistry();
    private final List<Module> modules=new ArrayList<>();
    private Path configPath;
    private Double previousGamma;
    private Boolean previousBob;
    private Integer previousFov;
    private int wideFov=110;
    private ModuleRegistry(){}
    public static ModuleRegistry get(){return INSTANCE;}
    public List<Module> all(){return Collections.unmodifiableList(modules);}
    public long count(){return modules.size();}
    public long readyCount(){return modules.stream().filter(Module::implemented).count();}
    public int wideFov(){return wideFov;}
    public void adjustWideFov(int delta){wideFov=Math.max(70,Math.min(110,wideFov+delta));if(enabled("Wide FOV"))applySetting("Wide FOV",true);save();}
    private static boolean isImplemented(String name){
        return Set.of("FPS","Current FPS","Keystrokes","Armor Status","Armor Helmet","Armor Chestplate","Armor Leggings","Armor Boots","Health","Current Health","Absorption","Hunger","Food Level","Air","Air Supply","Coordinates","Block Coordinates","Direction","Saturation","Experience","Sprinting","Horizontal Speed","Yaw","Pitch","Velocity X","Velocity Y","Velocity Z","On Ground","Sneaking","Swimming","Fall Distance","Health Percentage","Hunger Percentage","Max Health","Health Missing","Position X","Position Y","Position Z","Block X","Block Y","Block Z","Bright Gamma","No View Bob","Wide FOV","Auto Sprint").contains(name);
    }
    public Module find(String name){return modules.stream().filter(m->m.name.equals(name)).findFirst().orElse(null);}
    public boolean enabled(String name){Module m=find(name);return m!=null&&m.enabled;}

    private void add(String n,String d,Category c){
        if(find(n)!=null) throw new IllegalStateException("Duplicate NOVA module: "+n);
        modules.add(new Module(n,d,c));
    }
    private void addMany(Category c,String... names){for(String n:names)add(n,descriptionFor(n),c);}
    private String descriptionFor(String n){
        if(!isImplemented(n))return "Not implemented yet. This entry is reserved and does not change gameplay or HUD.";
        if(n.startsWith("Armor "))return "Live durability and equipped-item information.";
        if(n.startsWith("Key ")||n.equals("Keystrokes"))return "Live keyboard and movement input display.";
        if(n.contains("Coordinate")||n.contains("Position")||n.contains("Chunk")||n.startsWith("Block "))return "Live player location and world-position readout.";
        if(n.contains("Health")||n.contains("Hunger")||n.contains("Air")||n.contains("Food")||n.equals("Saturation"))return "Live player survival status readout.";
        if(n.contains("Speed")||n.contains("Velocity")||n.contains("Movement")||n.equals("Sprinting"))return "Live movement and motion readout.";
        if(n.equals("Experience"))return "Live experience level and progress readout.";
        if(n.contains("Time")||n.contains("Day")||n.contains("World"))return "Live world-state information.";
        if(n.equals("Bright Gamma"))return "Sets vanilla gamma to maximum brightness; restores the previous setting when disabled.";
        if(n.equals("Auto Sprint"))return "Automatically sprints while moving forward when hunger permits.";
        if(n.equals("No View Bob"))return "Disables first-person camera bobbing and restores your setting.";
        if(n.equals("Wide FOV"))return "Sets a wider field of view and restores your previous value.";
        return "Not implemented yet. This entry is reserved and does not change gameplay or HUD.";
    }

    public void registerDefaults(){
        modules.clear();
        addMany(Category.HUD,
            "FPS","Keystrokes","Armor Status","Armor Helmet","Armor Chestplate","Armor Leggings","Armor Boots","Offhand Item","Held Item","Held Item Count",
            "Health","Health Percentage","Absorption","Hunger","Hunger Percentage","Saturation","Experience","Experience Level","Air","Air Percentage","Fire Status",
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
        addMany(Category.VISUAL,"Bright Gamma","No View Bob","Wide FOV","Biome Coordinates","Player Rotation","World Height Readout","Armor Piece Count","Held Item Name","Offhand Item Name","Current Dimension Name","Player Position Readout","Current Velocity Readout","Current Weather Readout");
        addMany(Category.MOVEMENT,"Auto Sprint","Sprint Indicator","Movement Indicator","Jump Indicator","Sneak Indicator","Water Movement Indicator","Fall Warning","Low Health Warning","Low Hunger Warning","Low Air Warning");
        addMany(Category.UTILITY,"Auto Tool Hint","Durability Warning","Totem Warning","Empty Offhand Warning","Low Food Warning","Effect Expiry Warning","Night Warning","Weather Warning","Void Warning","Target Information");
        configPath=FabricLoader.getInstance().getConfigDir().resolve("nova-menu.properties");
        HudLayout.init(FabricLoader.getInstance().getConfigDir());
        load(); applyAllSettings();
    }

    private void applyAllSettings(){
        // Never write disabled defaults into the user's Minecraft options.
        for(Module m:modules) if(m.enabled) applySetting(m.name,true);
    }
    private void applySetting(String name,boolean on){
        Minecraft client=Minecraft.getInstance();
        if(client==null||client.options==null)return;
        switch(name){
            case "Bright Gamma" -> {
                if(on){
                    if(previousGamma==null)previousGamma=client.options.gamma().getValue();
                    client.options.gamma().setValue(1.0);
                }else if(previousGamma!=null){
                    client.options.gamma().setValue(previousGamma); previousGamma=null;
                }
            }
            case "No View Bob" -> {
                if(on){
                    if(previousBob==null)previousBob=client.options.bobView().getValue();
                    client.options.bobView().setValue(false);
                }else if(previousBob!=null){
                    client.options.bobView().setValue(previousBob); previousBob=null;
                }
            }
            case "Wide FOV" -> {
                if(on){
                    if(previousFov==null)previousFov=client.options.fov().getValue();
                    client.options.fov().setValue(wideFov);
                }else if(previousFov!=null){
                    client.options.fov().setValue(previousFov); previousFov=null;
                }
            }
        }
        client.options.save();
    }

    public void tick(Minecraft client){
        if(client.player==null)return;
        if(enabled("Auto Sprint")){
            boolean forward=client.options.keyUp.isDown();
            boolean canSprint=forward&&!client.player.isCrouching()
                &&client.player.getFoodData().getFoodLevel()>6
                &&!client.player.isPassenger();
            if(canSprint&&!client.player.isSprinting())client.player.setSprinting(true);
        }
    }

    /** Restore client options changed by NOVA when the menu is shut down. */
    public void restoreClientOptions(){
        Minecraft client=Minecraft.getInstance();
        if(client==null||client.options==null)return;
        if(previousGamma!=null){client.options.gamma().setValue(previousGamma);previousGamma=null;}
        if(previousBob!=null){client.options.bobView().setValue(previousBob);previousBob=null;}
        if(previousFov!=null){client.options.fov().setValue(previousFov);previousFov=null;}
        client.options.save();
    }
    private void load(){
        if(configPath==null||!Files.exists(configPath))return;Properties p=new Properties();
        try(Reader r=Files.newBufferedReader(configPath)){
            p.load(r);
            try{wideFov=Math.max(70,Math.min(110,Integer.parseInt(p.getProperty("wideFov","110"))));}
            catch(NumberFormatException ignored){}
            for(Module m:modules)m.enabled=Boolean.parseBoolean(p.getProperty(m.name,"false"));
        }catch(IOException ignored){}
    }
    private void save(){if(configPath==null)return;Properties p=new Properties();p.setProperty("wideFov",Integer.toString(wideFov));for(Module m:modules)p.setProperty(m.name,Boolean.toString(m.enabled));
        try{Files.createDirectories(configPath.getParent());try(Writer w=Files.newBufferedWriter(configPath)){p.store(w,"NOVA module settings");}}catch(IOException ignored){}
    }
}
