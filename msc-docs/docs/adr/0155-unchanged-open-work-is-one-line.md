# ADR 0155: An unchanged open-work list is one line in dev_cycle

Status: accepted, 2026-11-29. Decided by Claude, on a proposal from a review of the Lanternfall run. Amends
[ADR 0084](0084-failing-reviews-block-done.md) and ADR 0105 (the list first, the count elsewhere): where the list is read
changes, not that it comes first.

## Context

`dev_cycle` printed the whole open-work list (`WorldService.openWork()`) at the top of every result. In Lanternfall the
same block (one never-reviewed terrain box, one speckled texture) came six times, about 2.5k characters of repeats, and
the AI acted on neither item for 230 transcript lines.

## Decision

`WorldService.openWorkForCycle()` remembers the last list a dev_cycle showed. The first dev_cycle after any change (a new
failure, a new region, a fix) still gets the full list, first. While the text is unchanged (ignoring the `(N blocks placed)` count, which grows with every edit) the result starts with
`OpenReviews.count()` plus ` (unchanged since your last dev_cycle)`, and every fifth unchanged run
prints the full list again. `msc_status` always prints in full. No new tool, quota or option.

## Consequences

Long sessions spend less on repeats; the reminder never disappears, it shrinks to the count the other tools already use.
