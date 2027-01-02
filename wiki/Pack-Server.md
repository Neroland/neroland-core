# Pack Server

For modpack makers: put your pack's own server in every player's Multiplayer list (1.42.0). It is off unless the pack
asks for it, and players can delete the entry like any other.

## Set it up

Ship this file in your pack as `config/nerolandcore/pack-server.json`:

```json
{
  "name": "My Pack",
  "address": "play.example.com"
}
```

- `name` is what players see in the list, up to 64 characters.
- `address` is what they would type themselves. Add a port if it is not 25565, such as `play.example.com:25570`.

Do not ship `config/nerolandcore/pack-server-added.json`. The mod writes that file on each player's computer to remember
what it added.

## What players see

- The server appears at the end of the list the next time they open Multiplayer. Their other servers are not touched.
- A player who already has the address gets no second entry.
- A player who deletes the entry never gets it back, not even after a pack update.
- If a pack update changes the address, the entry follows. A name the player gave it stays.

## Discord status

If the pack also has [Simple Discord Rich Presence](https://www.curseforge.com/minecraft/mc-mods/simple-discord-rich-presence),
the player's Discord status names your server while they are on it, such as "In Overworld on the My Pack server" (1.45.0).

- Nothing needs to be set up beyond the file above and that mod.
- Only this one server is named. On any other server, and in singleplayer, the status stays as that mod writes it.
- The line can be changed in a resource pack: `nerolandcore.presence.server`, where `%1$s` is that mod's own line and
  `%2$s` is your `name`.
- Players who do not want a status turn it off in Discord or in that mod's settings.

## Privacy

The server list feature sends nothing anywhere and stores nothing about the player. Minecraft itself contacts each listed server when
the Multiplayer screen is open, as it does for every server in the list.

## See also

- [Configuration](Configuration.md)
- [Home](Home.md)
