# HUD Notifications

Since Neroland Core 1.28.0, every Nero mod shows its on-screen notifications in one shared stack: a trophy you
earned, a quest that unlocked and similar news. The cards stack in one corner, so two mods never draw over each
other.

## What you see

- Cards appear in the top-left corner and slide in from the side. Each stays a few seconds, then slides away and
  the cards below move up.
- Up to three cards show at once. More wait their turn, and a waiting card stays on screen a little shorter so a
  burst clears quickly.
- When one mod sends many of the same kind at once, they fold into one card that says "+N more".
- Nothing moves while the HUD is hidden (F1) or the debug screen is open (F3), so you never miss a card.
- A mod that keeps a panel in the same corner (for example a list of what your colony needs) keeps it; the cards
  stack below the panel.

## Settings

These live in `config/nerolandcore.properties` and only affect your own game:

| Key | What it does |
| --- | --- |
| `hudNotificationsEnabled` | `false` hides every Nero mod notification (default `true`) |
| `hudNotificationsMaxVisible` | Most cards on screen at once, 1 to 5 (default `3`) |
| `hudNotificationsCorner` | `TOP_LEFT` (default) or `TOP_RIGHT`; on the right the cards start below your status effects |

## Privacy

The notifications are drawn on your own screen only. Core stores nothing about them, sends nothing and logs no
card text.

## For mod developers

See *HUD notifications* in `USING-CORE.md` in the Neroland Core repository.
