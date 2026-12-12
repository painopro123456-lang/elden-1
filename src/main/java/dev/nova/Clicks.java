package dev.nova;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

/** Counts mouse clicks in the last second. Polled every frame. */
public final class Clicks {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void poll(Minecraft mc) {
        long window = mc.getWindow().handle(), now = Util.getMillis();
        boolean l = GLFW.glfwGetMouseButton(window, 0) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, 1) == GLFW.GLFW_PRESS;
        if (l && !leftDown) LEFT.add(now);
        if (r && !rightDown) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }
    public static String text() { return LEFT.size() + " | " + RIGHT.size() + " CPS"; }
}
