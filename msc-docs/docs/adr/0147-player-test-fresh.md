# ADR 0147: player_test fresh=true resets its bots' player state before the actions

Status: accepted, 2026-11-29. Decided by Claude (card MSC-28, from Ryan's proposal 22). Extends
[ADR 0016](0016-test-player.md) and [ADR 0142](0142-player-test-keeps-several-named-bots.md).

Amended 2026-11-29 (Ryan's proposal 35): point 5 no longer refuses Minestom. There each connection is a new player
(empty inventory, no effects, full health), so fresh only rejoins each bot and then, when a `spawn:` line without a
world is saved, runs the agent's dev `tp <bot> x y z`; a spawn naming a world answers "not moved: Minestom spawn has
no world", none answers "not moved: no spawn known". The proxy stays refused.

## Context

The game guide's RESET BEFORE EACH PLAYTHROUGH asks the agent to reset each bot by hand before a replay: scores, items,
position. With several bots that is per bot, one or two extra `server_command` calls each time, and a forgotten reset
leaves an objective "already met before this run" (ADR 0132), so a working game reads as broken.

## Decision

1. `player_test fresh=true` (default false): after the call's bots have joined and before their actions and the
   objectives' "met before" check, MSC runs for every bot of the call, through the console:
   `scoreboard players reset <bot>`, `clear <bot>`, `effect clear <bot>`, `xp set <bot> 0 levels`,
   `xp set <bot> 0 points`, `effect give <bot> minecraft:instant_health 1 20 true` and
   `effect give <bot> minecraft:saturation 1 20 true`, then a `tp`. Then the bot leaves and joins again (the
   same join as a new bot, with the call's `gamemode`), so the game's join handler runs on the clean player: a game
   that hands a kit or effects on join gets them back, where a reset alone would strip them and fail a working game.
2. Health and food: vanilla has no command that sets them. Instant health heals `4 << amplifier` (20 gives far more
   than any max health; the shift stays below the sign bit) and saturation adds `amplifier + 1` food each tick, checked
   in the 26.3 sources (`HealOrHarmMobEffect`, `SaturationMobEffect`). Both are over within a second.
3. Where to: the `spawn:` line of `msc_status objectives=` when one is saved, else the world spawn. Vanilla has no
   command that reads or teleports to the world spawn, so the bot keeps the one the server sends it
   (`ClientboundSetDefaultSpawnPositionPacket`, `Bot.worldSpawn()`, "x,y,z dimension") and the core runs
   `execute in <dimension> run tp <bot> x y z`. A spawn line's world picks the dimension too: a dimension id as
   is, a world folder name through `Things.dimension` (`world_nether` is `minecraft:the_nether`). A bot that has no spawn (an older bot class) is not moved, and the line
   says so.
4. One result line: `fresh: reset and rejoined Ann, Bob (scores, items, effects, xp, health, food, at spawn 0,-60,0)`.
5. Refused before anything happens on Minestom (it has only the commands the project registers) and behind a proxy
   (the console is the proxy's, not the backend's), each naming what to do instead.
6. It resets player state only: blocks and the game's own state stay the game's to reset, as the guide says. No kill:
   a death would run the game's death handling.

## Consequences

- Each bot of the call joins twice; a rejoin takes a second or two.
- A replay is one call; multi-bot tests stop leaking state between runs and bots.
- The commands are generic player-state commands, not a game reset: a primitive, in line with ADR 0106.
