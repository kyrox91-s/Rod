package fr.kyzry.fishingrod.listener;

import fr.kyzry.fishingrod.data.HookInfo;
import fr.kyzry.fishingrod.data.HookInfoType;
import fr.kyzry.fishingrod.data.Keys;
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

/** Uses a bound fishing rod to remove its own stored marker entity. */
public final class PlayerUseRodListener implements Listener {
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!action.isRightClick()) {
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
        if (!data.has(Keys.BOUND_INFO, HookInfoType.INSTANCE)) {
            return;
        }

        HookInfo info = data.get(Keys.BOUND_INFO, HookInfoType.INSTANCE);
        if (info == null) {
            return;
        }

        // The original plugin clears the binding and repairs one durability point.
        data.remove(Keys.BOUND_INFO);
        if (meta instanceof Damageable damageable) {
            damageable.setDamage(Math.max(0, damageable.getDamage() - 1));
        }
        rod.setItemMeta(meta);

        World world = Bukkit.getWorld(info.worldId());
        if (world == null) {
            return;
        }
        world.loadChunk(info.chunkX(), info.chunkZ());

        Entity marker = Bukkit.getEntity(info.hookId());
        if (marker == null) {
            return;
        }

        marker.remove();
        event.setCancelled(true);
    }
}
