package me.rtx4090.multiRodTrigger.listener;

import me.rtx4090.multiRodTrigger.data.HookInfo;
import me.rtx4090.multiRodTrigger.data.HookInfoType;
import me.rtx4090.multiRodTrigger.data.Key;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;

/** Removes the marker bound to the exact rod used for a right-click. */
public final class PlayerUseRodListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack rod = event.getItem();
        if (rod == null || rod.getType() != Material.FISHING_ROD) {
            return;
        }

        ItemMeta meta = rod.getItemMeta();
        if (meta == null) {
            return;
        }

        PersistentDataContainer data = meta.getPersistentDataContainer();
        if (!data.has(Key.BOUND_INFO)) {
            return;
        }

        HookInfo info = data.get(Key.BOUND_INFO, HookInfoType.INSTANCE);
        data.remove(Key.BOUND_INFO);

        // Match the original JAR's small durability adjustment, without
        // allowing a negative damage value.
        if (meta instanceof Damageable damageable && damageable.getDamage() > 0) {
            damageable.setDamage(damageable.getDamage() - 1);
        }
        rod.setItemMeta(meta);

        if (info == null) {
            return;
        }

        World world = Bukkit.getWorld(info.worldID());
        if (world == null) {
            return;
        }

        world.loadChunk(info.chunkX(), info.chunkZ());
        Entity marker = Bukkit.getEntity(info.hookID());
        if (marker == null || !marker.isValid()) {
            return;
        }

        marker.remove();
        event.setCancelled(true);
    }
}
