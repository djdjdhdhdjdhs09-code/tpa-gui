package com.example.tpagui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public final class GuiListener implements Listener {

    private final Main plugin;

    public GuiListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof TpaGui.Holder holder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }

        int slot = event.getRawSlot();
        int page = holder.getPage();

        if (slot == TpaGui.SLOT_PREV && page > 0) {
            plugin.getServer().getScheduler().runTask(plugin, () -> TpaGui.open(plugin, player, page - 1));
            return;
        }
        if (slot == TpaGui.SLOT_NEXT && page < holder.getPages() - 1) {
            plugin.getServer().getScheduler().runTask(plugin, () -> TpaGui.open(plugin, player, page + 1));
            return;
        }
        if (slot == TpaGui.SLOT_CLOSE) {
            plugin.getServer().getScheduler().runTask(plugin, player::closeInventory);
            return;
        }

        UUID targetId = holder.getTarget(slot);
        if (targetId == null) {
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            Player target = Bukkit.getPlayer(targetId);
            if (target == null) {
                player.sendMessage(Component.text("That player is no longer online.", NamedTextColor.RED));
                return;
            }
            plugin.getManager().send(player, target);
        });
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof TpaGui.Holder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getManager().forget(event.getPlayer().getUniqueId());
    }
              }
