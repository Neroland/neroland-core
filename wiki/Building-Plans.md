# Building Plans

Since `1.42.0` the Nero mods share one way to copy a small building or a room and build it again somewhere else. What you can
do with it depends on the mod: NeroDecor has a Room Planner for furnished rooms, and NeroColonies can build your own designs.

- A plan can be shared as a text code that starts with `NP1-`. Paste it to a friend, and they can build the same.
- A plan holds blocks and a name. It never holds what is in your chests, the text on your signs, or anything about you.
- Blocks that only exist in Creative, water and blocks that can't be held as an item are left out.
- If a code uses blocks from a mod you don't have, those blocks are left out and you are told which ones.
- A code that is damaged, too large or from a newer version is refused with the reason.

## For pack makers

Add a block to the block tag `nerolandcore:never_in_plans` to keep it out of every plan.

## For developers

See *Building plans* in [USING-CORE.md](https://github.com/Neroland/neroland-core/blob/main/USING-CORE.md).

## See also

- [Tags & Datapacks](Tags-and-Datapacks.md)
- [Privacy & Data](Privacy-and-Data.md)
- [Home](Home.md)
