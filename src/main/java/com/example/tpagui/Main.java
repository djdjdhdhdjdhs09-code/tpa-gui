package com.example.tpagui;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private TpaManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.manager = new TpaManager(this);

        TpaCommand executor = new TpaCommand(this);
        String[] names = {"tpa", "tpaccept", "tpdeny"};
        for (String name : names) {
            PluginCommand cmd = getCommand(name);
            if (cmd == null) {
                getLogger().warning("Command not found in plugin.yml: " + name);
                continue;
            }
            cmd.setExecutor(executor);
        }

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
    }

    public TpaManager getManager() {
        return manager;
    }
}
