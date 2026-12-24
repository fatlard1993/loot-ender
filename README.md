# Loot Ender

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/loot-ender"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Structure loot is rolled per player, so nobody arrives second.

![Three loot chests in a stronghold room, each wearing the gold clasp of one nobody has been into](screenshots/loot-chests.jpg)

## What this mod does

The first player to reach a dungeon chest empties it and everyone behind them finds a box of air. That turns exploring together into a race, and a race nobody agreed to enter.

Here, opening a loot chest opens **your** copy of it. The block itself is never unpacked: its loot table stays on it, unrolled, forever. What you take comes out of a copy made the first time you opened it, so the next player still gets a first look, and so does the one after that.

Everything else is vanilla. The chest is the same block, in the same place, with the same lid animation and the same sound. You walk up and open it.

## Good to know

- **A loot chest wears a gold clasp** until you have emptied it, and a darkened clasp once you have.
- **A chest minecart too.** From the outside it behaves exactly like the chest in the ground.
- **You can take, not put.** Taking is all these are for.
- **Only an op can break one.**
- **A loot chest may be locked**, and your copy does not open until you have picked it, by hand, in real time. Lockpicks are crafted from a single iron nugget, dropped by zombies, husks, skeletons and strays, and found in chests.

## Learn more

- [Loot chests](docs/loot-chests.md): the clasp, what counts as a loot chest, the details of your own copy, and why hoppers and comparators find nothing.
- [Locks](docs/locks.md): which chests are locked, the four grades, picking a lock, difficulty, where lockpicks come from, and picking a player's own lock.
- [A loot chest of your own](docs/your-own-loot-chest.md): a worked example, presents under a town's Christmas tree that everybody gets their own copy of.
- [With Chest Utils, Block Tip and PvP Dimensions](docs/other-mods.md): the buttons and the card a loot chest gets with those installed, and lockpicks on another team's chest in an arena.

## For server owners

### Pandorical

Loot Ender goes on the server only, with [Fabric API](https://modrinth.com/mod/fabric-api), and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there**. Players want it on their client too: the lockpick is a new item, and a client without Pandorical has no entry for it. Pandorical also draws the clasps on loot chests, the lock screen and the settings page.

A client without Pandorical gets no locks at all. The lock is drawn through Pandorical's screens, and locking a player out of a chest they have no way to open would be worse than not locking it: those chests open the way they always did. Nor does it see the clasps: it sees ordinary chests everywhere and loses nothing but the reminder.

### Settings

On the Loot Ender page of the Pandorical mods menu, for ops, and in `config/loot-ender.properties`. A change made in the menu takes effect at once and is written back to the file.

- `lockpicking` (Lockpicking): `true`. Off leaves every chest opening the way it always did; lockpicks stop dropping and stop appearing in loot, and any already carried stay put.
- `lock_difficulty` (Lock difficulty): `normal`. See [Difficulty](docs/locks.md#difficulty).
- `common_lock_chance` (Locked chests, percent): `0.35`, 35 in the menu. The chance an ordinary chest is locked; the good tables are locked regardless. 0 leaves them all open.
- `lockpick_drop_chance` (Lockpick drop, percent): `0.05`, 5 in the menu.
- `pick_player_locks` (Pick player locks): `never`. Never, absent or always, as in [Player-locked chests](docs/locks.md#player-locked-chests).
- `player_lock_absent_days` (Absent after, days): `30`. How long "absent" waits.

### Lock difficulty commands

The server's lock difficulty is set on the mods menu page, as `lock_difficulty` in the config file, or with `/lockpicking difficulty server <level>`.

- `/lockpicking difficulty`: anyone. Says what locks are here, and what yours are if an op has set them for you. An op also sees every online player who has their own.
- `/lockpicking difficulty server <level>`: ops only. Sets the server's, for everyone without their own.
- `/lockpicking difficulty player <players> <level>`: ops only. Sets theirs over the server's; `server` in place of the level hands them back. It lands on the next lock they open.

### Mods that do the same job

Lootr gives each player their own loot in a chest too. Each is listed as a conflict in this mod's manifest, so the loader says so at startup.

### Development

Installing, building and the map of the source are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
