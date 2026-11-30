# ADR 0152: player_test view renders the bot's screen, HUD included

Status: accepted, 2026-11-29. Decided by Claude, on Ryan's proposal 39. Amended 2026-11-29 for multiple views per call (proposal 61).

## Context

The game brief and the ux guide ask for a HUD that reads well on a real client, and the last field playtest closed with
"Not checked: how it looks in a real client". The AI saw the HUD only as text (`player_test hud`) and the world only
without it (`world_render eye ...`). It could not see a title covering the arena, a long sidebar hiding the goal,
three boss bars reaching into play, or text lost against a bright floor.

## Decision

1. A `player_test` action `view` (no arguments). The bot keeps a `Screen` snapshot (msc-bot, shared across the
   older-protocol class loader): eye pose, the sidebar, boss bars, the title and action bar only while still on screen
   (title times; action bar 3 s), the hotbar names and the held slot. The bot reports each snapshot with its step result.
2. `PlayerTools` can render several view steps from one call: blocks within 48 of the eye (24 up and down) through
   `WorldRenderer.renderScreen`, the existing eye camera at 16:9 (512x288, fov 70), then `HudOverlay` (msc-renderer)
   draws the HUD where vanilla puts it at GUI scale 2: sidebar right-centre a third below half, boss bars top-centre
   every 19 units until a third of the screen, title and subtitle centre, action bar 72 units up, held item name 59
   up, the hotbar with each slot's initials. Text uses `PixelFont`, shapes are plain fills: no font or texture asset
   (ADR 0106). Each image is saved under `.msc/renders/` like `world_render`'s.
3. Each image has a caption with its view number, one-based action step, eye position, yaw and screen summary.
   Captions appear in image order, with one shared description. Calls without `view` return text only.

## Consequences

- The AI can check the HUD against the scene before a human sees it, at about 200 image tokens per view, up to about 800 per call.
- Not drawn: health, hunger, armour and xp bars, the crosshair, entities (drawn since the amendment below), chat. Glyph shapes and widths differ from the
  client's font (the pixel font is about a quarter wider), so a line that only just fits may fit in the client.
- Behind a proxy there is no agent to read the world, so views return text only.

## Amendment, 2026-11-29: entities and sidebar scores (Ryan's proposal 42)

- Entities are drawn. At the `view` step the bot copies the entities it tracks (what the server sent this client:
  spawns, moves, custom and player names) within 48 blocks of the eye into the `Screen`, nearest first, at most 64,
  the player itself left out. That is this player's view at that moment, packet-only NPCs and holograms included, and
  needs no agent op; `world_entities` stays the server's view. `PlayerTools` turns them into the same markers as
  `world_render` (`WorldTools.markers`: numbered dots coloured by kind, holograms as text boxes, hollow when behind
  blocks), plus the signs in the rendered region, sampled with the blocks. Markers only, no entity art
  (ADR 0106).
- Each image's caption includes the renderer's numbered marker list, cut at an entry to about 160 characters.
- Sidebar scores sit right-aligned in the client's red (0xFF5555) with a gap before them, as the client lays them
  out. The `Screen` holds sidebar rows of (text, score). The bot follows the 1.20.3+ number formats: a score's own
  format, else its objective's; blank draws no score, fixed draws its text, styled draws the plain number (its style
  is not drawn). `hud` and `until` keep their text lines with the number.
- Still not drawn: health, hunger, armour and xp bars, the crosshair, chat, entity models.

## Amendment, 2026-11-29: view images across a playthrough (Ryan's proposal 61)

- Each call returns at most four 512x288 images. With more views, it returns the first three and the last, and lists
  the omitted view numbers. The Model Context Protocol reply carries the images in the same order as their captions.
- For each retained image, the core uses the existing agent read for blocks and signs after the bot captures the view
  and before the next action starts. The caption says `blocks as at this step`. The renderer uses that snapshot
  after the actions finish. Game timers keep running during the block read, and the reported wall-clock time includes
  that wait. HUD, eye pose and tracked entities come from the bot at the view step.
- Automatic `dev_cycle` replays report outcomes without rendering images. `player_test replay` renders views
  exactly as a call with inline actions does.
