package dev.nova.menu;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public final class HudLayout {
    private static final List<String> IDS = List.of("INFO","ARMOR","KEYS","EFFECTS","TARGET");
    private static final Map<String,int[]> POS = new HashMap<>();
    private static final Set<String> HIDDEN = new HashSet<>();
    private static Path file;
    private HudLayout() {}
    public static void init(Path dir) {
        file = dir.resolve("nova-hud-layout.properties");
        POS.clear(); HIDDEN.clear();
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
            for (String id : IDS) {
                String v = p.getProperty(id);
                if (v != null) {
                    String[] a = v.split(",");
                    if (a.length == 2) try { POS.put(id, new int[]{Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim())}); } catch (NumberFormatException ignored) {}
                }
                if (Boolean.parseBoolean(p.getProperty(id + ".hidden", "false"))) HIDDEN.add(id);
            }
        } catch (IOException ignored) {}
    }
    public static int x(String id,int fallback) { int[] p=POS.get(id); return p==null?fallback:p[0]; }
    public static int y(String id,int fallback) { int[] p=POS.get(id); return p==null?fallback:p[1]; }
    public static boolean visible(String id) { return !HIDDEN.contains(id); }
    public static void toggleVisible(String id) { if (!HIDDEN.add(id)) HIDDEN.remove(id); save(); }
    public static void move(String id,int x,int y) { POS.put(id,new int[]{x,y}); }
    public static void reset() { POS.clear(); HIDDEN.clear(); save(); }
    public static void save() {
        if (file==null) return;
        Properties p=new Properties();
        POS.forEach((k,v)->p.setProperty(k,v[0]+","+v[1]));
        for(String id:HIDDEN) p.setProperty(id+".hidden","true");
        try { Files.createDirectories(file.getParent()); try(Writer w=Files.newBufferedWriter(file)){p.store(w,"NOVA HUD layout");} } catch(IOException ignored) {}
    }
}
