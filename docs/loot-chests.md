# Loot chests

## The one new thing to look at

The clasp on the front. A loot chest wears a gold one until you have emptied it, so it can be picked out from the chests around it before anybody opens it.

What vanilla can no longer tell you, once loot is per player, is that **you** have nothing left in this one. So a chest you have emptied wears a darkened clasp instead. Nothing hovers, nothing glows; the clasp just reads as spent from across a room.

At Christmas, on the days the game wraps its own chests, December 24 to 26, a loot chest is wrapped too, and the clasp stays: gold on a dark plate until you have emptied it, darkened after. The date is the server's.

## What counts as a loot chest

A chest or barrel that still carries an unrolled loot table, which is how the game ships every naturally generated one.

**Not a pot or a dispenser.** The game puts loot in those too, in a trial chamber's corridors and a jungle temple's traps, but there is nothing to open a copy of. They work as they always did: break the pot and its loot falls out, with anything you put in it, and a trap has its arrows to fire.

**A chest minecart too.** The one in a mineshaft is the same promise in a different shape, and arriving second at one is the same disappointment. From the outside it behaves exactly like the chest in the ground.

A chest you have been keeping wheat in is not a loot chest and never becomes one. Neither is a double chest with a table on only one half, which is a shape this mod does not claim to understand: both fall through to vanilla, untouched, and whatever you keep in either half is saved, and falls out when you take your half away. Refusing the cases it is unsure of is the whole safety story, because the worst thing it could do is stand between you and an ordinary chest.

## Details worth knowing

- **A chest is the same chest wherever it goes.** Your copy is filed under the chest itself, not the spot it stands on, so a loot chest carried aboard a [Big Boats](https://github.com/fatlard1993/big-boats) ship, a captured pirate ship's hold for one, does not roll again at every mooring.
- **Your roll is stable.** It is seeded from the chest's own seed, your UUID, and the position. Reopening a chest you have not taken from shows the same contents.
- **Two players get different loot.** Same chest, different rolls, because identical chests read as fake.
- **You can take, not put.** A copy that accepted items would be a private chest at every dungeon in the world. Taking is all these are for.
- **Half-emptied chests persist.** Leave three things behind, come back next week, they are still there. Yours.
- **Double chests behave.** Two copies joined into one 54-slot menu, in the same order vanilla uses, so it does not matter which half you clicked.
- **Only an op can break one.** Breaking a loot chest used to roll its table once, onto the ground, for whoever swung first, and take everyone else's copy with it. So anyone else gets told no, explosions leave loot chests standing, and a chest minecart with loot aboard takes no harm but an op's.
- **Breaking the chest ends it.** When an op does, every player's copy of that position is dropped, so nothing outlives the block or attaches itself to whatever is built there next.
- **You cannot walk away and keep looting.** The copy closes at the same range a real chest would.

### Hoppers, golems and comparators

Nothing but a player's hand gets at the loot. A hopper, hopper minecart, dropper or crafter finds no container at a loot chest, so it neither pulls from it nor pushes into it, a copper golem passes it by, and a comparator reads it as empty. Either half of a double chest hides both.
