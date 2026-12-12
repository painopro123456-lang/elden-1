package dev.nova;

import java.util.ArrayDeque;
import net.minecraft.util.Util;

/** Counts actual mouse press events in a rolling one-second window. */
public final class Clicks {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    private Clicks() {}

    public static void record(int button) {
        long now = Util.getMillis();
        if (button == 0) LEFT.addLast(now);
        else if (button == 1) RIGHT.addLast(now);
        prune(now);
    }

    private static void prune(long now) {
        while (!LEFT.isEmpty() && now - LEFT.peekFirst() >= 1000) LEFT.removeFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() >= 1000) RIGHT.removeFirst();
    }

    public static String text() {
        prune(Util.getMillis());
        return "LMB " + LEFT.size() + " CPS   RMB " + RIGHT.size() + " CPS";
    }
}
