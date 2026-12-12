# Upgrade Modules

Upgrade modules go into a machine's upgrade slots and change how it runs. Core ships four, and
every Nero mod's machines accept the same ones.

> Added to Core in `1.33.0`. Before that, several mods shipped their own modules. Those items (for
> example `nerotech:speed_module` or `nerocolonies:capacity_module`) turn into the Core modules
> when an old world loads.

| Module | ID | Effect |
| --- | --- | --- |
| Speed Module | `nerolandcore:speed_module` | The machine works faster |
| Efficiency Module | `nerolandcore:efficiency_module` | The machine uses less power |
| Range Module | `nerolandcore:range_module` | The machine reaches further |
| Capacity Module | `nerolandcore:capacity_module` | The machine holds more |

Several modules of one kind stack, with diminishing returns. How much each one does, and how many
slots a machine may have, is set in Core's config (see
[Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) and [Configuration](Configuration.md)).
A machine that has no use for a module type ignores it.

## Which modules a machine takes

Hover over an empty upgrade slot in a machine's screen to see which modules that machine accepts.
A machine only lists the kinds it has a use for, plus any modules of its own mod.

## Crafting

Each module is a shaped recipe around a Nero Alloy Ingot (`N`, anything in `c:ingots/nero_alloy`),
with Iron Ingots (`I`) in the corners:

| Module | Top and bottom | Sides |
| --- | --- | --- |
| Speed | Sugar | Redstone Dust |
| Efficiency | Amethyst Shard | Nether Quartz |
| Range | Ender Pearl | Prismarine Shard |
| Capacity | Chest (top), Copper Ingot (bottom) | Copper Ingot |

For example, the Speed Module:

```text
I S I
R N R
I S I
```

## For pack makers and mod authors

A machine counts an item as a module when it is one of Core's four modules or is in one of these
item tags:

- `neroland:upgrades/speed`
- `neroland:upgrades/efficiency`
- `neroland:upgrades/range`
- `neroland:upgrades/capacity`

Add an item to a tag in a datapack (with `"replace": false`) to make it work as that module in every
Nero machine. The modules are also in `neroland:highlight/upgrades`, so they get the green slot
border (see [Item Highlights](Item-Highlights.md)).

Mod authors can give their own slots the same hover hint: implement `HintedSlot` on the slot and
build its lines with `UpgradeHints` (Core 1.35.0 or later). The details are in
[For Developers](For-Developers.md).

## See also

- [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md)
- [Configurator](Configurator.md)
- [Tags & Datapacks](Tags-and-Datapacks.md)
- [Home](Home.md)
