package dev.nova;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class NovaModules {
    private static final List<NovaModule> MODULES = new ArrayList<>();
    private static final Map<String,NovaModule> BY_ID = new LinkedHashMap<>();
    private NovaModules() {}
    public static void load() {
        MODULES.clear(); BY_ID.clear();
        try (InputStream in=NovaModules.class.getResourceAsStream("/assets/nova/modules.json")) {
            if (in==null) throw new IllegalStateException("Missing module catalogue");
            JsonArray rows=JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement element:rows) {
                JsonObject o=element.getAsJsonObject();
                NovaModule m=new NovaModule(o.get("id").getAsString(),o.get("name").getAsString(),
                    o.get("description").getAsString(),o.get("category").getAsString(),
                    o.get("icon").getAsString(),o.get("implemented").getAsBoolean());
                MODULES.add(m); BY_ID.put(m.id,m);
            }
        } catch(Exception e) { throw new IllegalStateException("Could not load Nova catalogue",e); }
    }
    public static List<NovaModule> all(){ return Collections.unmodifiableList(MODULES); }
    public static NovaModule get(String id){ return BY_ID.get(id); }
    public static int implementedCount(){ return (int)MODULES.stream().filter(m->m.implemented).count(); }
}
