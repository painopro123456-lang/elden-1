package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Input/window compatibility facade:
 * 26.2 uses GLFW behind InputConstants; 26.3 uses SDL3 and has no GLFW classes.
 * Reflection is intentionally confined here for the changed backend methods.
 */
public final class NovaInput {
    private NovaInput() {}

    public static KeyMapping registerKey(String name, int key, KeyMapping.Category category) {
        try {
            for (Constructor<?> constructor : KeyMapping.class.getDeclaredConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                constructor.setAccessible(true);
                if (types.length == 4 && types[0] == String.class && types[1].isEnum()
                        && types[2] == int.class && types[3].isInstance(category)) {
                    Object keyboardType = null;
                    for (Object constant : types[1].getEnumConstants()) {
                        String enumName = ((Enum<?>) constant).name();
                        if (enumName.equals("KEYBOARD") || enumName.equals("KEYSYM")) {
                            keyboardType = constant;
                            break;
                        }
                    }
                    if (keyboardType != null) {
                        return KeyMappingHelper.registerKeyMapping(
                                (KeyMapping) constructor.newInstance(name, keyboardType, key, category));
                    }
                }
                if (types.length == 3 && types[0] == String.class
                        && types[1] == int.class && types[2].isInstance(category)) {
                    return KeyMappingHelper.registerKeyMapping(
                            (KeyMapping) constructor.newInstance(name, key, category));
                }
            }
            throw new NoSuchMethodException("No compatible KeyMapping constructor");
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not register NOVA key mapping: " + name, exception);
        }
    }

    public static boolean isKeyDown(Minecraft client, int key) {
        try {
            for (Method method : InputConstants.class.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals("isKeyDown")) continue;
                method.setAccessible(true);
                if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == int.class) {
                    return Boolean.TRUE.equals(method.invoke(null, key));
                }
                if (method.getParameterCount() == 2
                        && method.getParameterTypes()[0] == long.class
                        && method.getParameterTypes()[1] == int.class) {
                    Object handle = client.getWindow().getClass().getMethod("handle").invoke(client.getWindow());
                    return Boolean.TRUE.equals(method.invoke(null, ((Number) handle).longValue(), key));
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // Input can be unavailable during early startup or shutdown.
        }
        return false;
    }

    public static boolean setRawMouseInput(Minecraft client, boolean enabled) {
        try {
            Method supported = InputConstants.class.getMethod("isRawMouseInputSupported");
            if (!Boolean.TRUE.equals(supported.invoke(null))) return false;
            Object handle = client.getWindow().getClass().getMethod("handle").invoke(client.getWindow());
            Method update = InputConstants.class.getMethod("updateRawMouseInput", long.class, boolean.class);
            update.invoke(null, ((Number) handle).longValue(), enabled);
            return true;
        } catch (ReflectiveOperationException ignored) {
            // 26.3 removed the raw-input toggle; relative mouse input is handled by SDL.
            return false;
        }
    }

    public static boolean isWindowActive(Minecraft client) {
        try {
            Object result = client.getWindow().getClass().getMethod("isActive").invoke(client.getWindow());
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException ignored) {
            return true;
        }
    }

    public static String getWindowTitle(Minecraft client) {
        try {
            Object title = client.getWindow().getClass().getMethod("getTitle").invoke(client.getWindow());
            return title == null ? "Minecraft" : title.toString();
        } catch (ReflectiveOperationException ignored) {
            return "Minecraft";
        }
    }

    public static void setWindowTitle(Minecraft client, String title) {
        try {
            client.getWindow().getClass().getMethod("setTitle", String.class).invoke(client.getWindow(), title);
        } catch (ReflectiveOperationException ignored) {
            // Some backends manage the native title themselves.
        }
    }
}
