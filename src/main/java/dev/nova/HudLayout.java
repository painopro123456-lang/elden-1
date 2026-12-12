package dev.nova;

import java.util.Properties;

/** Stores snapped offsets for the four traditional HUD groups. */
public final class HudLayout {
    private static final String[] IDS = {"array", "armor", "keystrokes", "cps"};
    private static final int GRID = 8;
    private static final int[] X = new int[IDS.length];
    private static final int[] Y = new int[IDS.length];

    private HudLayout() {}

    public static int x(String id) { return X[index(id)]; }
    public static int y(String id) { return Y[index(id)]; }

    public static void move(String id, double dx, double dy) {
        int i = index(id);
        X[i] = Math.round((X[i] + (float) dx) / GRID) * GRID;
        Y[i] = Math.round((Y[i] + (float) dy) / GRID) * GRID;
    }

    public static void load(Properties properties) {
        for (int i = 0; i < IDS.length; i++) {
            X[i] = parse(properties.getProperty("hud." + IDS[i] + ".x"));
            Y[i] = parse(properties.getProperty("hud." + IDS[i] + ".y"));
        }
    }

    public static void save(Properties properties) {
        for (int i = 0; i < IDS.length; i++) {
            properties.setProperty("hud." + IDS[i] + ".x", Integer.toString(X[i]));
            properties.setProperty("hud." + IDS[i] + ".y", Integer.toString(Y[i]));
        }
    }

    private static int parse(String value) {
        if (value == null) return 0;
        try { return Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return 0; }
    }

    private static int index(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        throw new IllegalArgumentException("Unknown HUD group: " + id);
    }
}
