package me.rtx4090.multiRodTrigger.listener;

import me.rtx4090.multiRodTrigger.MultiRodTrigger;
import me.rtx4090.multiRodTrigger.data.HookInfo;
import me.rtx4090.multiRodTrigger.data.HookInfoType;
import me.rtx4090.multiRodTrigger.data.Key;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Preserves the original plugin behavior: when a player teleports while
 * fishing with a rod in either hand, a tiny invisible persistent marker is
 * placed at the bobber location and its identity is written onto that rod.
 */
public final class PlayerTeleportListener implements Listener {

    @EventHandler
    public void onWorldChange(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        ItemStack rod = getRod(player);
        if (rod == null) {
            return;
        }

        FishHook fishHook = player.getFishHook();
        if (fishHook == null || !fishHook.isValid()) {
            return;
        }

        int initialAge = fishHook.getTicksLived();
        Bukkit.getScheduler().runTaskLater(MultiRodTrigger.getPlugin(), () -> {
            if (!fishHook.isValid() || fishHook.isDead()) {
                return;
            }
            if (fishHook.getTicksLived() - initialAge > 1) {
                return;
            }

            AreaEffectCloud marker = fishHook.getWorld().spawn(
                    fishHook.getLocation(), AreaEffectCloud.class, cloud -> {
                        cloud.setParticle(Particle.BLOCK, Material.AIR.createBlockData());
                        cloud.setRadius(0.125F);
                        cloud.setRadiusPerTick(0.0F);
                        cloud.setInvulnerable(true);
                        cloud.setSilent(true);
                        cloud.setPersistent(true);
                        cloud.setNoPhysics(true);
                    }
            );

            fishHook.remove();

            ItemMeta meta = rod.getItemMeta();
            if (meta == null) {
                marker.remove();
                return;
            }

            HookInfo info = new HookInfo(
                    marker.getUniqueId(),
                    marker.getWorld().getUID(),
                    marker.getChunk().getX(),
                    marker.getChunk().getZ()
            );
            meta.getPersistentDataContainer().set(Key.BOUND_INFO, HookInfoType.INSTANCE, info);
            rod.setItemMeta(meta);
        }, 3L);
    }

    private ItemStack getRod(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() == Material.FISHING_ROD) {
            return mainHand;
        }

        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand.getType() == Material.FISHING_ROD) {
            return offHand;
        }
        return null;
    }
}
