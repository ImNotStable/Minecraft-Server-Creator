# ADR 0146: player_test waits with until for what a game shows, not a guessed tick count

Status: accepted, 2026-11-29. Decided by Claude (card MSC-27, from Ryan's proposal 21). Extends
[ADR 0016](0016-test-player.md) and [ADR 0142](0142-player-test-keeps-several-named-bots.md).

## Context

Games run on timers: a lobby countdown, a round title, wave spawns, a respawn delay. `player_test` could reach those
moments only with `wait N`, a guess, and `Script.Wait` cut N to 1200 ticks without saying so. A guess too short reads
as a broken game, and the agent then "fixes" working code; one too long wastes the run.

## Decision

1. A new action `until <kind> <what> [max <ticks>]` (`Script.Until`). Kinds: `chat`, `title` (titles and subtitles),
   `actionbar`, `sidebar` (its title and lines), `bossbar` (titles): a substring of the text, any case; `health<=N`;
   `near x,y,z [r]` (straight distance, r 2 by default); `dead` (dead now, or a death since the step began).
2. It ends on the first tick the condition holds: `seen at tick 87 (4.4s)`. On a miss: `not seen in 1200 ticks; ...`
   with the bot's own state for `health`, `dead`, `near`, `actionbar` and `bossbar`, then the last title, the sidebar
   title and line 1, and the last chat line. A missed timer reads as the game's real state, not a flaky test.
3. Chat and titles are a log (`TestPlayer.heard`, the newest 100): `until` matches what arrived since the step before
   it began, so the reply to `/start` on the line before is not missed while that step settles, and an old title or
   chat line from earlier steps or calls does not end it. The bot's own player chat is not logged: `say ready` then
   `until chat ready` waits for the game. Action bar, sidebar and boss bars are matched as on screen.
4. `max` defaults to 1200 ticks (60 s), the cap every step has. A line's last `max <ticks>` is always the limit, so a text that itself ends so must be shortened. A larger `max` is refused naming the cap ("chain several
   until lines"), not cut. `wait` keeps its cut and now says so: `waited 60.0s, cut from 5000 ticks: ...`.
5. `until` runs while the player cannot move (dead, waiting for a respawn): the tick checks it before returning.
6. `until` is an action, so `PlayerTools.isAction` refuses it as a bot name like the other actions (ADR 0142).
7. The game guide says "use until, not wait, for anything on a timer".

## Consequences

- A game test waits exactly as long as the game takes, so timer results are deterministic and shorter.
- `until` judges nothing about the game: it is a primitive that watches what the client receives (ADR 0106).
- Bots wait one at a time (ADR 0142): an `until` on Ann still leaves Bob frozen while it runs.
