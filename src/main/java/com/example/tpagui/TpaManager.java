package com.example.tpagui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TpaManager {

    private record Request(UUID from, UUID to, long expiresAt) {
    }

    private final Main plugin;
    private final Map<UUID, Request> requests = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public TpaManager(Main plugin) {
        this.plugin = plugin;
    }

    private void msg(Player player, String text, NamedTextColor color) {
        player.sendMessage(Component.text(text, color));
    }

    public void send(Player from, Player to) {
        if (from.getUniqueId().equals(to.getUniqueId())) {
            msg(from, "You cannot teleport to yourself.", NamedTextColor.RED);
            return;
        }

        long now = System.currentTimeMillis();
        long cooldownMs = plugin.getConfig().getLong("cooldown-seconds", 10) * 1000L;
        Long last = cooldowns.get(from.getUniqueId());
        if (last != null && now - last < cooldownMs) {
            long left = (cooldownMs - (now - last) + 999L) / 1000L;
            msg(from, "Please wait " + left + " second(s) before sending another request.", NamedTextColor.RED);
            return;
        }
        cooldowns.put(from.getUniqueId(), now);

        long timeoutMs = plugin.getConfig().getLong("timeout-seconds", 60) * 1000L;
        requests.put(to.getUniqueId(), new Request(from.getUniqueId(), to.getUniqueId(), now + timeoutMs));

        msg(from, "Teleport request sent to " + to.getName() + ".", NamedTextColor.GREEN);

        Component accept = Component.text("[ACCEPT]", NamedTextColor.GREEN)
                .decorate(TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpaccept"));
        Component deny = Component.text("[DENY]", NamedTextColor.RED)
                .decorate(TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpdeny"));

        to.sendMessage(Component.text(from.getName() + " wants to teleport to you. ", NamedTextColor.YELLOW)
                .append(accept)
                .append(Component.text(" "))
                .append(deny));
    }

    private Request takeValid(Player target) {
        Request request = requests.remove(target.getUniqueId());
        if (request == null) {
            msg(target, "You have no pending teleport request.", NamedTextColor.RED);
            return null;
        }
        if (System.currentTimeMillis() > request.expiresAt()) {
            msg(target, "That teleport request has expired.", NamedTextColor.RED);
            return null;
        }
        return request;
    }

    public void accept(Player target) {
        Request request = takeValid(target);
        if (request == null) {
            return;
        }
        Player from = Bukkit.getPlayer(request.from());
        if (from == null) {
            msg(target, "That player is no longer online.", NamedTextColor.RED);
            return;
        }
        from.teleport(target.getLocation());
        msg(from, "Teleported to " + target.getName() + ".", NamedTextColor.GREEN);
        msg(target, "You accepted the request from " + from.getName() + ".", NamedTextColor.GREEN);
    }

    public void deny(Player target) {
        Request request = takeValid(target);
        if (request == null) {
            return;
        }
        msg(target, "Request denied.", NamedTextColor.YELLOW);
        Player from = Bukkit.getPlayer(request.from());
        if (from != null) {
            msg(from, target.getName() + " denied your teleport request.", NamedTextColor.RED);
        }
    }

    public void forget(UUID id) {
        requests.remove(id);
        requests.values().removeIf(r -> r.from().equals(id));
        cooldowns.remove(id);
    }
    }
