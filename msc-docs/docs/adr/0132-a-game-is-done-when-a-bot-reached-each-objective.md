# ADR 0132: A game is done only when a test player has reached each objective

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's playthrough-review proposal (card MSC-4), within the
from-scratch rule (ADR 0106): the agent defines the objectives, MSC only measures.

## Context

- MSC is for custom game servers, but its quality bar (open reviews, ADR 0084, 0096, 0108, 0130) covers builds only.
  In the Lumen Siege, Gearfall and Tidewright playtests game logic was checked by unit tests or in-server test players,
  never by playing; Gearfall's jumps and balance stayed untested.
- `player_test` plays, but nothing asked the agent to prove each objective can be reached, and nothing listed "not yet
  played through" the way `msc_status` lists failing build reviews.
- `Walk` (msc-core `world/Walk.java`) already models walking, steps, gaps a sprint jump clears and safe drops for
  `world_summary path=` and the `walk` action.

## Decision

1. **Objectives in the ledger folder.** `msc_status objectives=` saves the game's objectives in
   `.msc/objectives.json` beside the build ledger (ADR 0113): one line each, `name: check`, in the agent's own words,
   plus an optional `spawn: x,y,z`. Checks: `region x,y,z x,y,z [world]` (the bot stood in the box this run),
   `block x,y,z id[props] [world]` (the block's state after the run), `item id` (the bot carries it), `score objective
   holder >=N` (also `<=`, `=`, `>`, `<`; `@bot` is the test player; read with `scoreboard players get`). At most 30.
   Declaring again keeps what was reached for an unchanged name and check. `GameObjectives` holds it all; a separate
   file keeps `BuildLedger` untouched.
2. **player_test records.** The test player (msc-bot) keeps the feet blocks it stood in during a run (`Bot.visited`,
   capped at 100,000) and the items it carries (`Bot.carried`). After each run `player_test` checks every objective
   and adds `objectives reached: ...` and `objectives not reached: name (why)`.
3. **A code change reopens.** Every `dev_cycle` marks reached objectives "reached before the last code change", as an
   edit reopens a passed review (ADR 0096).
4. **Listed, not gated.** `msc_status` and `dev_cycle` show "game objectives not played through" after the open
   reviews (`WorldService.openWork`): never reached, reopened, or with a walk finding. `msc_status builds=true` lists
   them all. Nothing refuses a call.
5. **Walk finding.** With a spawn, each `region` objective gets `Walk.reaches(spawn, region)` after a run: "no walkable
   path from spawn: ..." with where the walk gets closest and what stops it. It is reported even when the bot got there
   by `tp`. Too far to read in one go (`MAX_BULK_VOLUME`), it is left out rather than guessed.
6. **Guide.** `msc_status guide=game`: declare objectives first, pick checks that prove them, play them as a player,
   replay after each code change. No sample objectives or games (ADR 0106).

## Consequences

- An agent sees which parts of its game no bot has played, after every change, in the two places it already reads.
- The tool list grows by about 160 characters (the `objectives` option and the new guide name);
  `McpBridgeTest`'s cap goes from 21,500 to 21,700.
- Every `dev_cycle` reopens, also one that only restarted: a source fingerprint would tell a real change apart, at
  more code than the case is worth now.
- Score checks need a vanilla-style `scoreboard` command (Minestom projects without one get "no ... score"). Behind a
  proxy (ADR 0088) the core has no agent, so nothing is checked.
- Not done: a gate on unplayed objectives (no run has shown advice failing here yet; ADR 0108 is the model if one does),
  and checks the bot sees mid-run other than regions (a title shown, a mob killed).
