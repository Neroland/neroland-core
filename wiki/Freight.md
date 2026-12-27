# Freight

Since `1.39.0` the Nero mods can carry goods for each other. A mod that wants something moved asks Neroland Core which
trains, rockets or ships go there; the mod that owns them does the work.

- The quickest way with a timetable is offered first. A ship with a captain has no timetable, so its goods leave with the
  next one that sails there.
- Goods are always in exactly one place. They wait at the station, pad or berth until the receiver collects them.
- If a run can't be finished, the goods go back to where they came from.
- If you remove the mod that carries a shipment, the goods stay in your world's save and come back with the mod.

Neroland Core moves nothing by itself, stores nothing for it and keeps no player's name on a shipment. With no
transport mod installed, nothing is offered.

## For developers

See *Freight* in [USING-CORE.md](https://github.com/Neroland/neroland-core/blob/main/USING-CORE.md).

## See also

- [Tags & Datapacks](Tags-and-Datapacks.md)
- [Home](Home.md)
