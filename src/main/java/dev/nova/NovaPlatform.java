package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

/**
 * Small compatibility layer for Minecraft's 26.2 GLFW and 26.3 SDL input backends.
 * Shared module code must use InputConstants values and must not link directly to GLFW.
 */
public final class NovaPlatform {
    private static final String GLFW_CLASS = "org.lwjgl.glfw.GLFW";

    private NovaPlatform() {}

    /**
     * 0 is the unknown/unbound keyboard scancode on the SDL backend. Treat legacy
     * -1 values from older Nova configs as unbound too, avoiding 26.3 buffer bounds crashes.
     */
    public static boolean isUnboundKey(int key) {
        return key <= 0;
    }

    public static int unboundKeyCode() {
        return 0;
    }

    /**
     * InputConstants changed from isKeyDown(windowHandle, key) to isKeyDown(key)
     * when Minecraft moved from GLFW to SDL in 26.3.
     */
    public static boolean isKeyDown(Minecraft client, int key) {
        if (client == null || isUnboundKey(key)) return false;
        try {
            Method sdlMethod = InputConstants.class.getMethod("isKeyDown", int.class);
            return Boolean.TRUE.equals(sdlMethod.invoke(null, key));
        } catch (NoSuchMethodException ignored) {
            try {
                Method glfwMethod = InputConstants.class.getMethod("isKeyDown", long.class, int.class);
                return Boolean.TRUE.equals(glfwMethod.invoke(null, client.getWindow().handle(), key));
            } catch (ReflectiveOperationException exception) {
                System.err.println("[Nova] Could not read key state: " + exception.getMessage());
                return false;
            }
        } catch (ReflectiveOperationException exception) {
            System.err.println("[Nova] Could not read key state: " + exception.getMessage());
            return false;
        }
    }

    /** Window focus is now exposed by Window itself; older mappings may call it isActive. */
    public static boolean isWindowFocused(Minecraft client) {
        if (client == null || client.getWindow() == null) return true;
        Object window = client.getWindow();
        for (String name : new String[]{"isFocused", "isActive"}) {
            try {
                Method method = window.getClass().getMethod(name);
                return Boolean.TRUE.equals(method.invoke(window));
            } catch (ReflectiveOperationException ignored) {
                // Try the next name used by the supported Minecraft versions.
            }
        }
        return true;
    }

    /**
     * Raw mouse mode was configurable under GLFW. In 26.3 SDL owns relative mouse
     * mode while playing, so the old toggle API is absent; in that case this is a safe no-op.
     */
    public static boolean updateRawMouseInput(Minecraft client, boolean enabled) {
        if (client == null || client.getWindow() == null) return false;
        try {
            Method supported = InputConstants.class.getMethod("isRawMouseInputSupported");
            if (!Boolean.TRUE.equals(supported.invoke(null))) return false;

            for (Method method : InputConstants.class.getMethods()) {
                if (method.getName().equals("updateRawMouseInput")
                        && Modifier.isStatic(method.getModifiers())
                        && method.getParameterCount() == 2
                        && method.getParameterTypes()[1] == boolean.class
                        && method.getParameterTypes()[0].isInstance(client.getWindow())) {
                    method.invoke(null, client.getWindow(), enabled);
                    return true;
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // Minecraft 26.3 no longer exposes the GLFW raw-mouse toggle.
        }
        return false;
    }

    /**
     * GLFW-backed controllers can be queried on 26.2. Return null on SDL builds
     * where this legacy API is not present, so the HUD can report unsupported
     * instead of incorrectly claiming that no controllers are connected.
     */
    public static List<String> controllerNames() {
        try {
            Class<?> glfw = Class.forName(GLFW_CLASS);
            int first = glfw.getField("GLFW_JOYSTICK_1").getInt(null);
            int last = glfw.getField("GLFW_JOYSTICK_LAST").getInt(null);
            Method present = glfw.getMethod("glfwJoystickPresent", int.class);
            Method getName = glfw.getMethod("glfwGetJoystickName", int.class);
            List<String> names = new ArrayList<>();
            for (int jid = first; jid <= last; jid++) {
                if (!Boolean.TRUE.equals(present.invoke(null, jid))) continue;
                Object value = getName.invoke(null, jid);
                String name = value == null ? "" : value.toString();
                names.add(name.isBlank() ? "Controller " + (jid - first + 1) : name);
            }
            return names;
        } catch (ReflectiveOperationException | LinkageError exception) {
            return null;
        }
    }

    public static String readWindowTitle(Minecraft client) {
        if (client == null || client.getWindow() == null) return "Minecraft";
        try {
            Class<?> glfw = Class.forName(GLFW_CLASS);
            Method getTitle = glfw.getMethod("glfwGetWindowTitle", long.class);
            Object title = getTitle.invoke(null, client.getWindow().handle());
            if (title != null && !title.toString().isBlank()) return title.toString();
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // SDL's Window does not expose its title as a readable native string.
        }
        return "Minecraft";
    }

    public static void setWindowTitle(Minecraft client, String title) {
        if (client != null && client.getWindow() != null) client.getWindow().setTitle(title);
    }

    /** Resolve display names without linking to the old native GLFW key-name function. */
    public static String keyName(KeyEvent event) {
        if (event == null) return "Unknown";
        try {
            Object key = null;
            for (Method method : InputConstants.class.getMethods()) {
                if (!method.getName().equals("getKey") || !Modifier.isStatic(method.getModifiers())) continue;
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 1 && parameters[0].isInstance(event)) {
                    key = method.invoke(null, event);
                    break;
                }
            }
            if (key == null) {
                int scanCode = 0;
                for (String accessor : new String[]{"scancode", "scanCode"}) {
                    try {
                        scanCode = ((Number) event.getClass().getMethod(accessor).invoke(event)).intValue();
                        break;
                    } catch (ReflectiveOperationException ignored) {
                        // This event accessor differs between supported versions.
                    }
                }
                Method oldGetKey = InputConstants.class.getMethod("getKey", int.class, int.class);
                key = oldGetKey.invoke(null, event.key(), scanCode);
            }
            Method displayName = key.getClass().getMethod("getDisplayName");
            Object component = displayName.invoke(key);
            String value = component == null ? null : component.toString();
            if (component != null) {
                try {
                    value = component.getClass().getMethod("getString").invoke(component).toString();
                } catch (ReflectiveOperationException ignored) {
                    // Fall back to the component's toString implementation.
                }
            }
            return value == null || value.isBlank() ? "KEY " + event.key() : value.toUpperCase();
        } catch (ReflectiveOperationException exception) {
            return "KEY " + event.key();
        }
    }
}
