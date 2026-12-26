# KyzryFishingRod 2.0.2

A reimplementation of the behavior observed in `MultiRodTrigger-Beta-2.0.1-SNAPSHOT.jar`.
It does not add orbital cannons, custom rod recipes, player-owned abilities, commands, or extra gameplay systems.

## Observed behavior reproduced

- When a player teleports while holding a fishing rod (main hand or off hand) and has an active fishing bobber, the plugin waits three ticks.
- If the bobber is still within the original timing window, it creates an invisible, persistent `AreaEffectCloud` marker at the bobber location and removes the bobber.
- The marker UUID, world UUID, and chunk coordinates are stored in that individual rod's `PersistentDataContainer`.
- Right-clicking that bound rod loads the marker's chunk, removes the marker entity if found, clears the rod's binding, and cancels the interaction.
- Because the binding is stored on the item, it travels with the rod when the item is traded, dropped, or stolen. Different rods can hold different bindings.

## Build

The project targets Java 21 bytecode and Paper API 1.21.11, matching the API declared inside the supplied JAR. Java 25 servers can run Java 21 bytecode. The exact Paper 26.3 runtime still needs an in-game test; no claim of guaranteed 26.3 compatibility is made.

This cleaned project contains only the KyzryFishingRod plugin entry point. The accidental legacy MultiRodTrigger entry point has been removed so the same listeners are not registered twice from one JAR.

Run `mvn clean package`. The output is `target/KyzryFishingRod-2.0.2.jar`.

## Important note

This is a source reimplementation based on inspection of the supplied compiled JAR, not the original author's `.java` source. The supplied JAR's embedded debug files mention older `Beta-1.0.1` behavior; this project follows the actual class files in the supplied `Beta-2.0.1` JAR.
