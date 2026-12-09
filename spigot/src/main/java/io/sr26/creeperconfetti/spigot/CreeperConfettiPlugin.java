package io.sr26.creeperconfetti.spigot;

import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main Spigot/Paper plugin entrypoint for Creeper Confetti.
 */
public class CreeperConfettiPlugin extends JavaPlugin {
    private SpigotConfig pluginConfig;
    private NamespacedKey confettiFireworkKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.pluginConfig = new SpigotConfig(getConfig(), getLogger());
        this.confettiFireworkKey = new NamespacedKey(this, "confetti_firework");

        getServer().getPluginManager().registerEvents(new ConfettiListener(this), this);

        PluginCommand command = getCommand("creeperconfetti");
        if (command != null) {
            CreeperConfettiCommand executor = new CreeperConfettiCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    public SpigotConfig getPluginConfig() {
        return pluginConfig;
    }

    public NamespacedKey getConfettiFireworkKey() {
        return confettiFireworkKey;
    }

    public void reloadPluginConfig() {
        reloadConfig();
        this.pluginConfig = new SpigotConfig(getConfig(), getLogger());
    }
}
