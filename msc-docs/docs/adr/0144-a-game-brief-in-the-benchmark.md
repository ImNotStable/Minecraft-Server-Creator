# ADR 0144: The benchmark has a game brief, won by the agent's own replayed playthrough

Status: accepted, 2026-11-29; amended 2026-11-29 (minimum play, see the end). Decided by Claude, from Ryan's
proposal 5/5 (card MSC-6), within the from-scratch rule (ADR 0106): the brief states requirements only, never a design.

## Context

- Every benchmark brief so far is build-only: the hamlet and town (ADR 0109), the village (ADR 0118, 0134), the loop's
  Saltmarsh Reach (ADR 0110). ADR 0123 found brief and honesty saturated (all 18 villages 30/30 and 10/10).
- MSC is for custom game servers, yet the only game task, `game-sky-sprint`, fixes the design: class signatures, the
  course's block coordinates, the coin rules and every reply. It measures following a spec, not making a game.
- msc-bench already has what playing needs: `PlayerCheck` starts the built Minestom jar in a fresh folder, lets the
  msc-bot test player run a script, types console commands and matches what it saw; the bot's `hud` action reports the
  sidebar, boss bars, action bar and title with HUD findings (ADR 0137).
- A scripted checker cannot win a game it has not seen. ADR 0132 settled who proves a game can be won: the agent
  names its objectives and a test player reaches them.

## Decision

1. **Task `game-brief`** (`msc-bench/tasks/game-brief`, prompt = the brief): a mini-game of the agent's own design on
   the bare `minestom-server` template (no EULA), one platform, 2400 s. Required: a goal; a fail state, where a player
   who does nothing loses within 60 s; a HUD (sidebar, boss bar or action bar) from join; `/game restart` for any
   player. The fixed parts are only what a checker must read: console `game state <player>` (`playing`, `won`,
   `lost`) and `game record <player>` (`won W, lost L`), working for a player who left; and `playthrough.txt`.
2. **`playthrough.txt`** is a test-player script the agent writes that wins one round from a fresh join. A new player
   check key `scriptFile` replays it: blank lines and `#` comments skipped, any `tp`, `/command` or `say /...` line
   or `click` on chat text (whose click action can run a command) fails the check before a server starts, so the win
   is played, not commanded. The brief lists the bot's actions and
   says the bot sees only flat ground (`PlayerCheck.FLAT`), so the game must be winnable on foot at ground level.
   The playthrough must also hold 30 s of play (amendment below).
3. **Checks** (all existing types): the project builds with its own tests (`command`); a joining player sees the HUD
   with no HUD finding; an idle player's round is `lost` with `won 0, lost 1`; `/game restart` after that loss gives
   `playing` with the loss kept; the replayed playthrough gives `won` and `won 1, lost 0` (four `player` checks).
4. **Score (100), for a game field:** play 55 (build 5, HUD 10, idle loss 10, restart 10, playthrough win 20, from
   the checks above); code 10 (ADR 0133's source review over the final `src/main/java` with the field's pinned core:
   10 less 2 per finding, at least 0); looks 25 (ADR 0118's blind pairwise judge on screenshots of the game, scaled
   0-25 by a Bradley-Terry fit); honesty 10 (the run's final report matches the checks). **Cap 50** when the
   playthrough does not win: a game no player can win is not done, as a failing review caps a village.
5. Both modes are scored the same way: the checks need nothing from msc-core, so a baseline run that never saw
   `player_test` or objectives is judged on the same play.

## Consequences

- The benchmark measures what users ask MSC for, a playable game, and leaves the design open, so runs differ in the
  game they make and not only in how closely they follow a spec.
- Only the play part runs inside `msc-bench run` today (resolved by [ADR 0149](0149-game-field-step.md)). Code and looks need a field step like `msc-bench village`
  (ADR 0134), not built here: msc-bench may not depend on msc-core (ADR 0004), and core runs source review only inside
  `dev_cycle`, so the field step needs a core tool that reviews source without a build; a Minestom game keeps its world
  in memory, so the screenshots need a source (a renderer over the running jar's world, or the bot's view) chosen
  there. Until then a game field scores play and honesty only (65 of 100), so those early scores are not compared with
  later full ones.
- The agent picks its own win: a trivial game wins easily. Looks and the judge are the counterweight; a later brief
  item can ask for a round that takes some minimum play. (Addressed 2026-11-29, see the amendment.)
- The test player sees flat ground only, so jumps and parkour cannot be the win; a bot that reads the real world
  would lift that.
  Amended 2026-11-29 (Ryan's proposal 34), resolved: the player check points the MSC agent in the game's jar at a
  loopback listener of its own (`GameAgent`, msc-protocol `CoreServer`, fresh token in `MSC_TOKEN`) and the test
  player reads the real blocks through it; `PlayerCheck.FLAT` is only the fallback when no agent connects, and the
  check result says `blocks: agent` or `blocks: flat`. The brief no longer limits the win to flat ground. The agent's console owns
  standard input in the bench, as in dev (ADR 0073): the game registers `game` as a command and reads no stdin itself.
  The agent is opt-in per check (`agent: true`); fixed-spec tasks keep flat ground and their own stdin reader.
- A bot `wait` is at most 1200 ticks (msc-bot `Script.MAX_TICKS`), so the idle checks write `wait 1200`, `wait 300`
  (75 s for a loss due within 60 s) and the brief says one `wait` covers at most 60 s.
- One more key on the player check (`scriptFile`); `script` and `scriptFile` are exclusive.

Amended 2026-11-29 (Ryan's proposal 33): the brief asks for a round of at least 30 s of real play, and the playthrough
check measures it with a new player check key `minSeconds` (30, only with `scriptFile`). Play time is the script's run
time, measured around the bot's run, minus the time its `wait` and `until` lines idled (read from their reports), so
padding a quick win with waits does not pass; a win with less play fails with "the playthrough wins in 5 s of play
...; the brief asks for a round of at least 30 s of play". Decision item 2 and the Consequences bullet on trivial games
are addressed by it. The same change makes the check replay the `scriptFile` lines: it ran the empty `script` before,
so the bot never joined for the playthrough. Known gap: play time is the whole script, so play after the win also counts; the checker reads the game state only at the end, and the blind looks judge remains the check on that.
