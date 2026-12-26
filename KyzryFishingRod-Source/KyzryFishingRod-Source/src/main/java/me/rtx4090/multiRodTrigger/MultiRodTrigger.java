package me.rtx4090.multiRodTrigger;

import me.rtx4090.multiRodTrigger.listener.PlayerTeleportListener;
import me.rtx4090.multiRodTrigger.listener.PlayerUseRodListener;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Rebuilt from the behavior of the supplied MultiRodTrigger 2.0.1 JAR.
 */
public final class MultiRodTrigger extends JavaPlugin {
    private static MultiRodTrigger plugin;

    @Override
    public void onEnable() {
        plugin = this;
        Bukkit.getPluginManager().registerEvents(new PlayerUseRodListener(), this);
        Bukkit.getPluginManager().registerEvents(new PlayerTeleportListener(), this);
        getLogger().info("MultiRodTrigger has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("MultiRodTrigger has been disabled.");
        if (plugin == this) {
            plugin = null;
        }
    }

    public static MultiRodTrigger getPlugin() {
        return plugin;
    }
}
