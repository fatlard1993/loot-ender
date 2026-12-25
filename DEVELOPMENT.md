# Loot Ender - Development Guide

For what the mod is and how it plays, see [README.md](README.md).

## Installation

Install server-side alongside its declared dependencies (see `fabric.mod.json`); connecting clients need Pandorical, for the lockpick item, the clasps and the lock screen, and no Loot Ender jar. Version targets live in `gradle.properties` (Minecraft, loader, Fabric API) and `fabric.mod.json` (Java).

## Key Files

| File | Responsibility |
|------|---------------|
| `Main.java` | Entry point; registration, join sync, chunk-load marks and block-break cleanup |
| `LootOpening.java` | Decides whether a container is ours, and opens the right copy |
| `LootKey.java` | The identity a loot chest's copies are filed under, saved on its block entity so it travels with the block |
| `LootVault.java` | Everyone's copies, the per-player roll, and persistence |
| `PlayerLootContainer.java` | One copy; lid delegation, reach, and the spent mark |
| `LootMarks.java` | The gold and darkened clasps, and the plain, painted or wrapped chest behind them, via Pandorical |
| `LootIndex.java` | Which loot chests exist, noticed as their chunks load, so they can be marked before anyone opens them |
| `LootLid.java` | Opens and shuts the real block's lid for players holding their own copy |
| `LootGuard.java` | Loot chests and loot minecarts stand until an op breaks them |
| `LootTips.java` | The Block Tip lines, when it is installed |
| `TakeOnly.java` | Marks a container as take-only; both copy shapes carry it |
| `LootDoubleContainer.java` | The two halves of a double chest, joined and recognisable |
| `LootContainerOpenMixin.java` | Opens the player's copy, on the block's own use method |
| `LootVehicleOpenMixin.java` | The same, for a chest minecart, which is an entity and unpacks differently |
| `integration/ChestUtilsScreen.java` | Showing a copy through Chest Utils, when it is installed |
| `integration/ChestUtilsPaint.java` | Reading a chest's paint and pattern from Chest Utils, and drawing loot chests in its place |
| `LootUnpackMixin.java` | Never rolls a loot table into the chest itself, whatever reads it |
| `LootVehicleUnpackMixin.java` | The same, for a chest minecart |
| `LootHopperMixin.java` | Hoppers, hopper minecarts and droppers find no container at a loot chest |
| `LootSlotMixin.java` | Refuses to let anything be put into a copy |
| `LootExplosionMixin.java` | Takes loot chests out of a blast |
| `LootVehicleGuardMixin.java` | Refuses damage to a chest minecart with loot aboard, unless an op's |
| `LootEnderConfig.java` | The settings file, read at startup, and its page in the mods menu |
| `Awards.java` | The advancement for picking a masterwork lock, granted from code |
| `LootEnderItems.java` | The lockpick, registered whatever the config says |
| `lock/LockTier.java` | How good a chest's lock is, and whether it has one |
| `lock/Lockpicking.java` | The lock between a player and their copy: probe, turn, snap |
| `lock/LockScreen.java` | The lock, drawn, through Pandorical's screens |
| `lock/LockAttempt.java` | One lock, part way picked |
| `lock/LockDifficulty.java` | Easiest to hard: the server's, or an op's choice for one player |
| `lock/LockCommands.java` | `/lockpicking difficulty` |
| `lock/LockVault.java` | Which chests each player has already picked |
| `lock/LockpickLoot.java` | Where picks come from: chests, the dead, a nugget |
| `lock/PlayerLocks.java` | Whether somebody else's claim on a chest may be picked |
| `lock/LastSeen.java` | How long ago a player was last on this server |
| `integration/ChestUtilsLocks.java` | Reading chest-utils' player locks, when it is installed |

## Pictures

`./gradlew runClientGameTest -Ppictures` under `xvfb-run -a -s "-screen 0 2048x1152x24"`. The game tests load Chest Utils beside this mod (`build.gradle` resolves its jar by `mod_version`), so `mc-build chest-utils` first.

| Shot | Test | Crop |
|---|---|---|
| `take-only` | `TakeOnlyShowcase` | none: `Pictures.shootScreen` trims it to the panel; then `mc-shots screenshots/take-only.png`, which kept it a 39 KB PNG |

`loot-chests` and `lock` come from `Showcase`, which predates the kit and leaves its frames in the run folder.

## Chest textures

`generate_chest_textures.py` draws every chest from vanilla's art and Chest Utils' painted chests in `../chest-utils`. Run it again whenever those change.

## Building

Loot Ender builds against Pandorical's live source, not a published artifact: `settings.gradle` includes `../pandorical`. Check both out side by side or the build fails before it starts.

```bash
./gradlew build
```

The built jar will be in `build/libs/`.
