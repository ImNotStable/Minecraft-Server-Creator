# ADR 0139: source review stops flagging lifecycle code, honours an ok marker and knows proxies

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's design review of #113 (card MSC-7). Partly amends
[ADR 0133](0133-dev-cycle-reviews-the-source-it-builds.md); still list only and from scratch (ADR 0106): the checks
measure the AI's code, they generate nothing.

## Context

Ryan's review of ADR 0133 found false findings on normal code and gaps: a save in a stop or init handler flagged as
`blocking` (the review contradicted its own `state` fix), `CommandExecutor` read as a command, per-round maps read as
lost state, Fabric event lambdas never judged, proxies (Velocity, Waterfall) judged by tick-thread checks they do not
have, the guide promising a way to keep a finding that did not exist, and `family()` rescanned per file.

## Decision

1. **Lifecycle events are not tick code.** A one-event method whose event name holds Stopping, Stopped, Starting,
   Started, Shutdown, Initialize or Setup is left out of `TICK`; `ServerLifecycleEvents` and
   `CommandRegistrationCallback` registrations too. Other Fabric `...Events|Callback.X.register(` lambdas now count.
2. **`// msc-review-ok: <check>`** anywhere in a file (read before comments are blanked) drops that check's findings
   for that file. The game guide says so.
3. **Commands:** `\bCommand\b`, so `CommandExecutor` and `CommandRegistrationCallback` do not match; Velocity
   `Invocation` handlers do.
4. **Proxies:** `family()` knows `velocity` and `waterfall`; join events (`PostLoginEvent`, `LoginEvent`,
   `ServerConnectedEvent`) and `getEventManager().register(` are matched; no `blocking` check runs on a proxy (no tick
   thread; Velocity's scheduler is a thread pool); fixes name `ProxyShutdownEvent` or `onDisable`. The Velocity and
   Waterfall `CLAUDE.md` lines no longer promise tick-thread checks.
5. **State names:** `kill`, `win`, `stat`, `team` are dropped (per-round maps); the finding says the loss matters if the
   data must survive a restart. The motivating Minestom case (world and progress in plain fields) is out of scope for
   a name check; the guide covers it.
6. `family()` is computed once per scan. Tests cover NeoForge, Forge, Velocity, Waterfall, the stop-handler save,
   text blocks and char literals.
7. **`player-key`** (added later): a `Map` or `Set` field keyed by `Player`, `ServerPlayer` or `ServerPlayerEntity`
   (a `WeakHashMap` too), in a project with a join or quit handler, is listed: a rejoining player is a new object, so
   the state is lost and the old object leaks. The fix names the platform's UUID getter.
8. **`round-timer`** (added later): a repeating task (the `task-leak` pattern) started in a round-scope method, in a
   file with no cancel, is listed: each restart adds another timer. A round-scope method is the innermost enclosing
   one whose name has restart, round, reset, countdown, wave, beginRound/beginGame, newGame or startGame; bare
   `start` and `game` are left out, since `startScoreboard()` or `updateGameBoard()` run once for the server's life.
   Constructors and `"...".repeat(` are skipped.
9. **`command-usage`** (added later, Minestom only): a class extending `Command` that calls `addSyntax(` and never
   `setDefaultExecutor(` is listed. Minestom's `CommandParserImpl` runs the default executor for input no syntax
   matches (checked in 2026.10.07-26.2), so without one a typo gets no answer. Paper's `onCommand` returning false
   already prints the `plugin.yml` usage.
10. **`round-instance`, `round-listener`** (added later): in a round-scope method (item 8), a new instance or world
    (`createInstanceContainer(`, `createSharedInstance(`, `createWorld(`, `new WorldCreator(`) in a project with no
    `unregisterInstance(` or `unloadWorld(`, or a listener registration (the `listener-leak` pattern) in a project with
    no `removeListener(`, `removeChild(`, `HandlerList.unregisterAll(` or `.unregister(`, is listed: each restart keeps
    another world ticking, or handles every event once more.
11. **`stdin-reader`** (added later, Minestom only, Ryan's proposal 36): a main source file that mentions `System.in`
    is listed. When msc-core runs a Minestom server the MSC agent's `Console` reads standard input (ADR 0073); a second
    reader on the same stream takes buffer-sized chunks, so `server_command` lines and msc's `stop` can go to the game
    instead (seen in the bench, #142). The fix: register the command with the command manager. The minestom-server
    template `CLAUDE.md` says who owns the console. Paper and the modded servers have their own console, so they are
    not judged.
12. **`interact-hand`** (added later, Ryan's proposal 38): a handler for an event that fires once per hand is listed
    when its block neither reads the hand (`getHand()`, `EquipmentSlot.HAND`, `PlayerHand.MAIN`,
    `InteractionHand.MAIN_HAND`, or Fabric's `hand` parameter) nor cancels (`setCancelled(true)`, a non-PASS
    `InteractionResult`). Events, checked in the pinned jars: Paper `PlayerInteractEvent`, `PlayerInteractEntityEvent`,
    `PlayerInteractAtEntityEvent`; Minestom `PlayerBlockInteractEvent`, `PlayerUseItemEvent`,
    `PlayerEntityInteractEvent`, `PlayerUseItemOnBlockEvent`; Forge and NeoForge `PlayerInteractEvent.RightClickBlock`,
    `RightClickItem`, `EntityInteract(Specific)`; Fabric `UseBlockCallback`, `UseItemCallback`, `UseEntityCallback`
    (each passes `InteractionHand hand` third). The handler is the block whose header names the event, the scoping the
    join checks use. A real client sends a use for each hand until one is consumed, so an unguarded reward runs twice
    per click (a playtest gave one item three times); the test bot sends one use, so only a review sees it. Handlers
    bound by method reference to a Fabric callback are not judged. A Paper body that reads `Action.PHYSICAL` or
    `Action.LEFT_CLICK_*` counts as handling the hand: pressure plates, tripwire and farmland (`getHand()` is null) and
    left clicks fire once. A handler that cancels is assumed to deny, not reward: a server-side cancel does not stop the
    client sending the off-hand use, so a cancel that rewards still runs twice; the cancel exemptions are a deliberate
    trade against noise on protection handlers.
13. **`unloaded-chunk`** (added later, Minestom only, Ryan's proposal 40): in a startup method (`main`, or a name with
    create, setup, init, build, arena, map, world, lobby or course), outside a lambda, a `getBlock(` with arguments, a
    block batch `apply(` or `unsafeApply(` (on a name declared as a `...BlockBatch` or `ChunkBatch`, or on `new ...BlockBatch(...)`), or a `setBlock(` in a file that calls `enableAutoChunkLoad(false`, in a
    file with no `loadChunk(`, `loadOptionalChunk(` or `setChunkLoader(`, is listed. Checked in Minestom
    2026.10.07-26.2: `Instance.getBlock` throws `NullPointerException: Unloaded chunk`, `ChunkBatch.apply` logs a
    warning and skips an unloaded chunk (so an `AbsoluteBlockBatch` callback never runs), and
    `InstanceContainer.setBlock` loads the chunk itself and waits, unless auto chunk load is off, when it throws. So a
    plain startup `setBlock` is not listed. A generator's `unit.modifier().setBlock` runs inside chunk loading and is
    skipped. The minestom-server template `CLAUDE.md` says to load the chunks first.
14. **`async-world`** (added later, Paper, Fabric, Forge and NeoForge, Ryan's proposal 41): the `blocking` fix says to
    move slow work off the server thread and apply the result back on it, and first-try code forgets the second half. A
    world, entity or inventory change (`setType`, `setBlock`, `setBlockData`, `setBlockState`, `setBlockAndUpdate`,
    `teleport`, `spawnEntity`, `spawn`, `addFreshEntity`, `addItem`, `setItem`, `setHealth`, `damage`, `addPassenger`,
    `dropItem`, `dropItemNaturally`) is listed when the innermost call around it that decides the thread runs it on
    another one: `...Asynchronously`, `supplyAsync`, `runAsync`, `new Thread`, an executor's `execute` or `submit`, an
    async scheduler's `run...`, a `then...Async` without a server executor, or a plain `thenAccept` and its kin chained
    on an async stage. A hop back first (`runTask...`, `callSyncMethod`, `scheduleSync...`, Folia's global, region and
    entity schedulers, `server.execute` or `submit`, a `then...Async(..., server::execute)`) clears it. Paper throws
    `Asynchronous ...!` for entity adds and chunk loads and races the rest; Fabric, Forge and NeoForge have no guard.
    Minestom is left out: its instances and entities take changes from other threads (its acquirable model). Limits: a
    future kept in a variable and continued in a later statement, a `BukkitRunnable` whose `runTaskAsynchronously` comes
    after its body, and a named method called from async code are not followed.

## Consequences

- Fewer false findings in the six slots shown at the top of every `dev_cycle`; an intended one can be silenced.
- Proxy plugins get only the checks that apply (leaks, state, permission). Blocking on a Waterfall netty thread is not
  reported; add a proxy-specific check later if it shows up in practice.
