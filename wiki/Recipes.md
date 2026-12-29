# Recipes

Neroland Core ships the standard compaction recipes for its
[materials](Materials.md). Every recipe is plain data under
`data/nerolandcore/recipe/*.json`, so a datapack can replace, remove, or add
recipes freely. No code path hard-codes a material item, and recipes reference
the `c:`/`neroland:` tags rather than item ids.

## Compaction set

| Material | Recipes (both directions) |
| --- | --- |
| Nero Alloy | block <-> ingot (9), ingot <-> nugget (9) |
| Starsteel | block <-> ingot (9), ingot <-> nugget (9) |
| Ferronickel | block <-> ingot (9), ingot <-> nugget (9), 2 ingots -> plate |
| Iridium | block <-> ingot (9), ingot <-> nugget (9), 2 ingots -> plate |
| Void Crystal | block <-> gem (9), gem <-> shard (9) |
| Plasma Glass | glass block -> pane |

Void Crystal compacts along the chain block <-> gem <-> shard.

## Storage blocks

Core ships crafting recipes for its passive [storage blocks](Machines-Power-and-Upgrades.md)
— Battery, Fluid Tank, Gas Tank, Item Store, and the Trash Can. These are the same recipes the
blocks shipped with previously; like every Core recipe they reference the `#c:` material tags
rather than item ids, so a pack can substitute the metal or retune the cost. (The Creative
variants have no recipe — they are creative-tab only.)

| Block | Shape | Ingredients |
| --- | --- | --- |
| **Battery** | metal casing around a redstone-and-metal cell | `#c:ingots/*` metal + Redstone |
| **Fluid Tank** | metal shell with glass windows | `#c:ingots/*` metal + Glass |
| **Gas Tank** | a Fluid Tank sealed in metal | `#c:ingots/*` metal + a Fluid Tank |
| **Item Store** | metal frame around a Chest | `#c:ingots/*` metal + a Chest |
| **Trash Can** | a ring of iron around a cactus | `#c:ingots/iron` + Cactus |

Because the ingredients are tag-based, the exact metal is whatever a pack maps into the `#c:`
ingot tags; reference the tag, never a specific item id.

## Configurator and upgrade modules

Since `1.33.0` Core ships recipes for the [Configurator](Configurator.md) and the four
[Upgrade Modules](Upgrade-Modules.md). Each one is built around a Nero Alloy Ingot
(`#c:ingots/nero_alloy`) with vanilla items:

| Item | Ingredients |
| --- | --- |
| **Configurator** | Iron Ingots + a Nero Alloy Ingot |
| **Speed Module** | Iron Ingots, Sugar, Redstone Dust + a Nero Alloy Ingot |
| **Efficiency Module** | Iron Ingots, Amethyst Shards, Nether Quartz + a Nero Alloy Ingot |
| **Range Module** | Iron Ingots, Ender Pearls, Prismarine Shards + a Nero Alloy Ingot |
| **Capacity Module** | Iron Ingots, a Chest, Copper Ingots + a Nero Alloy Ingot |

## Field Repair Kit and asteroid metals

Since `1.38.0`:

| Result | Ingredients |
| --- | --- |
| **[Field Repair Kit](Field-Repair-Kit.md)** | Leather, 4 Iron Ingots, a Nero Alloy Ingot, Redstone Dust |
| **Ferronickel Ingot** | smelt or blast Ferronickel Ore, Raw Ferronickel or Ferronickel Dust |
| **Iridium Ingot** | smelt or blast Iridium Ore, Raw Iridium or Iridium Dust |

## Living wood

Since `1.41.0`:

| Result | Ingredients |
| --- | --- |
| **4 Living Stairs** | 6 Living Planks |
| **6 Living Slabs** | 3 Living Planks |

Living Planks come from the logs of living trees, in the mods that grow them. See
[Living Wood and Heartsap](Living-Wood-and-Heartsap.md).

## Overriding and extending

Because recipes are plain data and ingredients are tag-based, a pack can:

- replace any Core recipe by shipping the same recipe id
- remove a recipe
- add new recipes that consume the `c:` or `neroland:` material tags

Reference materials by tag (for example `c:ingots/nero_alloy`), never by item
id. See [Tags and Datapacks](Tags-and-Datapacks.md).

## Loot tables and mining

Material block loot tables live at
`data/nerolandcore/loot_table/blocks/*.json`. Each material block drops itself
by default; packs can override these for silk touch or bonus drops.

Mining tags list the solid blocks so tool requirements are pack-tunable:

- `minecraft:mineable/pickaxe`
- `minecraft:mineable/axe` (living wood)
- `needs_iron_tool`

## For developers

Tag and datapack details for mod authors live in
[../docs/TAGS-AND-DATAPACKS.md](../docs/TAGS-AND-DATAPACKS.md).

## See also

- [Materials](Materials.md)
- [Tags and Datapacks](Tags-and-Datapacks.md)
- [Getting Started](Getting-Started.md)
- [Home](Home.md)
