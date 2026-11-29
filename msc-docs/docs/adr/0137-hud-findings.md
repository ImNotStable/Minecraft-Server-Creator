# ADR 0137: The hud action ends with measured findings, each naming its fix

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 7/10 (card MSC-11), within the from-scratch
rule (ADR 0106): the bot measures what a player would see, the agent decides the look.

## Context

- `player_test hud` printed boss bars, sidebar, action bar, title and pack state, and left the agent to notice that a
  sidebar had 20 lines, a text showed section-sign codes or raw JSON, or an action bar changed every tick.

## Decision

1. `Hud.report()` ends with `HUD FINDING: <what>. Fix: <what to do>` lines (msc-bot `Hud`): a sidebar over 15 lines or
   a line over 40 characters wide; legacy section-sign codes or raw JSON text in any HUD text (a colour-code owner
   behind a team prefix is how sidebar plugins name a line, so it is left out); an action bar replaced by a different
   text within 1 s (repeats of the same text are fine); a title whose timings (fade in, stay, fade out) add up to over
   200 ticks with no clear; an empty boss bar title; a failed resource pack (the bot always accepts an offer, so a
   decline cannot show).
2. List only, never a gate; nothing is generated (ADR 0106). `guides/ux.md` gets one line.

## Consequences

- Thresholds (15, 40, 1 s, 200 ticks) are fixed numbers, not read from a client; widths count characters, not pixels.
- A test player that watches only the last action bar misses a flicker that began before `hud` ran: the count is
  kept from the join.
