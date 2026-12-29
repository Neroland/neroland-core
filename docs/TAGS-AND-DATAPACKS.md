# Neroland Core — Tags & Datapack Hooks

How Neroland Core exposes its materials to other mods, and how packs retune Core
without code. Part of [V1](V1-PLAN.md) Phase 2.

## Namespace policy: `c:` vs `neroland:`

Core publishes two parallel tag families. **Reference materials by tag, never by item id.**

### `c:` — cross-mod convention tags

The community/common convention namespace (the same one Create, AE2, Mekanism and
Fabric/NeoForge content use). Core registers its material forms into the standard
`c:` paths so external automation interops out of the box:

| Form | Per-material tag | Aggregate |
| ---- | ---------------- | --------- |
| Ingot | `c:ingots/<material>` | `c:ingots` |
| Nugget | `c:nuggets/<material>` | `c:nuggets` |
| Dust | `c:dusts/<material>` | `c:dusts` |
| Plate | `c:plates/<material>` | `c:plates` |
| Gem | `c:gems/<material>` | `c:gems` |
| Storage block | `c:storage_blocks/<material>` (item + block) | `c:storage_blocks` |
| Glass block | — | `c:glass_blocks` (item + block) |
| Glass pane | — | `c:glass_panes` (item + block) |

Aggregates reference the per-material sub-tags (e.g. `c:ingots` contains
`#c:ingots/nero_alloy` and `#c:ingots/starsteel`), so adding a material extends the
aggregate automatically. **Use `c:` in recipes and machine I/O** — it is the
interop surface and the most stable contract.

### `neroland:` — canonical ecosystem tags

Core-owned tags for "everything that is this material, in any form":
`neroland:materials/<material>` (item tag). Use these for ecosystem-internal logic
that means "any Nero Alloy item" regardless of form. Core owns this namespace and
will keep it stable across minor versions; treat it as the Neroland-specific
counterpart to `c:`.

Core also owns the **item-highlight category tags** `neroland:highlight/machines`,
`neroland:highlight/tools`, `neroland:highlight/upgrades` and
`neroland:highlight/materials` (item tags, `data/neroland/tags/item/highlight/`).
Membership drives the client-side coloured slot borders (see
`client/ItemHighlights`); every Nero mod adds its own items to these tags with
`"replace": false` and `"required": false` entries, exactly like
`neroland:meteor/grindable`.

Since 1.33.0 Core also owns the **upgrade-module tags** `neroland:upgrades/speed`,
`neroland:upgrades/efficiency`, `neroland:upgrades/range` and
`neroland:upgrades/capacity` (item tags, `data/neroland/tags/item/upgrades/`). Each holds
Core's module of that type; `upgrade.UpgradeModules.CLASSIFIER` counts any item in one of
them as that module in every machine built on Core's upgrade framework.

Two further Core-owned `neroland:` families are documented separately because they tag
things other than items:

- **`neroland:decor/*`** — block tags for the decorative layer; see
  [`DECOR-CONTRACTS.md`](DECOR-CONTRACTS.md).
- **`neroland:space/*`** — biome and dimension-type tags describing off-Earth places
  (`space/dark_biomes`, `space/moon_biomes`, `space/crystalline_biomes`,
  `space/asteroid_biomes`, `space/planet_biomes`, `space/dimensions`). Core ships base
  membership with **every entry `"required": false`**, so the tags resolve to whichever
  planet mods are installed and are legitimately **empty** on a Core-only server. See
  [`SPACE-TAGS-AND-ENTITIES.md`](SPACE-TAGS-AND-ENTITIES.md).

### Living trees

Since 1.41.0 (`wood.LivingWoodTags`):

| Tag | Registry | Core ships |
| --- | --- | --- |
| `neroland:heartsap` | item | `nerolandcore:heartsap` |
| `neroland:living_wood` | block, item | Living Planks, Living Stairs, Living Slab |
| `neroland:living_logs` | item | nothing |

`neroland:living_logs` holds the logs and wood that can be made into Living Planks. Core has no such log, so it ships the tag
empty and **no** planks recipe: with an empty tag, recipe viewers would show a recipe nobody can use. A mod that grows living
trees adds its logs with `"replace": false` and ships the recipe itself:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "building",
  "group": "planks",
  "ingredients": [ "#neroland:living_logs" ],
  "result": { "count": 4, "id": "nerolandcore:living_planks" }
}
```

(Older Minecraft lines want `{ "tag": "neroland:living_logs" }` as the ingredient; the shared build conventions rewrite it.)

### Fluid tags owned by Nero mods

Core does not register these fluids or ship these tags; the first Nero mod that makes the fluid
declares the tag, and every other mod (or a third-party mod) refers to it by name. Recorded here so
the names stay the same across the ecosystem:

| Tag | Fluid | Declared by |
| --- | --- | --- |
| `c:steam` | Steam | NeroPower |
| `c:heavy_water` | Heavy water | NeroPower |

A mod that adds its own steam or heavy water adds it to the same tag with `"replace": false`
rather than inventing a new name.

**Rule of thumb:** recipe ingredients and external interop → `c:`. "Is this one of
our materials?" checks inside the ecosystem → `neroland:`.

## Materials

| Material | Forms | Block forms |
| -------- | ----- | ----------- |
| Nero Alloy (industrial) | nugget, ingot, dust, plate | block |
| Starsteel (space-era) | nugget, ingot, dust, plate | block |
| Ferronickel (1.38.0) | raw, nugget, ingot, dust, plate | block, ore |
| Iridium (1.38.0) | raw, nugget, ingot, dust, plate | block, ore |
| Void Crystal (alien) | shard, gem (`void_crystal`), dust | block (faint glow) |
| Plasma Glass | shard (`plasma_glass`) | transparent block + pane |
| Living wood (1.41.0) | Heartsap | planks, stairs, slab (faint glow) |

Since 1.25.0 the Nero ores are Core blocks (`c:ores/*`, `c:raw_materials/*`; see the wiki's *Ores* page), but Core
generates none of them: the home mod does. Volatile Ice (1.38.0) is one of them.

## Entity type tags

`neroland:raiders` (1.39.0, `entity.EntityTags.RAIDERS`) lists the mobs that come to attack a base:
`#minecraft:raiders`, the vex, NeroCreatures' Space Pirate, Rogue Drone and Rogue Android, and NeroEvents' Scavenger. The
entries of other mods are optional. Add your own raiders in
`data/neroland/tags/entity_type/raiders.json` with `"replace": false`. Wild fauna does not belong in it.

## Datapack hooks — retuning without code

Everything below is plain data in `common/src/main/resources` and is fully
**datapack-overridable** by server packs (later packs win):

- **Recipes** — `data/nerolandcore/recipe/*.json`. Core ships the standard
  compaction set (block ↔ ingot ↔ nugget, block ↔ gem ↔ shard, plasma glass block
  → pane). A pack can replace or remove any of these, or add new ones that consume
  the `c:`/`neroland:` tags.
- **Loot tables** — `data/nerolandcore/loot_table/blocks/*.json`. Each material
  block drops itself; a pack can override (e.g. require silk touch, add bonus drops).
- **Tags** — `data/c/tags/**` and `data/nerolandcore/tags/**`. Packs (and other
  mods) extend these additively; a pack can fold a third-party material into
  `c:ingots` or a Nero material tag without touching code.
- **Mining** — `data/minecraft/tags/block/mineable/pickaxe` and `needs_iron_tool`
  list the solid material blocks, so tool requirements are pack-tunable too.

No code path hard-codes a material item; Core resolves everything through the tags
above, which is what makes the whole set retunable from a datapack.

## Minecraft 26.3: tag your solid blocks for heightmaps

From Minecraft 26.3 the `MOTION_BLOCKING`, `MOTION_BLOCKING_NO_LEAVES`, `OCEAN_FLOOR`
and `OCEAN_FLOOR_WG` heightmaps no longer ask each block whether it blocks motion.
They only count blocks in `#minecraft:blocks_motion_in_heightmap`, which resolves to
`#minecraft:blocks_motion` and then to `#minecraft:blocks_motion_no_leaves`, a fixed
vanilla list. A modded block missing from that tag is see-through to the heightmap:
rain and snow fall through roofs made of it, mobs spawn at the wrong height, and
worldgen features placed by heightmap (including ores under modded ground) are
silently skipped. 26.1.2 and 26.2 are not affected.

**Every Nero mod must list each of its collidable blocks** in
`data/minecraft/tags/block/blocks_motion_no_leaves.json` with `"replace": false`,
shipped **only to 26.3 builds** (in Core: the `common/src/main/resources-26.3`
overlay). The tag does not exist before 26.3, so do not put the file in the shared
resources. Follow vanilla's lead on what counts: full blocks, glass and glass panes,
slabs, stairs, fences, walls, chests, machines and other blocks with a collision box
belong in the tag; blocks you can walk through (torches, flowers, carpets, rails,
buttons) do not. Core tags all of its own blocks, and a unit test
(`HeightmapTagCoverageTest`) fails the build if a new Core block is neither tagged
nor explicitly excluded with a reason; copy that test into your mod.
