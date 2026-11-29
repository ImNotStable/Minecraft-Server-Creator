# ADR 0142: player_test keeps up to 8 named bots, and a line or an objective may name one

Status: accepted, 2026-11-29. Decided by Claude (card MSC-14, from Ryan's proposal 11).

## Context

`player_test` held one bot: `PlayerTools` kept a single `Bot`, and a call with another `name=` disconnected the old one.
Most server games need two or more players (wave defence, arenas, teams, duels, co-op puzzles, a lobby that starts at
N players), so none of them could be played through, and the objectives of ADR 0132 could not say which player must
reach something. `<workspace>/.msc/test-bots.txt` lists every name `player_test` joined as; `server_export` drops
those players from the exported server (ADR 0136).

## Decision

1. `PlayerTools` keeps the joined bots by name (case does not matter, as for Minecraft names), in joining order. A
   call with another name joins that bot beside the others; none is dropped.
2. An action line `Name: action` runs on that bot (`Ann: walk 10,1,5`, `Bob: attack Ann`); a line without a name runs
   on `name=` (default `MscTester`). A bot named in a line joins if it is not joined. A name that is an action
   (`wait: 5`, `walk:10,1,5`) is refused as a typo ("did you mean ..."), so it does not take a slot. `join=` lists
   more bots to join; a bot of the call with no lines still reports what it saw and where it stands. `actions` may be
   empty when `join=` is given.
3. Lines run in their order, one bot at a time: consecutive lines of one bot are one turn. Bots that are not acting
   stay connected and stand still. Nothing two bots do happens at once: Ann cannot strafe while Bob attacks her, and a
   countdown that runs during Ann's `wait` sees Bob frozen. The game guide says so, so an agent does not take such a
   timing result for a bug in its game.
4. One bot in a call: its report exactly as before. Several: each turn's report under `[Name]`, and a chat line an
   earlier report of the call already showed is left out, so shared chat appears once, where it was first seen.
5. At most 8 bots stay joined (`PlayerTools.MAX_BOTS`). A call that would pass it is refused before anything happens,
   naming the joined bots and how to disconnect one (`player_test join=["<name>"] leave=true`). Bots that left on
   their own are forgotten first. `leave=true` disconnects the call's bots only.
6. A kick ends the call as before; with several bots the error names the kicked bot. The other bots stay joined.
7. Every joined name still goes to `test-bots.txt`.
8. Objectives (ADR 0132): a check may start with a bot's name, `flag: Bob: item diamond`. It holds only when that bot
   played the run and meets it; otherwise "Bob did not play this run". `region`, `item` and `score ... @bot` take a
   name; `block` and a score with a fixed holder are the same whichever bot plays, so a name there is refused. A
   check with no name holds when any bot of the run meets it; "met before the run" is kept per bot for those, so Bob
   mining a diamond counts though Ann still carries one from an earlier run. `GameObjectives.record` and `metBefore`
   take one `Probe` per bot of the run.

## Consequences

- Two-player and team games can be played through and their objectives can say who must win. Primitives only: no
  match, team or lobby logic (ADR 0106); the AI scripts every move.
- Bots do not act at the same time, so a race or a fight where both move at once is played as alternating turns. A
  bot that waits while another acts may be hit, pushed or moved by the game meanwhile; its next report says so.
- A chat line said twice in one call by the game shows once. A bot that last acted before another bot's chat sees
  that chat in its next call.
- A stale `MscTester` stays joined when an AI switches to other names; the cap's refusal lists it, and `leave=true`
  removes it.
- The tool listing grew by about 60 characters; `McpBridgeTest`'s budget rose by 100.
