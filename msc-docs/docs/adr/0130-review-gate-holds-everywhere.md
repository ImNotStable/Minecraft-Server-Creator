# ADR 0130: The review gate holds for every world change and across restarts

Status: accepted, 2026-11-29. Decided by Claude, on the Operator's ask to fix the design gaps a review of the MSC
architecture map found.

## Context

The open-review list (`OpenReviews`, ADR 0084, 0096, 0108, 0109, 0119) and its gate were only as strong as the one tool
that checked them. A check of the code against the architecture map found:

1. Only `build_batch` called `gate()`. `server_command` (`/fill`, `/clone`, `/setblock`, `/place`), `build_undo` (an edit
   or a whole-world backup) and `world_create` changed the world with no gate, and none of them reopened a passed
   review, so a passed house changed by `/fill` stayed passed.
2. `OpenReviews` lived in memory only. The ledger (`.msc/builds.json`, ADR 0113) saved `failing: ...` on disk, but nothing
   read it back, so a restarted msc-core had no gate. `world_tour` reviews were not in the ledger at all.
3. Undoing a passed build left it passed; undoing a failing build left the old findings, and an undone build never
   reviewed stayed "never reviewed".
4. A Minestom project compiles in `libs/msc-agent-minestom.jar` from its scaffold (ADR 0010). `server_start` refreshes the
   agent only in an add-on folder, so after a protocol bump the core rejected an older Minestom project.
5. The pack host binds `MSC_PACK_HOST`, loopback by default (ADR 0043), which only a game on the same machine reaches.
6. No agent runs on a proxy network's backends (ADR 0088), so world tools do not work there.
7. The README documented only Claude Code, though Codex and Gemini drive MSC too (ADR 0105, 0109).

## Decision

1. **`server_command` is gated.** `CommandEdits` picks the block-changing lines (`fill`, `setblock`, `clone`, `place`,
   `execute ... run`, a plugin's `//` command; namespaced or with a leading `/`; proxy `@backend` lines left out) and
   their box: `fill`, `setblock` and `clone` (the destination) at absolute coordinates. While the gate holds, a line with
   no box, or a box touching no failing region, refuses the whole call before anything runs. Afterwards each box goes
   through `WorldService.edited` as a `build_batch` does (passed reviews whose blocks changed reopen, here and in the
   ledger; a big unreviewed area is listed). A line with no box checks every passed region by fingerprint (ADR 0119,
   2,000,000 blocks read at most; past that they reopen).
2. **Undo and restore are not gated** (removing blocks or going back never starts a new build), but they update the
   reviews: `OpenReviews.undone` turns a failing region they touch into `changed by an undo or backup since it failed:
   review it again` (an emptied area passes) and drops an undone never-reviewed build; passed regions whose blocks
   changed reopen. A restored backup reopens every review; one whose blocks are as they passed is answered `UNCHANGED`
   in a few lines.
3. **`world_create` is not gated**: it adds a world, and building in it goes through the gate. `remove=true` drops that
   world's reviews (`OpenReviews.forget`) and marks its ledger builds `world removed`, because failing reviews in a
   world that no longer loads could never be fixed and would hold the gate for good.
4. **Failing reviews outlive the core.** `WorldService.ledger(...)` opens the ledger's `failing: ...` and `edited since
   review` builds again (`BuildLedger.open`, `OpenReviews.restore`); this session's own result for a region wins.
   `world_tour` records its review in the ledger too (its answer stays the same).
5. **`dev_cycle` refreshes a Minestom project's agent** before the build: when `libs/msc-agent-minestom.jar` differs from
   the one the core's templates ship (`Templates.file`), it is replaced atomically and the result says so.
6. **The pack host stays on loopback by default.** Binding every interface would publish a port on the LAN for a dev
   server most people play on the same machine, and the bound address is also the URL's host, so `0.0.0.0` would
   break it. `tools.md` and the README now say to set `MSC_PACK_HOST` to the LAN address for other players.
7. **Agents on proxy backends wait.** It needs one core to hold several agent connections and every world tool to name
   a backend; that is its own ADR when a network build needs it. Until then a backend set up in its own workspace
   (`proxy=`) has the agent.
8. The README documents Codex (`~/.codex/config.toml`) and Gemini CLI (`settings.json`) registration of the launcher.
   The Fabric agent gets a test that names Quilt when `quilt_loader` is present.

## Consequences

- No tool changes the world past a failing gate except to fix it, and a core restart no longer clears the gate.
- A `/fill` with relative coordinates is refused while the gate holds, even inside a failing region: the agent gives
  absolute coordinates or uses `build_batch`.
- A boxless command reads up to 2,000,000 blocks of passed builds afterwards. That costs time only when reviews passed.
- An undo cut off part way marks nothing (`shortcut:` comment in `WorldService`); its answer already sends the agent to
  look there.
- Ledger builds from before this change stay as they were; a workspace with old failing entries gets its gate back on
  the next start. A review of each, or `world_create remove=true` for a dropped world, clears them.
