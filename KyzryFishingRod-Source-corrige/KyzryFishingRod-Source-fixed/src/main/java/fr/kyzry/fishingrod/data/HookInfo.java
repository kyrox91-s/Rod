package fr.kyzry.fishingrod.data;

import java.util.UUID;

/** Identifies the persistent marker entity associated with one fishing rod. */
public record HookInfo(UUID hookId, UUID worldId, int chunkX, int chunkZ) {
}
