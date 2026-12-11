# Vein Mining

Hold the **Vein Mine** key while you break an ore or a log, and the touching blocks of the same kind
break too, one after another. The more you vein mine, the bigger your veins get.

> Added to Core in `1.34.0`. It works the same with every Nero mod installed, or with Core alone.

## How to use it

1. Hold the **Vein Mine** key. The default is the grave accent key (`` ` ``, left of `1`); change it
   under *Options > Controls > Key Binds > Neroland*.
2. Break an ore or a log by hand, with a tool that would drop it.
3. Keep holding the key. The rest of the vein breaks one block at a time. Let go to stop.

A vein follows blocks that touch on a face, an edge or a corner, nearest first. It only follows the
same block as the one you broke (iron ore spreads to iron ore, not to deepslate iron ore).

Each block of a vein is broken as if you broke it yourself: your tool wears, drops and experience
fall where the block was, Fortune and Silk Touch apply, and claims or protection mods can refuse it.

A vein stops when you let go of the key, run out of stamina, walk more than 24 blocks away, change
dimension, or when your tool would break on the next block. It never starts in Creative mode.

## Stamina

Vein mining costs **stamina**. The small bar just right of your hotbar shows it while it is not full
or while you hold the Vein Mine key; it turns red below a quarter.

- Every player has 100 stamina.
- Each block a vein breaks after the first costs 2 stamina at level 1, down to 1.25 at level 30.
- Stamina refills at 10 per second once you have not spent any for 2 seconds. It does not refill
  while a vein is running.

Stamina is Core's own pool, so other Nero mods may use it too.

## Levels

You start at level 1 and gain one vein mining XP for every extra block a vein breaks. Going from
level N to N+1 takes 20 × N XP, so level 30 takes about 8,700 blocks in all.

| Level | Most blocks per vein | Time between blocks | Stamina per block |
|-------|----------------------|---------------------|-------------------|
| 1     | 6                    | 0.20 s              | 2.0               |
| 10    | 24                   | 0.15 s              | 1.77              |
| 20    | 44                   | 0.15 s              | 1.51              |
| 30    | 64                   | 0.10 s              | 1.25              |

The "most blocks" count includes the block you broke yourself. You see a message above the hotbar
when you reach a new level, and `/neroland veinmine` shows your level and the XP to the next one.

## Which blocks

The block tag `nerolandcore:vein_mineable` decides which blocks a vein starts from and spreads
through. By default it holds every vanilla ore, Nether quartz ore, Ancient Debris, every log, and
any block in the shared `c:ores` tag (so other mods' ores join automatically). Add your own blocks
with a data pack:

```json
{
  "replace": false,
  "values": ["examplemod:tin_ore"]
}
```

saved as `data/nerolandcore/tags/block/vein_mineable.json` in the pack (`tags/blocks/` before
Minecraft 1.21). Blocks with a block entity (chests, furnaces, machines) are never vein mined.

## Configuration

All of these are in `config/nerolandcore.properties` and set by the server
([Configuration](Configuration.md)):

| Key | Default | What it does |
|-----|---------|--------------|
| `veinMiningEnabled` | `true` | Turns vein mining on or off. |
| `veinMiningAnyBlock` | `false` | Vein mine any block, not only the tag (block entities still never). |
| `veinMiningMaxLevel` | `30` | The highest level. |
| `veinMiningXpPerLevel` | `20` | XP for level N to N+1 is this times N. |
| `veinMiningBlocksAtFirstLevel` | `6` | Most blocks per vein at level 1. |
| `veinMiningBlocksAtMaxLevel` | `64` | Most blocks per vein at the highest level. |
| `veinMiningTicksPerBlockAtFirstLevel` | `4` | Ticks between blocks at level 1 (20 ticks = 1 second). |
| `veinMiningTicksPerBlockAtMaxLevel` | `2` | Ticks between blocks at the highest level. |
| `veinMiningStaminaCostAtFirstLevel` | `2.0` | Stamina per extra block at level 1. |
| `veinMiningStaminaCostAtMaxLevel` | `1.25` | Stamina per extra block at the highest level. |
| `staminaMax` | `100` | Size of every player's stamina pool. |
| `staminaRegenPerSecond` | `10.0` | Stamina regained per second while resting. |
| `staminaRegenDelayTicks` | `40` | Rest needed before stamina refills (20 ticks = 1 second). |

## Commands

| Command | Who | What it does |
|---------|-----|--------------|
| `/neroland veinmine` | any | Shows your vein mining level, vein size and XP to the next level. |
| `/neroland veinmine setlevel <level>` | op 2 | Sets your own level (for testing). |

## Your data

Core saves one number per player who has vein mined: their vein mining XP. It is part of your data
export (`/neroland data exportme`) and is deleted by `/neroland data eraseme`. Stamina and whether
you hold the key are never saved. See [Privacy & Data](Privacy-and-Data.md).
