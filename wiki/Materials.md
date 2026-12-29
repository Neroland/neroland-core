# Materials

![Every Core material in each of its forms: shards, gems, ingots, dusts, plates and storage blocks](https://raw.githubusercontent.com/Neroland/neroland-core/main/art/gallery/nerolandcore_gallery_03_material_forms.png)

Neroland Core ships six backbone materials for the Neroland ecosystem. Core
provides the items, blocks, tags and recipes, so every mod shares one set of
materials. Two of them, Ferronickel and Iridium, are smelted from
[ores](Ores.md) that Core owns and Nerospace places in the world.

## The six materials

| Material | Theme | Forms | Storage block |
| --- | --- | --- | --- |
| Nero Alloy | Industrial | nugget, ingot, dust, plate | Block of Nero Alloy |
| Starsteel | Space-era | nugget, ingot, dust, plate | Block of Starsteel |
| Ferronickel (since 1.38.0) | Asteroid nickel-iron | raw, nugget, ingot, dust, plate | Block of Ferronickel |
| Iridium (since 1.38.0) | Asteroid precious metal | raw, nugget, ingot, dust, plate | Block of Iridium |
| Void Crystal | Alien | shard, gem ("Void Crystal"), dust | Block of Void Crystal (faint glow) |
| Plasma Glass | Transparent | shard | Plasma Glass block + pane |

## Forms and item ids

### Nero Alloy and Starsteel

Both are metals and share the same four forms plus a storage block.

- nugget
- ingot
- dust
- plate
- storage block ("Block of Nero Alloy" / "Block of Starsteel")

### Ferronickel and Iridium

![The new ores and storage blocks along the top row, above every other Nero ore](https://raw.githubusercontent.com/Neroland/neroland-core/main/art/gallery/nerolandcore_gallery_05_nero_ores.png)

Both come out of the ground as an [ore](Ores.md), drop their raw form and smelt or blast into an ingot. The dust
smelts back into an ingot, two ingots side by side make a plate, and nine ingots make a storage block.

- raw (`raw_ferronickel`, `raw_iridium`)
- nugget, ingot, dust and plate (`ferronickel_ingot`, `iridium_plate` and so on)
- storage block (`ferronickel_block`, `iridium_block`)

### Void Crystal

A crystal, so it has **no plate**.

- shard (`void_crystal_shard`). Since 1.36.0 this is also the shard Nerospace's Void Crystal Clusters on Nyxara
  drop; Void Shards from older worlds turn into it when the world loads.
- gem item displayed "Void Crystal" (item id `void_crystal`)
- dust
- storage block ("Block of Void Crystal", faint glow)

### Plasma Glass

- shard item displayed "Plasma Glass Shard" (item id `plasma_glass`)
- transparent block "Plasma Glass" (`plasma_glass_block`)
- pane "Plasma Glass Pane" (`plasma_glass_pane`)

### Living wood and Heartsap

Since `1.41.0` Core also holds the wood and the sap of living trees. See
[Living Wood and Heartsap](Living-Wood-and-Heartsap.md).

## Always reference by tag

Never depend on a material item id. Reference materials through tags so packs
and other mods can substitute, retune, or extend them:

- cross-mod recipes and machine I/O use the `c:` family (for example
  `c:ingots/nero_alloy`)
- "is this one of our materials?" checks use `neroland:materials/<material>`

See [Tags and Datapacks](Tags-and-Datapacks.md) for the full tag map.

## For developers

Deeper material and tag details for mod authors live in
[../docs/TAGS-AND-DATAPACKS.md](../docs/TAGS-AND-DATAPACKS.md).

## See also

- [Recipes](Recipes.md)
- [Tags and Datapacks](Tags-and-Datapacks.md)
- [Getting Started](Getting-Started.md)
- [Home](Home.md)
