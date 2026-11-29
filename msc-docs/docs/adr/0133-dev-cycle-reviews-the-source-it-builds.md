# ADR 0133: dev_cycle reviews the plugin or mod source it builds

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's source-review proposal (card MSC-5), within the
from-scratch rule (ADR 0106): a check that measures the agent's code, never a generator. Partly superseded by [ADR 0139](0139-source-review-fixes-after-design-review.md): lifecycle, command, proxy and state-name rules. Builds on ADR 0132's
`openWork` list and ADR 0084/0108's list-only reviews.

## Context

- Build reviews (ADR 0084, 0096) see the world; objectives (ADR 0132) see play. Nothing looked at the game code. The
  playtest friction was code-level: the Minestom world and progress lived in fields and were lost at every restart
  until Tidewright added `progress.properties` by hand. `Profiler` is runtime only.
- The same few bugs recur in AI-written plugins: state only in memory, blocking calls on the tick thread, tasks and
  listeners that leak, world-changing commands open to every player.

## Decision

1. **`SourceReview` (msc-core `world/`).** Pattern checks over `src/main/java` of the project, run by every
   `dev_cycle` before the build. Comments and string literals are blanked first; braces give each match its enclosing
   statements, so a call is judged by where it sits (an event handler, a tick lambda, an async task). One finding per
   check per file. Each finding is `file:line: problem. Fix: ...`, the fix worded for the platform found (Paper and
   Folia schedulers, Fabric/NeoForge/Forge `server.execute` and lifecycle events, Minestom scheduler and shutdown
   tasks).
2. **Checks.**
   - `blocking`: `Thread.sleep`, HTTP, JDBC, `Files` or file stream calls inside an event handler or a sync tick
     lambda (`@EventHandler`, `addListener`, `ServerTickEvents`, `runTask*`, `buildTask`, ...), unless the same
     statements pass through an async scope (`Async`, `CompletableFuture`, `Executor`, `new Thread`, virtual threads).
   - `listener-leak`: `registerEvents` or a global listener or Fabric event `register` inside a player join handler.
     A per-player event node (Minestom) is not flagged.
   - `task-leak`: a repeating task started in a join handler; a `Timer` or `Executors` pool never cancelled or shut
     down. A repeating task in `onEnable` is not flagged: Paper cancels a plugin's tasks on disable itself.
   - `permission`: a command (`onCommand`, Brigadier `executes`, Minestom syntax) that changes the world
     (`setType`, `setBlock`, `createExplosion`, `setTime`, `dispatchCommand`, `setGameMode`, ...) in a file with no
     permission check (`hasPermission`, `isOp`, `requires`, `setCondition`) and no `permission:` in `plugin.yml`.
   - `state`: a `UUID`- or `Player`-keyed map or set whose name says it is progress (`coins`, `score`, `stats`,
     `homes`, ...; not `cooldown`, `cache`, `session`, ...) with no persistence anywhere in the project, or persistence
     but no shutdown hook (`onDisable`, `SERVER_STOPPING`, `ServerStoppingEvent`, a Minestom shutdown task) that saves.
     SavedData, PersistentState and persistent data containers count as saved.
3. **Listed, not gated.** `WorldService.openWork` adds the findings after the build reviews and objectives, so
   `msc_status` and `dev_cycle` show them (at most 6, then a count). The next `dev_cycle` rescans; nothing refuses a
   call. A scan that cannot read the project leaves no findings and never fails `dev_cycle`.
4. **Guidance.** A "Source review" section in the game guide (`msc_status guide=game`) and one line in each
   `msc-templates` `CLAUDE.md`. No sample code (ADR 0106).

## Consequences

- The agent sees the bugs a player meets after a restart or under load in the place it already reads, every cycle,
  for the cost of reading a few source files.
- Pattern checks miss some bugs and can flag a few false ones (a file read in a handler that is tiny, a permission
  check done through a helper in another file). They are a list to judge, not a gate, and each check fires once per
  file to stay quiet. If the noise proves too high the next step is the JDK compiler tree API, not more patterns.
- Only Java under `src/main/java` is read; Kotlin and other sources are not.
