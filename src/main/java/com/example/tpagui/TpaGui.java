package com.example.tpagui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TpaGui {

    public static final int SLOT_PREV = 45;
    public static final int SLOT_CLOSE = 49;
    public static final int SLOT_NEXT = 53;
    private static final int PER_PAGE = 45;

    public static final class Holder implements InventoryHolder {
        private final int page;
        private final int pages;
        private final Map<Integer, UUID> targets = new HashMap<>();
        private Inventory inventory;

        private Holder(int page, int pages) {
            this.page = page;
            this.pages = pages;
        }

        public int getPage() {
            return page;
        }

        public int getPages() {
            return pages;
        }

        public UUID getTarget(int slot) {
            return targets.get(slot);
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private TpaGui() {
    }

    private static Component name(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    private static ItemStack button(Material material, String text, NamedTextColor color) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name(text, color));
        item.setItemMeta(meta);
        return item;
    }

    public static void open(Main plugin, Player viewer, int requestedPage) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(p -> p.getUniqueId().equals(viewer.getUniqueId()));
        players.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));

        int pages = Math.max(1, (players.size() + PER_PAGE - 1) / PER_PAGE);
        int page = Math.max(0, Math.min(requestedPage, pages - 1));

        Holder holder = new Holder(page, pages);
        String title = plugin.getConfig().getString("gui-title", "Teleport Request");
        Inventory inventory = Bukkit.createInventory(holder, 54,
                Component.text(title + " (" + (page + 1) + "/" + pages + ")"));
        holder.inventory = inventory;

        int start = page * PER_PAGE;
        int end = Math.min(players.size(), start + PER_PAGE);
        for (int i = start; i < end; i++) {
            Player target = players.get(i);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(target);
            meta.displayName(name(target.getName(), NamedTextColor.YELLOW));
            meta.lore(List.of(name("Click to send a teleport request", NamedTextColor.GRAY)));
            head.setItemMeta(meta);
            int slot = i - start;
            inventory.setItem(slot, head);
            holder.targets.put(slot, target.getUniqueId());
        }

        if (players.isEmpty()) {
            inventory.setItem(22, button(Material.PAPER, "No other players online", NamedTextColor.RED));
        }
        if (page > 0) {
            inventory.setItem(SLOT_PREV, button(Material.ARROW, "Previous page", NamedTextColor.GREEN));
        }
        if (page < pages - 1) {
            inventory.setItem(SLOT_NEXT, button(Material.ARROW, "Next page", NamedTextColor.GREEN));
        }
        inventory.setItem(SLOT_CLOSE, button(Material.BARRIER, "Close", NamedTextColor.RED));

        viewer.openInventory(inventory);
    }
          }
