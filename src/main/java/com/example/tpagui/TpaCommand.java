package com.example.tpagui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class TpaCommand implements CommandExecutor {

    private final Main plugin;

    public TpaCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        String name = command.getName().toLowerCase(Locale.ROOT);
        switch (name) {
            case "tpa" -> {
                if (args.length == 0) {
                    TpaGui.open(plugin, player, 0);
                } else {
                    Player target = Bukkit.getPlayerExact(args[0]);
                    if (target == null) {
                        player.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                    } else {
                        plugin.getManager().send(player, target);
                    }
                }
            }
            case "tpaccept" -> plugin.getManager().accept(player);
            case "tpdeny" -> plugin.getManager().deny(player);
            default -> {
                return false;
            }
        }
        return true;
    }
}
