package fr.kyzry.fishingrod;

import fr.kyzry.fishingrod.listener.PlayerTeleportListener;
import fr.kyzry.fishingrod.listener.PlayerUseRodListener;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * KyzryFishingRod: faithful reimplementation of the behavior visible in
 * MultiRodTrigger-Beta-2.0.1-SNAPSHOT.jar.
 */
public final class KyzryFishingRod extends JavaPlugin {
    private static KyzryFishingRod instance;

    @Override
    public void onEnable() {
        instance = this;
        Bukkit.getPluginManager().registerEvents(new PlayerUseRodListener(), this);
        Bukkit.getPluginManager().registerEvents(new PlayerTeleportListener(), this);
        getLogger().info("KyzryFishingRod has been enabled.");
    }

    public static KyzryFishingRod getInstance() {
        return instance;
    }
}
