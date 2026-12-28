# FAQ

## Does Neroland Core add gameplay on its own?

Not much. Core is a **library**: it ships some crafting materials, tags, and a stack of APIs that other
Neroland mods build on. Install it because a mod you want requires it. See
[Getting Started](Getting-Started.md).

## Which Minecraft versions and loaders are supported?

Minecraft **1.20 to 26.4.1** on **NeoForge, Forge, and Fabric** (NeoForge from 1.20.2, Forge without 1.20.5). On Fabric
you also need Fabric API.

## Can I open my world on a newer Minecraft version?

Yes. Make a backup, install the builds of your Nero mods for the new version together with Neroland Core **1.38.2** or
newer, and open the world. Core brings along what the Nero mods keep in it: items in their blocks, backpacks and
machines, and what they remember about the world. Use at least that Core version the **first** time you open the world on
the new Minecraft version, because an older one leaves those items damaged. Going back to an older Minecraft version is
not possible, as with any world.

## Why does Forge crash with `Registry Object not present: nerolandcore:nero_alloy_block`?

Update Neroland Core to **1.17.1** or newer for your Minecraft version and loader. This patch fixes
a race during parallel mod loading that could leave Core's items unregistered and crash when the
Neroland creative tab builds its contents. The same registration fix also applies to NeoForge.

If the crash comes when you **join a server** that does not have all of your Nero mods, update Neroland Core to
**1.39.2** or newer. You can then play there; the content of the mods the server lacks is simply not there.

## What materials does Core add?

Nero Alloy, Starsteel, Ferronickel, Iridium, Void Crystal, and Plasma Glass, plus their forms (ingots, nuggets, dusts,
plates, shards, gems, blocks, panes). See [Materials](Materials.md). Core deliberately ships **no ores** —
the mods that introduce a material's ore smelt it into these Core items.

## Why do the textures look like placeholders?

The 1.0.0 textures are procedural placeholders meant to be re-skinned later. Functionality and tags are
final; the art is not.

## Can a server pack retune Core without code?

Yes. Recipes, loot tables, tags, mining requirements, and gate definitions are all plain data and
datapack-overridable, and numeric balance lives in config. See
[Tags & Datapacks](Tags-and-Datapacks.md) and [Configuration](Configuration.md).

## Does Core have machines or power?

Core ships the **framework** (Nero Flux, a base machine block-entity, the upgrade-module system) but
no concrete machines or generators — those come from mods like Nerotech and NeroPower. See
[Machines, Power & Upgrades](Machines-Power-and-Upgrades.md).

## Does Core handle money or factions?

Core defines the **currency** and **reputation** contracts and ships a non-persistent in-memory
fallback, but stores nothing permanently. NeroEconomy and NeroFactions provide the real storage. See
[Economy & Reputation](Economy-and-Reputation.md).

## How do I delete my data?

Run `/neroland data eraseme` to erase your own Neroland data across every system. Admins and retention
sweeps use the other `/neroland data` commands. See [Privacy & Data](Privacy-and-Data.md) and
[Commands](Commands.md).

## I'm a mod developer — how do I build against Core?

See [For Developers](For-Developers.md) and the deeper [`../docs/USING-CORE.md`](../docs/USING-CORE.md).

## See also

- [Home](Home.md)
- [Getting Started](Getting-Started.md)
- [Commands](Commands.md)
