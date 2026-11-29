# ADR 0136: server_export drops test bots and lists the dev leftovers

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 6/10, within the from-scratch rule (ADR 0106):
MSC measures what is in the world and never generates or changes it.

## Context

- `player_test` ops its bot (`MscTester` by default), so the bot lands in `ops.json` and `whitelist.json`, and
  `server_export` shipped both to production.
- Dev work also leaves non-default gamerules, forceloaded chunks (needed for tests, ADR 0010) and test entities.

## Decision

1. **Bots are dropped, and it says so.** `PlayerTools.BOT_PREFIX` (`Msc`) is the prefix of every test player name
   (the default is `MscTester`). `server_export` removes names with it from the exported `ops.json` and
   `whitelist.json` and adds a note naming them. The dev server's own files are untouched.
2. **Everything else is listed, never changed.** Notes list non-default gamerules and forceloaded chunks (read from
   `level.dat` and `data/chunks.dat`), and, with the server running, entities tagged `player_test`. Each line
   names the `server_command` that fixes it. Nothing gates the export.
3. **Known limits.** The gamerule check knows vanilla's defaults for the common rules only
   (`ExportLeftovers.RULE_DEFAULTS`); a bot whose name lacks the prefix is not dropped; the entity check needs the
   server running and a `player_test` tag the agent put on them.
