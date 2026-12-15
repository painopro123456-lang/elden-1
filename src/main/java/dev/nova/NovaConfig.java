package dev.nova;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public final class NovaConfig {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("nova.json");
    public String activeProfile="PvP";
    public Map<String,Boolean> enabled=new LinkedHashMap<>();
    public Map<String,Integer> keybinds=new LinkedHashMap<>();
    public Map<String,Map<String,Boolean>> profiles=new LinkedHashMap<>();
    public List<String> pinned=new ArrayList<>();
    public String lastDeath="Not recorded";
    public List<String> chatFilters=new ArrayList<>();
    public Map<String,String> chatShortcuts=new LinkedHashMap<>();
    public List<String> notes=new ArrayList<>();
    public Map<String,Double> soundVolumes=new LinkedHashMap<>();
    public List<String> mutedSoundGroups=new ArrayList<>();

    public static NovaConfig load() {
        NovaConfig c=null;
        try { if(Files.exists(FILE)) try(Reader r=Files.newBufferedReader(FILE)){ c=GSON.fromJson(r,NovaConfig.class); } }
        catch(Exception e){ System.err.println("[Nova] Config read failed: "+e.getMessage()); }
        if(c==null)c=new NovaConfig();
        c.ensureDefaults(); c.save(); return c;
    }
    private void ensureDefaults() {
        if(enabled==null)enabled=new LinkedHashMap<>();
        if(keybinds==null)keybinds=new LinkedHashMap<>();
        if(profiles==null)profiles=new LinkedHashMap<>();
        if(pinned==null)pinned=new ArrayList<>();
        if(lastDeath==null)lastDeath="Not recorded";
        if(chatFilters==null)chatFilters=new ArrayList<>();
        if(chatShortcuts==null)chatShortcuts=new LinkedHashMap<>();
        if(notes==null)notes=new ArrayList<>();
        if(soundVolumes==null)soundVolumes=new LinkedHashMap<>();
        if(mutedSoundGroups==null)mutedSoundGroups=new ArrayList<>();
        profiles.computeIfAbsent("PvP",k->defaults("PvP"));
        profiles.computeIfAbsent("Survival",k->defaults("Survival"));
        profiles.computeIfAbsent("Builder",k->defaults("Builder"));
        if(!profiles.containsKey(activeProfile))activeProfile="PvP";
        for(NovaModule m:NovaModules.all()){
            enabled.putIfAbsent(m.id,profiles.get(activeProfile).getOrDefault(m.id,false));
            keybinds.putIfAbsent(m.id,-1);
        }
    }
    private static Map<String,Boolean> defaults(String p){
        Map<String,Boolean> map=new LinkedHashMap<>();
        for(NovaModule m:NovaModules.all())map.put(m.id,false);
        String[] ids="Survival".equals(p)
            ? new String[]{"armor","coords","day","light","biome","hunger-info","xp-progress","health-text","totem-counter","arrow-counter","held-item","spawn-distance","nether-coordinates","death-coordinates"}
            : "Builder".equals(p)
            ? new String[]{"fullbright","crosshair","coords","biome","block-info","light","chunk-coordinates","height-limit","speedometer","direction"}
            : new String[]{"zoom","fps","ping","armor","cps","keystrokes","sprint","coords","health-text"};
        for(String id:ids)if(map.containsKey(id))map.put(id,true);
        return map;
    }
    public boolean isEnabled(String id){return enabled.getOrDefault(id,false);}
    public void setEnabled(String id,boolean value){
        enabled.put(id,value);
        profiles.computeIfAbsent(activeProfile,k->new LinkedHashMap<>()).put(id,value);
        save();
    }
    public int getKeybind(String id){return keybinds.getOrDefault(id,-1);}
    public void setKeybind(String id,int key){keybinds.put(id,key);save();}
    public void applyProfile(String p){
        profiles.computeIfAbsent(p,k->defaults(p)); activeProfile=p;
        enabled.clear(); enabled.putAll(profiles.get(p));
        for(NovaModule m:NovaModules.all())enabled.putIfAbsent(m.id,false);
        save();
    }
    public void save(){
        try{Files.createDirectories(FILE.getParent());try(Writer w=Files.newBufferedWriter(FILE)){GSON.toJson(this,w);}}
        catch(Exception e){System.err.println("[Nova] Config save failed: "+e.getMessage());}
    }
}
