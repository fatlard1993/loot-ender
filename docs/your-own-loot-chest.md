# A loot chest of your own

An example of a loot chest somebody placed: two presents under a town's Christmas tree, filled with loot made for the day, where everybody who comes by gets their own. It needs nothing but the game's own loot tables. Any chest or barrel with a loot table still on it is a loot chest here, however the table got there.

## The loot

A datapack with one loot table in it, in the world's `datapacks` folder:

```
world/datapacks/christmas-tree/
  pack.mcmeta
  data/christmas_tree/loot_table/chests/gifts.json
```

`pack.mcmeta`, where 129 is the data pack format of Minecraft 26.4:

```json
{"pack": {"description": "The presents under the tree", "min_format": 129, "max_format": 129}}
```

`gifts.json`. Each pool is one present, picked from its entries:

```json
{
  "type": "minecraft:chest",
  "pools": [
    {"rolls": 1, "entries": [
      {"type": "minecraft:item", "name": "minecraft:leather_helmet", "modifier": {
        "type": "minecraft:set_components", "components": {
          "minecraft:custom_name": {"text": "Santa Hat", "italic": false},
          "minecraft:dyed_color": 13111342}}},
      {"type": "minecraft:item", "name": "minecraft:leather_helmet", "modifier": {
        "type": "minecraft:set_components", "components": {
          "minecraft:custom_name": {"text": "Elf Hat", "italic": false},
          "minecraft:dyed_color": 2002490}}}
    ]},
    {"rolls": 1, "entries": [
      {"type": "minecraft:item", "name": "minecraft:music_disc_cat"},
      {"type": "minecraft:item", "name": "minecraft:music_disc_chirp"}
    ]},
    {"rolls": 1, "entries": [
      {"type": "minecraft:item", "name": "minecraft:cookie", "modifier": {
        "type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 4, "max": 8}}}
    ]}
  ]
}
```

`/reload` picks it up, with a pause of a second or two on a server with many mods. Then try the table before any chest has it:

```
/loot give @s loot christmas_tree:chests/gifts
```

Do not skip that. A chest whose table did not load opens empty, and whoever opened it has then had their turn.

## The chest

Put down a chest and leave it empty, then give it the table:

```
/data merge block 100 64 200 {LootTable:"christmas_tree:chests/gifts",LootTableSeed:1L}
```

Use single chests. For a double one, both halves need a table.

**Leaving it unlocked.** A table the mod does not know by name is locked by chance, 35% out of the box, and the chest's place and seed decide it. Open the chest: if the lock screen comes up, leave it and run the command again with another `LootTableSeed`. Setting `common_lock_chance` to 0 unlocks every ordinary chest on the server instead.

**The clasp comes later.** The gold clasp is handed out as a chest's chunk loads, so a chest given its table while somebody is nearby may go without one until the chunk has unloaded and come back, or the server restarts. It works the same meanwhile.

**It does not refill.** Each player gets one copy, and an emptied one stays empty. From then on nobody can put anything in the chest, and only an op can break it.

## Taking it down

Turn the chest back into an ordinary one before removing the datapack, or anybody who has not opened it yet finds it empty:

```
/data remove block 100 64 200 LootTable
```
