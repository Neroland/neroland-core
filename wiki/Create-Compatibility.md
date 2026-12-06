# Create Compatibility

Neroland Core ships optional recipes for the [Create](https://github.com/Creators-of-Create/Create) mod. They are
plain datapack files: Core has no code dependency on Create, and every recipe carries a load condition, so it is
only loaded when Create is installed. Without Create they are skipped silently.

Create is available for Forge 1.20.1, Fabric 1.20.1 and NeoForge 1.21.1, so the recipes are active on those
Minecraft versions and loaders. On every other version they stay dormant.

## Crushing

Every Nero ore can be crushed. Like Create's own ores, each gives one of its drop, a 75% chance of a second, a
75% chance of an Experience Nugget, and a 12.5% chance of the stone it sits in where that stone is a vanilla block.

| Ore | Output | Stone (12.5%) |
|-----|--------|---------------|
| Nerosium Ore | Raw Nerosium | Cobblestone |
| Deepslate Nerosium Ore | Raw Nerosium | Cobbled Deepslate |
| Nerosteel Ore | Raw Nerosteel | Cobblestone |
| Xertz Quartz Ore | Xertz Quartz | Cobblestone |
| Amber Sap Ore | Amber Sap | — |
| Ilmenite Ore | Raw Ilmenite | — |
| Cheese Ore | Moon Cheese | — |
| Hematite Ore | Raw Hematite | — |
| Cindrite Ore | Cindrite | — |
| Glacite Ore | Glacite | — |
| Voidglass Ore | Voidglass | — |
| Brine Salt Ore | Brine Salt (2, +1 at 75%) | — |
| Vent Sulfide Ore | Raw Vent Sulfide | — |
| Europium Ore | Raw Europium | — |
| Clathrate Ore | Methane Clathrate | — |
| Cinnabar Ore | Raw Cinnabar | — |
| Tesserite Ore | Raw Tesserite | — |
| Jovium Ore | Raw Jovium | — |
| Cronium Ore | Raw Cronium | — |
| Caelite Ore | Raw Caelite | — |
| Abyssite Ore | Raw Abyssite | — |
| Charonite Ore | Raw Charonite | — |
| Ganymedite Ore | Raw Ganymedite | — |
| Callistite Ore | Raw Callistite | — |
| Embedded Meteor Ore | Nero Alloy Dust (75%) and Starsteel Dust (75%) | — |

## Milling

- Void Crystal → Void Crystal Dust (1:1).

## Pressing

- Nero Alloy Ingot → Nero Alloy Plate (1:1).
- Starsteel Ingot → Starsteel Plate (1:1).

## Contraptions

Core's own blocks (Battery, Fluid Tank, Gas Tank, Item Store, Trash Can, Ore Reclaimer and the creative source
blocks) keep everything they need inside the block, so Create contraptions can move them. Core marks none of them
as non-movable.

## Changing the recipes

The files live under `data/nerolandcore/recipe/compat/create/`. A datapack can override or remove any of them by
shipping a file with the same path.
