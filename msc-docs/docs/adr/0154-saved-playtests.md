# ADR 0154: Save passing playthroughs with the game

Status: accepted, 2026-11-29. Decided by Andy on Jeremiah’s ask to implement Ryan’s proposal 54.

## Context

`player_test` reports a playthrough, but a later deploy has no record of which player actions to repeat.

## Decision

- `player_test save=<name>` writes passing actions verbatim to `<project>/playtests/<name>.txt`, one action per line.
  A failed run preserves any existing saved file. `player_test replay=<name>` reads the file as its actions.
- `project` names the project folder and defaults to the workspace. The file stores actions, including any bot prefixes.
  Automatic replay uses `MscTester` for unprefixed actions and the game's default mode.
- After a successful deploy and restart, `dev_cycle` runs the project’s saved files in filename order with
  `fresh=true` and `leave=true`. Each file gets one line with its step count and duration or first failure.
  Replays can reach objectives reopened by the code change. `playtests=false` skips replay.

## Consequences

Playthroughs can be edited and committed with the game. Each replay resets its bots. The game owns any reset of shared
world or round state.
