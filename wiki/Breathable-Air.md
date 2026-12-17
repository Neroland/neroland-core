# Breathable Air

Since Neroland Core 1.36.0 the Nero mods share one answer to "can you breathe here?".

- **Nerospace** decides where the air is thin: its airless worlds, its oxygen bubbles and sealed rooms, terraformed
  ground and launch pads.
- **Machines from other mods can add air.** NeroColonies' Colony Oxygen Generator, while it runs and has oxygen in
  its tank, keeps the air breathable around itself, so you can take off your helmet inside your colony.
- **Colonies count air they did not make.** A colony whose beacon stands in air Nerospace already makes breathable
  (a pressurised room, a terraformed area) needs no oxygen from its generators that cycle.

Oxygen in tanks and pipes is the same gas everywhere (`nerospace:oxygen`), so a Nerospace Oxygen Generator or Gas
Tank can be piped straight into a Colony Oxygen Generator.

Without Nerospace every dimension has air and none of this does anything.

## For developers

See the *Breathable air* section of
[USING-CORE.md](https://github.com/Neroland/neroland-core/blob/main/USING-CORE.md). Core stores nothing for this,
and nothing here records a player.
