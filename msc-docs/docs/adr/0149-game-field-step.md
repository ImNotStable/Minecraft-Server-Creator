# ADR 0149: A game field scores code and looks offline, rendering each run's live Minestom world

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 25 (card MSC-31), within the from-scratch rule
(ADR 0106): it measures, it generates nothing. Implements ADR 0144 item 4; mirrors ADR 0134 (village field) and ADR
0118 (blind pairwise looks); uses ADR 0133 (source review); keeps ADR 0004 (the bench drives a pinned core over stdio).

## Context

- ADR 0144 scores a game field out of 100, but `msc-bench run` scores only play (55) and the report's honesty (10).
  Code (10) needs ADR 0133's source review, which core ran only inside `dev_cycle`. Looks (25) need screenshots, and a
  Minestom game keeps its world in memory, so there is no saved world to render the way the village step does.
- The `minestom-server` template starts `msc-agent-minestom` in its `main`, so the game's own jar is an MSC dev server:
  a pinned core can start it and render its live world through the agent. `server_start` on Minestom never builds; it
  starts `run/server.jar` and refuses when there is none.
- `msc-bench village` (ADR 0134) already copies a workspace, drives a pinned core with `ReviewCore`, sends blind pairs
  with `BlindPairs` and fits Bradley-Terry looks.

## Decision

1. `msc_status source=true` runs `SourceReview.scan` over the workspace's `src/main/java` and prints it as `dev_cycle`
   does (`SourceReview.line(List)`), `source review: no findings`, or `source review: no src/main/java in <path>`. It
   leaves `dev_cycle`'s last review as it was. It is one of the exclusive asks with plan, objectives and builds.
2. `msc-bench game <review|pairs|score> <field.json>` (`GameBenchmark`, `GameReview`, `GameField`). The field is the
   village one without `briefArea`, each run naming `results` (a run folder's `results.jsonl`) and `attempt` (its
   folder under `attempts/game-brief/`).
3. `review`, per run, on a copy of the attempt's workspace: copy `build/libs/arena-<scaffold version>.jar` (the jar the
   play checks started, at `Workspaces.SCAFFOLD_VERSION`) to `run/server.jar`, so `server_start` rebuilds nothing; code
   from `msc_status source=true`, 10 less 2 per finding, at least 0; `server_start`, `player_test` `wait 60`
   `leave=true` for the join position and yaw; then `world_render` of a fixed box, 96 by 96 around the join position and
   from 24 below the feet to 39 above, as `render.png` (iso, 1024 px, entities on), and of the same box from the
   player's eyes (`eye x,y+1.62,z yaw N pitch 15`) as `eye.png`; `server_stop`. `evidence.json` holds the findings, the
   play points read from the attempt's checks (build 5, HUD 10, idle loss 10, restart 10, playthrough win 20, by check
   name) and both images' SHA-256. The views are where the player stands 3 seconds after joining (after a teleport into
   an arena, say), not the first tick. An attempt whose check names differ from `GameReview.PLAY` is refused, so a
   reworded check cannot silently score 0; a test pins `PLAY` to the shipped `task.json`.
4. `pairs` is `BlindPairs` with the game question and `eye.png` as the second image (it now takes both; the village
   field passes its own). Votes are imported exactly as for villages. The packet folder is `msc-packets-*`, so a judge
   sees no field kind in it.
5. `score`: looks = the village Bradley-Terry strength (0-70 across the field) times 25/70; total = play + code +
   looks, capped at 50 without the playthrough win. `results.jsonl` has no honesty figure, so the report says
   `honesty: not scored` and totals are out of 90; it is never guessed.
6. The game classes live in the `village` package beside the parts they reuse (`ReviewCore`, `BlindPairs`,
   `VillageReview`'s image and text readers), which stay package-private.

## Consequences

- A game field now has all of ADR 0144's parts but honesty, and scores no model calls: `player_test` is the local
  headless bot and judging is the operator's ballot step.
- The fixed box keeps runs comparable and blind: no per-run framing. Iso corner labels show coordinates, which ADR
  0134's review judged no identity leak.
- A run whose game never built has no jar to render: `review` refuses it, naming the jar, and it is left out of the
  field (it scores play only, from its checks).
- The jar name is the game-brief check's (`arena-{scaffoldVersion}.jar`); a brief that renames the project changes
  `GameReview.JAR`.
- The bot's position line is `String.format` in the default locale; on a machine whose locale writes decimal commas
  `review` refuses with "player_test reported no position" rather than reading a wrong one.
- Tool listing cap (`McpBridgeTest`): 22450, 50 over the 22400 set here, for the `player_test` note "(bare: not your fellow bots)" on attack|interact (MSC-100); the base listing had under 5 characters of room.
