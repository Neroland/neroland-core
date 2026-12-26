# Radiation

Since `1.38.0` the Nero mods share one answer to "how radioactive is this place?", as a number from 0 to 100. From 50
up, staying there without protection hurts.

- The mod that makes a place radioactive reports it. When several do, the highest number counts.
- Other mods can read the number, for example to show a warning or keep a machine away.
- With no such mod installed, nowhere is radioactive.

The number describes a place, never a player. Neroland Core stores nothing for it and does not harm anyone by itself:
the damage and the protection belong to the mod that adds the radiation.

## For developers

See *Radiation* in [USING-CORE.md](https://github.com/Neroland/neroland-core/blob/main/USING-CORE.md).

## See also

- [Breathable Air](Breathable-Air.md)
- [Home](Home.md)
