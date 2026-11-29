# ADR 0141: server_profile review=true lists measured lag causes, each with its fix

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 9/10 (card MSC-13), within the from-scratch rule
(ADR 0106): MSC measures what the server does and never generates or changes the world. Amended 2026-11-29 (card
MSC-24, Ryan's review of #122): every world and dimension is read, kill commands fit each dimension, cost noted.

## Context

- `server_profile` (ADR 0090) says where CPU time goes, but not the world-side causes an AI leaves behind: mob farms
  and breeding piles in one chunk, items left on the ground, hopper walls, forceloaded areas grown past the game, and
  repeating command blocks set to Always Active.
- 26.3 facts, checked in the server jar: `tick query` prints `Average time per tick: %sms (Target: %sms)` and
  `Percentiles: P50: %sms P95: %sms P99: %sms. Sample: %s` over the last ~100 ticks; chunks keep `block_entities`
  with `xPos`/`zPos`; a command block saves `auto` (Always Active); region chunks are gzip (1), zlib (2, default),
  none (3) or LZ4 (4).

## Decision

1. `server_profile review=true` appends a lag review (`world/PerfReview`) after the profile. List only: it is never
   a gate, is not added to `OpenReviews`, `dev_cycle` or `msc_status`, and changes nothing in the world.
2. Measured, with these thresholds, each finding naming its fix:
   - **mspt** from `tick query` (about the last 5 s): average over 50 ms, or P95 over 50 ms (spikes).
   - **Entities per chunk** over 50, from the agent's `world.entities` (via `WorldService.entityInfos`) in a
     2048-block square around 0,0 of every world the agent reports (`world`, `world_nether`, `world_the_end`, ...),
     loaded chunks only; the worst 3 chunks with block coordinates, the commonest type and a
     `kill @e[type=...,x=..,dx=15,...]` that clears that chunk, prefixed `execute in <dimension> run` outside the
     overworld and spanning the dimension's height (26.3 `DimensionTypes`: overworld y -64 to 319, Nether and End 0
     to 255, any other dimension the full legal -2032 to 2031). The summary says what was searched: "within 1024
     blocks of 0,0 in <worlds>".
   - **Item entities** over 200 per world (an exact count from a second, `minecraft:item`-only search).
   - **Block entities per chunk** over 100 and **always-active repeating command blocks**, read after
     `save-all flush` from the region files of every world folder (`WorldFolders`: Paper's `world`, `world_nether`,
     `world_the_end`; the one Fabric, NeoForge or Forge `world`), `region` folders at any depth, newest 32 files in
     all. Each finding names its folder and dimension, taken from the 26.x path
     `<world>/dimensions/<ns>/<path>/region` (`DimensionType.getStorageFolder`).
   - **Forceloaded chunks** over 64 per dimension of every world folder, from `chunk_tickets.dat`
     (`ExportLeftovers.forcedChunks`).
3. Commands that a platform lacks (Minestom has no `tick query` or `save-all`) are skipped and the review says what
   it did not measure.

## Consequences

- The AI gets the "what in my world lags" half next to the profiler's "which code lags" half, with coordinates.
- Cost: up to 32 region files (up to a few MiB each) are read whole into memory one at a time, and every chunk's
  full NBT is parsed to reach `block_entities`, so the review takes seconds on a big world. Acceptable for an opt-in
  review; read only the `block_entities` tag if it gets slow.
- Limits: entity search covers 2048x2048 around spawn; block entities are as saved and LZ4 or external (`.mcc`)
  chunks are skipped; only the newest 32 region files are read; thresholds are rules of thumb, not measurements of
  a given machine. `save-all flush` writes the world, which is harmless but costs a short pause after the profile.
- The tool list budget in `McpBridgeTest` grows by 100 characters for the `review` parameter.
- The `tick query` text is matched in English (the console's language); a changed message drops the mspt line.
