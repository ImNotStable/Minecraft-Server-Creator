# ADR 0152: player_test view renders the bot's screen, HUD included

Status: accepted, 2026-11-29. Decided by Claude, on Ryan's proposal 39.

## Context

The game brief and the ux guide ask for a HUD that reads well on a real client, and the last field playtest closed with
"Not checked: how it looks in a real client". The AI saw the HUD only as text (`player_test hud`) and the world only
without it (`world_render eye ...`). It could not see a title covering the arena, a long sidebar hiding the goal,
three boss bars reaching into play, or text lost against a bright floor.

## Decision

1. A `player_test` action `view` (no arguments). The bot keeps a `Screen` snapshot (msc-bot, shared across the
   older-protocol class loader): eye pose, the sidebar, boss bars, the title and action bar only while still on screen
   (title times; action bar 3 s), the hotbar names and the held slot. `Bot.views()` returns the last run's snapshots.
2. `PlayerTools` renders the last view of the call: blocks within 48 of the eye (24 up and down) through
   `WorldRenderer.renderScreen`, the existing eye camera at 16:9 (512x288, fov 70), then `HudOverlay` (msc-renderer)
   draws the HUD where vanilla puts it at GUI scale 2: sidebar right-centre a third below half, boss bars top-centre
   every 19 units until a third of the screen, title and subtitle centre, action bar 72 units up, held item name 59
   up, the hotbar with each slot's initials. Text uses `PixelFont`, shapes are plain fills: no font or texture asset
   (ADR 0106). The image is saved under `.msc/renders/` like `world_render`'s.
3. One text line: `view: 512x288, sidebar 7 lines, 1 boss bar, title shown`, then `saved: <path>`. It judges
   nothing; the ux guide's advice does. `player_test` becomes an image tool; calls without `view` return text only.

## Consequences

- The AI can check the HUD against the scene before a human sees it, at about 200 image tokens per call.
- Not drawn: health, hunger, armour and xp bars, the crosshair, entities, chat. Glyph shapes and widths differ from the
  client's font (the pixel font is about a quarter wider), so a line that only just fits may fit in the client.
- Several view steps in one call render only the last; the line says how many ran. Behind a proxy no agent reads the
  world, so the line comes without an image.
