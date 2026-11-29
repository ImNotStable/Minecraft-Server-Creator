# ADR 0136: server_export drops test bots and lists the dev leftovers

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 6/10, within the from-scratch rule (ADR 0106):
MSC measures what is in the world and never generates or changes it.

## Context

- `player_test` ops its bot (`MscTester` by default), so the bot lands in `ops.json` and `whitelist.json`, and
  `server_export` shipped both to production.
- Dev work also leaves non-default gamerules, forceloaded chunks (needed for tests, ADR 0010) and test entities.

## Decision

1. **Bots are dropped, and it says so.** `player_test` records every name it joined as in the workspace's
   `.msc/test-bots.txt`; `server_export` removes exactly those names from the exported `ops.json` and
   `whitelist.json` and adds a note naming them. A real player whose name looks like a bot's (`Mscott`) stays; a bot
   given any `name=` is dropped. The dev server's own files are untouched.
2. **Everything else is listed, never changed.** Notes list non-default gamerules and forceloaded chunks, read from
   the 26.x world files, and each line names the `server_command` that fixes it (`execute in <dimension> run ...`
   outside the overworld). Nothing gates the export.
   - Gamerules: saved data `game_rules.dat` under `data` with namespaced snake_case ids (`minecraft:advance_time`),
     booleans as bytes and integers as ints. Vanilla, Fabric and NeoForge write one file in
     `<world>/data/minecraft/`; Paper writes one per dimension in `<world>/dimensions/<ns>/<dim>/data/minecraft/`.
     Defaults are every rule of 26.3's `GameRules` (`ExportLeftovers.RULE_DEFAULTS`, one table); a rule not in it
     (a mod's) is skipped.
   - Forced chunks: the `minecraft:forced` entries of `data.tickets` in each dimension's `chunk_tickets.dat`
     (`<world>/dimensions/<ns>/<dim>/data/minecraft/`, on Paper and Fabric alike).
   - Both layouts were checked on real 26.3 worlds a dev server wrote (Paper/Purpur and Fabric).
3. **No entity check.** `player_test` spawns no entities (its bot is a player), so there is nothing of its own to
   tag and list; the first draft's `@e[tag=player_test]` check could never fire and was dropped.
4. **Known limits.** The defaults table follows 26.3: a release that adds a rule or moves a default needs it updated.
   A bot joined before `test-bots.txt` existed is not dropped.
