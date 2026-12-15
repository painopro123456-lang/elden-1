package dev.nova;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Client-only chat quality-of-life features, using Fabric's supported chat events. */
public final class NovaChatModules {
    private static final int MAX_HISTORY = 160;
    private static final ArrayDeque<ChatEntry> HISTORY = new ArrayDeque<>();
    private static final ArrayDeque<ChatEntry> WHISPERS = new ArrayDeque<>();
    private static final ArrayDeque<String> COMMAND_HISTORY = new ArrayDeque<>();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
    private static String lastMention = "";
    private static long mentionExpiresAt;
    private NovaChatModules() {}

    public static void initialize() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register(NovaChatModules::allowIncoming);
        ClientSendMessageEvents.MODIFY_CHAT.register(NovaChatModules::modifyOutgoing);
        ClientSendMessageEvents.COMMAND.register(NovaChatModules::recordCommand);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("nova")
                .then(ClientCommands.literal("volume")
                    .then(ClientCommands.argument("group", StringArgumentType.word())
                        .then(ClientCommands.argument("level", DoubleArgumentType.doubleArg(0.0, 1.0)).executes(ctx -> {
                            String group = StringArgumentType.getString(ctx, "group");
                            double level = DoubleArgumentType.getDouble(ctx, "level");
                            if (NovaAudioModules.setVolume(group, level)) ctx.getSource().sendFeedback(Component.literal("Nova: " + group + " volume set to " + Math.round(level * 100) + "%"));
                            else ctx.getSource().sendFeedback(Component.literal("Unknown sound group. Use master, music, records, weather, blocks, hostile, neutral, players, ambient or voice."));
                            return 1;
                        }))))
                .then(ClientCommands.literal("mute")
                    .then(ClientCommands.argument("group", StringArgumentType.word()).executes(ctx -> {
                        String group = StringArgumentType.getString(ctx, "group");
                        if (NovaAudioModules.setMuted(group, true)) ctx.getSource().sendFeedback(Component.literal("Nova: muted " + group));
                        else ctx.getSource().sendFeedback(Component.literal("Unknown sound group."));
                        return 1;
                    })))
                .then(ClientCommands.literal("unmute")
                    .then(ClientCommands.argument("group", StringArgumentType.word()).executes(ctx -> {
                        String group = StringArgumentType.getString(ctx, "group");
                        if (NovaAudioModules.setMuted(group, false)) ctx.getSource().sendFeedback(Component.literal("Nova: unmuted " + group));
                        else ctx.getSource().sendFeedback(Component.literal("Unknown sound group."));
                        return 1;
                    })))
                .then(ClientCommands.literal("screenshot").executes(ctx -> {
                    if (NovaClient.isEnabled("screenshots")) {
                        Screenshot.grab(Minecraft.getInstance(), false);
                        ctx.getSource().sendFeedback(Component.literal("Nova: screenshot saved."));
                    } else ctx.getSource().sendFeedback(Component.literal("Enable Screenshots in the Nova menu first."));
                    return 1;
                }))
                .then(ClientCommands.literal("screenshotcopy").executes(ctx -> {
                    if (!NovaClient.isEnabled("clipboard-screenshots")) {
                        ctx.getSource().sendFeedback(Component.literal("Enable Clipboard Screenshots in the Nova menu first."));
                        return 0;
                    }
                    if (NovaClipboardScreenshot.request()) {
                        ctx.getSource().sendFeedback(Component.literal("Nova: screenshot captured; copying it to the clipboard…"));
                        return 1;
                    }
                    ctx.getSource().sendFeedback(Component.literal("Nova: a screenshot copy is already pending."));
                    return 0;
                }))
                .then(ClientCommands.literal("packs").executes(ctx -> {
                    Minecraft client = Minecraft.getInstance();
                    var repository = client.getResourcePackRepository();
                    repository.reload();
                    ctx.getSource().sendFeedback(Component.literal("Available resource packs: " + String.join(", ", repository.getAvailableIds())));
                    ctx.getSource().sendFeedback(Component.literal("Enabled resource packs: " + String.join(", ", repository.getSelectedIds())));
                    return 1;
                }))
                .then(ClientCommands.literal("pack")
                    .then(ClientCommands.argument("id", StringArgumentType.greedyString()).executes(ctx -> {
                        if (!NovaClient.isEnabled("pack-switcher")) {
                            ctx.getSource().sendFeedback(Component.literal("Enable Pack Switcher in the Nova menu first."));
                            return 0;
                        }
                        Minecraft client = Minecraft.getInstance();
                        var repository = client.getResourcePackRepository();
                        repository.reload();
                        String id = StringArgumentType.getString(ctx, "id").trim();
                        if (!repository.isAvailable(id)) {
                            ctx.getSource().sendFeedback(Component.literal("Nova: resource pack not found. Use /nova packs."));
                            return 0;
                        }
                        boolean changed = repository.getSelectedIds().contains(id)
                                ? repository.removePack(id) : repository.addPack(id);
                        if (changed) {
                            client.options.resourcePacks.clear();
                            client.options.resourcePacks.addAll(repository.getSelectedIds());
                            client.options.save();
                            client.reloadResourcePacks();
                            ctx.getSource().sendFeedback(Component.literal("Nova: toggled resource pack " + id));
                        } else ctx.getSource().sendFeedback(Component.literal("Nova: could not change this resource pack."));
                        return 1;
                    })))
                .then(ClientCommands.literal("commands").executes(ctx -> {
                    sendCommands(ctx.getSource());
                    return 1;
                }))
                .then(ClientCommands.literal("finditem")
                    .then(ClientCommands.argument("query", StringArgumentType.greedyString()).executes(ctx -> {
                        searchInventory(ctx.getSource(), StringArgumentType.getString(ctx, "query"));
                        return 1;
                    })))
                .then(ClientCommands.literal("calc")
                    .then(ClientCommands.argument("expression", StringArgumentType.greedyString()).executes(ctx -> {
                        String expression = StringArgumentType.getString(ctx, "expression");
                        try {
                            double value = NovaCalculator.evaluate(expression);
                            ctx.getSource().sendFeedback(Component.literal(expression + " = " + value));
                        } catch (IllegalArgumentException ex) {
                            ctx.getSource().sendFeedback(Component.literal("Nova calculator: " + ex.getMessage()));
                        }
                        return 1;
                    })))
                .then(ClientCommands.literal("note")
                    .then(ClientCommands.literal("add")
                        .then(ClientCommands.argument("text", StringArgumentType.greedyString()).executes(ctx -> {
                            String note = StringArgumentType.getString(ctx, "text").trim();
                            if (!note.isEmpty()) { NovaClient.CONFIG.notes.add(note); NovaClient.CONFIG.save(); }
                            ctx.getSource().sendFeedback(Component.literal("Nova: note saved."));
                            return 1;
                        })))
                    .then(ClientCommands.literal("list").executes(ctx -> {
                        if (NovaClient.CONFIG.notes.isEmpty()) ctx.getSource().sendFeedback(Component.literal("Nova: no saved notes."));
                        for (int i = 0; i < NovaClient.CONFIG.notes.size(); i++) ctx.getSource().sendFeedback(Component.literal((i + 1) + ". " + NovaClient.CONFIG.notes.get(i)));
                        return 1;
                    }))
                    .then(ClientCommands.literal("clear").executes(ctx -> {
                        NovaClient.CONFIG.notes.clear(); NovaClient.CONFIG.save();
                        ctx.getSource().sendFeedback(Component.literal("Nova: notes cleared."));
                        return 1;
                    })))
                .then(ClientCommands.literal("history").executes(ctx -> {
                    sendHistory(ctx.getSource(), "");
                    return 1;
                }))
                .then(ClientCommands.literal("search")
                    .then(ClientCommands.argument("query", StringArgumentType.greedyString()).executes(ctx -> {
                        sendHistory(ctx.getSource(), StringArgumentType.getString(ctx, "query"));
                        return 1;
                    })))
                .then(ClientCommands.literal("filter")
                    .then(ClientCommands.literal("add")
                        .then(ClientCommands.argument("phrase", StringArgumentType.greedyString()).executes(ctx -> {
                            String phrase = StringArgumentType.getString(ctx, "phrase").trim();
                            if (!phrase.isEmpty() && !NovaClient.CONFIG.chatFilters.contains(phrase.toLowerCase(Locale.ROOT))) {
                                NovaClient.CONFIG.chatFilters.add(phrase.toLowerCase(Locale.ROOT));
                                NovaClient.CONFIG.save();
                            }
                            ctx.getSource().sendFeedback(Component.literal("Nova: chat filter added: " + phrase));
                            return 1;
                        })))
                    .then(ClientCommands.literal("remove")
                        .then(ClientCommands.argument("phrase", StringArgumentType.greedyString()).executes(ctx -> {
                            String phrase = StringArgumentType.getString(ctx, "phrase").trim().toLowerCase(Locale.ROOT);
                            NovaClient.CONFIG.chatFilters.remove(phrase);
                            NovaClient.CONFIG.save();
                            ctx.getSource().sendFeedback(Component.literal("Nova: chat filter removed: " + phrase));
                            return 1;
                        })))
                    .then(ClientCommands.literal("list").executes(ctx -> {
                        ctx.getSource().sendFeedback(Component.literal("Nova filters: " + String.join(", ", NovaClient.CONFIG.chatFilters)));
                        return 1;
                    })))
                .then(ClientCommands.literal("shortcut")
                    .then(ClientCommands.literal("add")
                        .then(ClientCommands.argument("trigger", StringArgumentType.word())
                            .then(ClientCommands.argument("replacement", StringArgumentType.greedyString()).executes(ctx -> {
                                String trigger = StringArgumentType.getString(ctx, "trigger");
                                String replacement = StringArgumentType.getString(ctx, "replacement");
                                NovaClient.CONFIG.chatShortcuts.put(trigger, replacement);
                                NovaClient.CONFIG.save();
                                ctx.getSource().sendFeedback(Component.literal("Nova: shortcut '" + trigger + "' saved."));
                                return 1;
                            }))))
                    .then(ClientCommands.literal("remove")
                        .then(ClientCommands.argument("trigger", StringArgumentType.word()).executes(ctx -> {
                            String trigger = StringArgumentType.getString(ctx, "trigger");
                            NovaClient.CONFIG.chatShortcuts.remove(trigger);
                            NovaClient.CONFIG.save();
                            ctx.getSource().sendFeedback(Component.literal("Nova: shortcut '" + trigger + "' removed."));
                            return 1;
                        })))
                    .then(ClientCommands.literal("list").executes(ctx -> {
                        ctx.getSource().sendFeedback(Component.literal("Nova shortcuts: " + NovaClient.CONFIG.chatShortcuts.keySet()));
                        return 1;
                    })))
            )
        );
    }

    private static void recordCommand(String command) {
        if (command == null || command.startsWith("nova")) return;
        synchronized (COMMAND_HISTORY) {
            COMMAND_HISTORY.addLast(command);
            while (COMMAND_HISTORY.size() > 80) COMMAND_HISTORY.removeFirst();
        }
    }

    private static void sendCommands(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        List<String> commands = new ArrayList<>();
        synchronized (COMMAND_HISTORY) { commands.addAll(COMMAND_HISTORY); }
        source.sendFeedback(Component.literal("---- Recent commands ----"));
        int start = Math.max(0, commands.size() - 20);
        for (int i = start; i < commands.size(); i++) source.sendFeedback(Component.literal("/" + commands.get(i)));
        if (commands.isEmpty()) source.sendFeedback(Component.literal("No commands recorded this session."));
    }

    private static void searchInventory(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String query) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) { source.sendFeedback(Component.literal("Nova: inventory search requires a world.")); return; }
        String needle = query.toLowerCase(Locale.ROOT);
        int total = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (!stack.isEmpty() && stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(needle)) {
                total += stack.getCount();
                source.sendFeedback(Component.literal(stack.getHoverName().getString() + " x" + stack.getCount()));
            }
        }
        ItemStack offhand = client.player.getInventory().getItem(Inventory.SLOT_OFFHAND);
        if (!offhand.isEmpty() && offhand.getHoverName().getString().toLowerCase(Locale.ROOT).contains(needle)) {
            total += offhand.getCount();
            source.sendFeedback(Component.literal("Offhand: " + offhand.getHoverName().getString() + " x" + offhand.getCount()));
        }
        source.sendFeedback(Component.literal("Nova: " + total + " matching item(s)."));
    }

    private static boolean allowIncoming(Component component, PlayerChatMessage signed,
                                         GameProfile sender, ChatType.Bound chatType, Instant timestamp) {
        String text = component.getString();
        String name = sender == null ? "Server" : sender.name();
        ChatEntry entry = new ChatEntry(Instant.now(), name, text);
        synchronized (HISTORY) {
            HISTORY.addLast(entry);
            while (HISTORY.size() > MAX_HISTORY) HISTORY.removeFirst();
        }

        String lower = text.toLowerCase(Locale.ROOT);
        if (isWhisper(lower)) {
            synchronized (WHISPERS) {
                WHISPERS.addLast(entry);
                while (WHISPERS.size() > 40) WHISPERS.removeFirst();
            }
        }

        Minecraft client = Minecraft.getInstance();
        String ownName = client.player == null ? "" : client.player.getGameProfile().name();
        if (NovaClient.isEnabled("chat-sounds")) NovaAudioModules.playChatSound();
        if (!ownName.isBlank() && lower.contains(ownName.toLowerCase(Locale.ROOT))) {
            lastMention = name + ": " + text;
            mentionExpiresAt = System.currentTimeMillis() + 6_000L;
            if (NovaClient.isEnabled("mention-sound")) NovaAudioModules.playMentionSound();
        }

        if (NovaClient.isEnabled("message-filters")) {
            for (String filter : NovaClient.CONFIG.chatFilters) {
                if (filter != null && !filter.isBlank() && lower.contains(filter.toLowerCase(Locale.ROOT))) return false;
            }
        }
        return true;
    }

    private static boolean isWhisper(String text) {
        return text.contains("whispers to you") || text.contains("whispers:") ||
               text.contains("from ") && text.contains(" to you") ||
               text.startsWith("[dm]") || text.startsWith("[whisper]");
    }

    private static String modifyOutgoing(String message) {
        if (!NovaClient.isEnabled("chat-shortcuts")) return message;
        int split = message.indexOf(' ');
        String trigger = split < 0 ? message : message.substring(0, split);
        String replacement = NovaClient.CONFIG.chatShortcuts.get(trigger);
        if (replacement == null) return message;
        return replacement + (split < 0 ? "" : message.substring(split));
    }

    private static void sendHistory(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source,
                                    String query) {
        List<ChatEntry> matches = new ArrayList<>();
        String needle = query == null ? "" : query.toLowerCase(Locale.ROOT);
        synchronized (HISTORY) {
            for (ChatEntry entry : HISTORY) {
                if (needle.isEmpty() || entry.text.toLowerCase(Locale.ROOT).contains(needle)
                        || entry.sender.toLowerCase(Locale.ROOT).contains(needle)) matches.add(entry);
            }
        }
        source.sendFeedback(Component.literal("---- Nova chat " + (needle.isEmpty() ? "history" : "search: " + query) + " ----"));
        int start = Math.max(0, matches.size() - 20);
        for (int i = start; i < matches.size(); i++) {
            ChatEntry e = matches.get(i);
            source.sendFeedback(Component.literal("[" + TIME.withZone(ZoneId.systemDefault()).format(e.time) + "] " + e.sender + ": " + e.text));
        }
        if (matches.isEmpty()) source.sendFeedback(Component.literal("No matching messages in the local history."));
    }

    public static List<String> hudLines(Minecraft client) {
        List<String> lines = new ArrayList<>();
        if (NovaClient.isEnabled("chat-history") || NovaClient.isEnabled("chat-tools") || NovaClient.isEnabled("auto-scroll")) {
            List<ChatEntry> recent = new ArrayList<>();
            synchronized (HISTORY) { recent.addAll(HISTORY); }
            int count = NovaClient.isEnabled("chat-history") || NovaClient.isEnabled("auto-scroll") ? 5 : 3;
            int start = Math.max(0, recent.size() - count);
            for (int i = start; i < recent.size(); i++) {
                ChatEntry e = recent.get(i);
                String prefix = NovaClient.isEnabled("chat-tools") ? "[" + TIME.withZone(ZoneId.systemDefault()).format(e.time) + "] " : "";
                lines.add("Chat  " + prefix + e.sender + ": " + e.text);
            }
        }
        if (NovaClient.isEnabled("whisper-tab")) {
            List<ChatEntry> recent = new ArrayList<>();
            synchronized (WHISPERS) { recent.addAll(WHISPERS); }
            int start = Math.max(0, recent.size() - 3);
            for (int i = start; i < recent.size(); i++) {
                ChatEntry e = recent.get(i);
                lines.add("DM  " + e.sender + ": " + e.text);
            }
        }
        if (NovaClient.isEnabled("name-highlights") && mentionExpiresAt > System.currentTimeMillis()) {
            lines.add("Mention  " + lastMention);
        }
        if (NovaClient.isEnabled("mention-alerts") && mentionExpiresAt > System.currentTimeMillis()) {
            lines.add("You were mentioned");
        }
        return lines;
    }

    private record ChatEntry(Instant time, String sender, String text) {}
}
