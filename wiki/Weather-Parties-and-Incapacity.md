# Weather, Parties & Incapacity

Three small questions any mod can ask Neroland Core since **1.46.0**. Core stores nothing for them. Another mod gives the
answers, and without one you get a sensible default.

| Question | Ask | Who answers | Without them |
| --- | --- | --- | --- |
| What is the weather at this place? | `Weathers` | NeroSkies | Minecraft's own weather, and no wind |
| Do these two play together? | `Parties` | NeroParty | No |
| Can this player act right now? | `Incapacity` | NeroParty, for downed players | Yes |

**For players:** these let the Nero mods work together. A player who is down can't take off in a power suit, and a ride
can close before a storm arrives.

**For developers:** see [USING-CORE](../USING-CORE.md#weather) for code. Who plays with whom is personal data: use the
answer and forget it. A mod that has such a state or keeps parties itself can answer these questions too.

Back to [Home](Home.md)
