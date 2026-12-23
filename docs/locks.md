# Locks

On out of the box. With it on, a loot chest may be locked, and your copy does not open until you have picked it.

**Per player, like everything else here.** Your lock is yours. The first person through does not leave the door open behind them: arriving second costs nothing and earns nothing.

**Not every chest.** The good tables are always locked (strongholds, mansions, end cities, bastions, ancient cities, trial chambers), and so is every other table with a name for being worth the trip, down to dungeons, mineshafts, temples, shipwreck treasure and village smithies, and the vaults under Blocked Oases' oases. The ordinary ones (village houses, shipwreck supplies, anything a mod or datapack added) roll for it, at a chance you can set, 35% out of the box, so a lock stays a sign the chest is worth something rather than a toll on every barrel in a village. Whether a given chest has a lock is decided from the chest itself, so the answer never changes between visits.

**Four grades**, by what the chest is worth: simple, sturdy, intricate, masterwork. A better lock has more notches to search and less room for error, and snaps picks harder.

### Picking one

By hand, in real time. The lock fills the view; the pick sits in its keyhole.

![The lock on a masterwork chest filling the view: the pick in the keyhole, three picks left, and the keys that set and turn it](../screenshots/lock.jpg)

1. **Set the pick.** Move the mouse sideways, or hold A or D, and the pick sweeps round the keyhole. There is no pointer to aim: it is how far the hand moves that counts.
2. **Turn.** Hold space, or the mouse button, and the cylinder turns: a beat to go all the way round, the pick going round with it. It goes as far as the pick's position lets it: all the way on the answer and the lock opens, most of the way beside it, less the further out you are. The pick cannot move while you are turning.
3. **Read where it stopped.** That is the only readout there is, and working the answer out from it is the game.

A pick held against a jam trembles and wears, and worn through, snaps: a couple of seconds of forcing a bad angle on a simple lock, under one on a masterwork, slower the nearer you are (at normal difficulty). Every push scrapes a little off it too, so a lock cannot be probed for free: about seven pushes wear a pick through on a masterwork, some twenty-five on a simple one. The wear shows on a bar in the corner of the lock screen and nowhere else: a pick is not an item you carry about with a bar on it. Let go and the wearing stops where it is, but it does not undo, and a pick more than half worn when you leave the lock is spent, opened or not. Nothing else is ever lost: the lock keeps its answer while you stay at it, so what a snapped pick taught you is still true on the next one. Walk away and it is set afresh, so there is no probing a lock a moment at a time and coming back with the answer for free. Run out of picks and the chest stays shut until you bring more.

The pick's motion is the client's, so it never waits on the server; the answer, the cylinder and the pick's wear are the server's, so they never leave it. On a bad connection the cylinder is late rather than the game wrong.

### Difficulty

Four settings, **easiest**, **easy**, **normal** and **hard**, on top of the lock's own grade. Easier widens the spot that turns the lock and wears picks slower; hard narrows it and wears them faster; easiest also makes the cylinder say more plainly how near the pick is. An op can set one player's over the server's, so a child learning the game and a player who finds it too easy can share a world. `/lockpicking difficulty` says what locks are here, and what yours are if an op has set them for you.

Picking another player's lock is always normal, whatever the picker's setting.

### Lockpicks

Four sources, because one source for the only key in the game is a wall:

- **Crafted** from a single iron nugget, so nobody is ever truly stuck.
- **Dropped** by zombies, husks, skeletons and strays killed by a player, rarely (5% out of the box), and more often with Looting.
- **Found**, one to three at a time in about one chest in seven, in plains and taiga village houses, shipwreck supplies and the bonus chest, which are the ones most likely to be unlocked, and in village smithies. Putting the key inside the locked box is the oldest mistake in the genre.
- **Bought**, three for an emerald, when they are the curio a wandering trader brings, first in his list. With lockpicking off he never brings them.

### Player-locked chests

With [Chest Utils](https://github.com/fatlard1993/chest-utils) installed, a chest can carry a player's own lock. Whether lockpicking may do anything about that is its own setting, and it ships as **never**: a player's lock is a player's lock, and a server that wants otherwise should have said so on purpose.

- **never**: unchanged. Somebody else's locked chest refuses the way it always did.
- **absent**: pickable only once *everybody* the lock lets in, owner and shared alike, has been away for a set time, 30 days out of the box. For reclaiming the base of a player who is not coming back, without touching the chests of one who is. Absence is read from when a player's save file was last written, which is every logout and every autosave, so it knows about players who left long before this feature existed.
- **always**: any player-locked chest can be picked by anyone carrying picks. Locks become a delay rather than a claim. It suits a server that wants theft possible but expensive, and it will surprise anybody who locked a chest expecting otherwise.

A player lock is always a **masterwork** lock, whatever the chest is made of: a claim somebody made deliberately should cost more to break than a dungeon that left one lying around.

Two things a player lock does *not* share with a loot chest's. It is never remembered, so every entry costs picks: a lock beaten once in March should not still be open in December. And it draws a fresh answer each time it is opened rather than keeping one, because it is a standing defence and not a one-off obstacle. Whoever picks it is told whose chest it is before they start.

Picking opens the chest. It does not let anyone break it, and it hands over Chest Utils' plain screen rather than the one carrying the lock controls, so nobody relocks a chest they picked their way into.
