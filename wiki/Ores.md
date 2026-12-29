# Ores

![Every Nero ore on one wall](https://raw.githubusercontent.com/Neroland/neroland-core/main/art/gallery/nerolandcore_gallery_05_nero_ores.png)

Since `1.25.0` every Nero ore, and the raw material it drops, is a Neroland Core block or item. They
use `nerolandcore:` ids and appear in Core's creative tab. Core does **not** generate them: each ore's
**home mod** still places it in the world exactly where it did before.

| Ore block | Drops | Home mod | Found on |
| --- | --- | --- | --- |
| Nerosium Ore, Deepslate Nerosium Ore | Raw Nerosium | Nerospace | Overworld, Luna, Nyxara |
| Nerosteel Ore | Raw Nerosteel | Nerospace | Greenxertz, Mars |
| Xertz Quartz Ore | Xertz Quartz | Nerospace | Greenxertz |
| Amber Sap Ore | Amber Sap | Nerospace | Greenxertz |
| Ilmenite Ore | Raw Ilmenite | Nerospace | Luna |
| Cheese Ore | Moon Cheese (food) | Nerospace | Luna |
| Hematite Ore | Raw Hematite | Nerospace | Mars |
| Cindrite Ore | Cindrite | Nerospace | Cindara |
| Glacite Ore | Glacite | Nerospace | Glacira |
| Voidglass Ore | Voidglass | Nerospace | Nyxara |
| Brine Salt Ore | Brine Salt | Nerospace | Europa |
| Vent Sulfide Ore | Raw Vent Sulfide | Nerospace | Europa |
| Europium Ore | Raw Europium | Nerospace | Europa |
| Clathrate Ore (since 1.26.0) | Methane Clathrate | Nerospace | Titan |
| Cinnabar Ore (since 1.29.0) | Raw Cinnabar | Nerospace | Mercury |
| Tesserite Ore (since 1.29.0) | Raw Tesserite | Nerospace | Venus |
| Jovium Ore (since 1.29.0) | Raw Jovium | Nerospace | Jupiter |
| Cronium Ore (since 1.29.0) | Raw Cronium | Nerospace | Saturn |
| Caelite Ore (since 1.29.0) | Raw Caelite | Nerospace | Uranus |
| Abyssite Ore (since 1.29.0) | Raw Abyssite | Nerospace | Neptune |
| Charonite Ore (since 1.29.0) | Raw Charonite | Nerospace | Pluto |
| Ganymedite Ore (since 1.29.0) | Raw Ganymedite | Nerospace | Ganymede |
| Callistite Ore (since 1.29.0) | Raw Callistite | Nerospace | Callisto |
| Ferronickel Ore (since 1.38.0) | Raw Ferronickel | Nerospace | asteroid belt |
| Iridium Ore (since 1.38.0) | Raw Iridium | Nerospace | asteroid belt |
| Volatile Ice (since 1.38.0) | Volatile Ice Shards | Nerospace | asteroid belt |
| Embedded Meteor Ore | Nero Alloy Dust or Starsteel Dust | NeroEvents | meteor craters |

Also moved: the **Block of Raw Nerosium** (with its two compaction recipes) and NeroPower's
**Pallurite Dust**, which has no ore block (it is centrifuged from tuff and fertile sources).

Volatile Ice is a block of frozen gases with a faint glow.

## How the ores look

Since 1.40.0 each ore sits in the stone it is found in. The Overworld-style ores (Nerosium, Deepslate Nerosium, Nerosteel,
Xertz Quartz, Cindrite, Glacite and Amber Sap) are drawn as crystals on top of Minecraft's own stone or deepslate, so they
follow your resource pack. The ores of a single world show that world's stone.

Eleven ores turn up in more than one kind of rock, and each shows the rock it generated in:

| Ore | Rocks (the first is what a placed ore shows) |
|-----|----------------------------------------------|
| Nerosium | Stone, Anorthosite, Lunar Basalt (deepslate has its own block) |
| Nerosteel | Stone, deepslate, Anorthosite, Lunar Basalt |
| Xertz Quartz, Cindrite, Glacite, Amber Sap | Stone, deepslate |
| Ilmenite | Lunar Basalt, Anorthosite, Regolith |
| Cheese | Regolith, Anorthosite |
| Hematite | Red Regolith, Martian Sandstone, stone, deepslate |
| Voidglass | Nyx Stone, blackstone, stone, deepslate |
| Brine Salt | Shell Ice, Europa Ice, Lineae Salt |

It is one ore whatever the rock: the same block, the same drops, and it stacks in one pile. An ore you mined with Silk
Touch and place again shows the first rock, and so do ores that generated before 1.40.0. To build with another look, use
the block state `host`, for example `/setblock ~ ~ ~ nerolandcore:nerosteel_ore[host=deepslate]`.

Every ore needs a pickaxe; the tool tier and the `c:ores/*`, `c:raw_materials/*`, `c:gems/*` and
`c:dusts/*` tags are the same as before. Smelting and processing recipes stay in the mods that own
the machines and ingots. Ferronickel and Iridium are the exception: their ingots are Core's, so Core ships their
smelting and blasting too.

## Home-mod behaviour

Some ores keep extra behaviour while their home mod is installed. With Nerospace, Hematite Ore pulls its
drops toward the miner, and the Europa ores change their drops with the liquid next to them. Without
Nerospace they are plain ores that drop through their loot tables.

## Old worlds

Blocks, items and stored stacks saved under the old ids (`nerospace:hematite_ore`,
`neroevents:embedded_meteor_ore`, `neropower:pallurite_dust` and so on) load as the Core ids. This works
on Fabric, Forge and NeoForge, and keeps working if the old home mod is later removed. Datapacks that
still name an old id keep resolving too, but should switch to the `nerolandcore:` id or a `c:` tag.

An old id is only redirected while nothing is registered under it. If you go back to an older version of a home
mod that still registers the old id, that mod's own block or item is used again, on every loader.

## Without the home mod

If an ore's home mod is not installed, the [Ore Reclaimer](Ore-Reclaimer.md) turns it into a vanilla
material.
