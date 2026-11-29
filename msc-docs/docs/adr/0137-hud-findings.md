# ADR 0137: The hud action ends with measured findings, each naming its fix

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 7/10 (card MSC-11), within the from-scratch
rule (ADR 0106): the bot measures what a player would see, the agent decides the look.

## Context

- `player_test hud` printed boss bars, sidebar, action bar, title and pack state, and left the agent to notice that a
  sidebar had 20 lines, a text showed section-sign codes or raw JSON, or an action bar changed every tick.

## Decision

1. `Hud.report()` ends with `HUD FINDING: <what>. Fix: <what to do>` lines (msc-bot `Hud`): a sidebar over 15 lines or
   a line over 40 characters wide; raw JSON text in any HUD text (section-sign codes are not a finding: the client
   draws them as colours; a colour-code owner behind a team prefix is how sidebar plugins name a line, so it is left
   out); an action bar replaced by an unrelated text, or an earlier text coming back (A, B, A), within 1 s (repeats,
   and one message whose digits or bar glyphs tick, such as a countdown, are fine); a title still on screen whose
   timings (fade in, stay, fade out) add up to over 200 ticks (a title sent without times counts as the default 100;
   one whose time has passed is gone); an empty boss bar title; a failed resource pack (the bot always accepts an offer, so a
   decline cannot show).
2. List only, never a gate; nothing is generated (ADR 0106). `guides/ux.md` gets one line.

## Consequences

- Out of scope: entity custom names (the motivating case, raw JSON as NPC names, is one); the HUD check never sees
  them. A `world_entities` check can get the same raw JSON test later.
- Fix text names no platform API: the platforms differ, so it says what to change, not which call.
- Thresholds (15, 40, 1 s, 200 ticks) are fixed numbers, not read from a client; widths count characters, not pixels, so wide glyphs (W, M, pack HUD glyphs) overflow sooner than the count says.
- A test player that watches only the last action bar misses a flicker that began before `hud` ran: the count is
  kept from the join.
