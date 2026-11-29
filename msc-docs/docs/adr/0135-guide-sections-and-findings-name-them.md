# ADR 0135: A guide section is one call away, and each build finding names its section

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 10/10, within the from-scratch rule (ADR 0106):
this measures and points, it generates nothing. Amended 2026-11-29 by MSC-19: the table keys are regexes and the
pointers print once, on one `guides:` line (items 2 and 3).

## Context

- A failing review says what to change, but the teaching sits in a guide the agent must page through (ADR 0081);
  the build guide alone is several pages.

## Decision

1. `msc_status guide=<g> section=<NAME>` returns one section (its heading up to the first ` (` or colon, matched
   case-insensitively, e.g. `DETAIL PASS`). An unknown name lists the section names in one line. `section` and `page`
   together are refused.
2. A build or land review (`world_summary review=true`) ends with `guides: build/DETAIL PASS, build/LAND FIRST`: each
   section that teaches a fix, once, from a regex table in `BuildReview` (each key matches the start of a finding;
   a finding costs no extra characters, and runs make many reviews). A finding with no entry points to
   `build/DONE MEANS`. `GuidesTest` checks every table entry names a real section; `ReviewFixtures` runs the
   `BuildReviewTest` and `LandReviewTest` fixtures and fails if any fix falls to `build/DONE MEANS`. Scope: build and
   land findings only; texture, objective and source findings have no pointer yet.
3. List only: the guides line is added when the review prints; it changes no number, verdict or gate, and the stall
   check reads the finding labels, not the guides line.

## Consequences

- One small call replaces paging a guide; the finding and its lesson sit together.
- Renaming a guide heading breaks the table; `GuidesTest` fails then.
