package fr.kyzry.fishingrod.listener;

import fr.kyzry.fishingrod.KyzryFishingRod;
import fr.kyzry.fishingrod.data.HookInfo;
import fr.kyzry.fishingrod.data.HookInfoType;
import fr.kyzry.fishingrod.data.Keys;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Captures the active fishing bobber when its player teleports, then binds
 * a persistent invisible marker to the fishing rod that was being held. */
public final class PlayerTeleportListener implements Listener {
    private final List<EquipmentSlot> hands = List.of(EquipmentSlot.HAND, EquipmentSlot.OFF_HAND);

    @EventHandler
    public void onWorldChange(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        ItemStack rod = getRod(player);
        if (rod == null) {
            return;
        }

        FishHook fishHook = player.getFishHook();
        if (fishHook == null) {
            return;
        }

        int initialTicksLived = fishHook.getTicksLived();
        Bukkit.getScheduler().runTaskLater(KyzryFishingRod.getInstance(), () -> {
            // Match the original timing check: abort if the hook aged by more than one tick.
            if (!fishHook.isValid() || fishHook.getTicksLived() - initialTicksLived > 1) {
                return;
            }

            AreaEffectCloud marker = fishHook.getWorld().spawn(
                    fishHook.getLocation(), AreaEffectCloud.class, cloud -> {
                        BlockData air = Material.AIR.createBlockData();
                        cloud.setParticle(Particle.BLOCK, air);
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
            meta.getPersistentDataContainer().set(Keys.BOUND_INFO, HookInfoType.INSTANCE, info);
            rod.setItemMeta(meta);
        }, 3L);
    }

    private ItemStack getRod(Player player) {
        for (EquipmentSlot hand : hands) {
            ItemStack item = player.getInventory().getItem(hand);
            if (item != null && item.getType() == Material.FISHING_ROD) {
                return item;
            }
        }
        return null;
    }
}
