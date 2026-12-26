package me.rtx4090.multiRodTrigger.data;

import java.util.UUID;

/** Data identifying the marker entity associated with one fishing rod. */
public record HookInfo(UUID hookID, UUID worldID, int chunkX, int chunkZ) {
}
