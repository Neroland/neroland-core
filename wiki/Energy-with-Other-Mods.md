# Energy with Other Mods

![A Nero Battery powering another mod's furnace through that mod's copper cable, and that mod's battery charging a second Nero Battery](https://raw.githubusercontent.com/Neroland/neroland-core/main/art/gallery/nerolandcore_energy_with_other_mods.png)

Nero machines and other mods' machines can share one power grid, on **Fabric**, **NeoForge** and **Forge**. Neroland Core does
this for every Nero mod, and there is nothing to set up.

## What connects

| From | To | How |
| --- | --- | --- |
| Another mod's cable, generator or battery | Any Nero machine or battery | Place it beside the Nero block |
| A Nero battery or generator | Another mod's cable, machine or battery | Place it beside the other block: Nero batteries push power out |
| A Nero pipe | Another mod's machine or battery | Connect it like to any Nero block |

It works with every mod that uses its loader's common energy:

- **NeoForge and Forge:** Forge Energy (**FE**), which nearly every tech mod uses.
- **Fabric:** the Team Reborn Energy API (**E**), which mods such as Energized Power, Tech Reborn and Powah use. Core's Fabric
  jar already contains it, so there is no extra download.

A Nero block's side settings count for other mods too. If a side is closed for energy, or only lets energy in, a cable on
that side can't do more.

## How much is 1 NF?

One **NF** is worth one FE or one E. Server owners can change that with `neroEnergyToForgeEnergyRatio` in
[Configuration](Configuration.md): at `4`, one NF becomes 4 FE, and 4 FE become one NF.

## If nothing flows

- Check that the Nero block's side is open for energy ([Side Config](Side-Config.md)).
- Some cables have a direction or an extract mode of their own. Set the end at a battery or generator to extract.
- Machines only take energy and generators only give it.
- Items are not shared: another mod's charger doesn't charge a Nero power cell.

## See also

- [Battery](Battery.md)
- [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md)
- [Configuration](Configuration.md)
- [Home](Home.md)
