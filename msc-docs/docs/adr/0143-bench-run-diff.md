# ADR 0143: msc-bench diff compares two runs and fails on a regression

Status: accepted, 2026-11-29. Decided by Claude, card MSC-16, implementing direction 3 of
[ADR 0123](0123-next-directions.md) for the task bench.

## Context

ADR 0123 direction 3 asks to diff a model's best and worst run (plan detail, calls per building, whether it looked at
its render, where the time went) so the guide can make the good run the usual one. The task bench (`msc-bench run`)
already records every attempt in `results.jsonl` (pass, checks, turns, tokens, cost, wall time, msc-core calls per
tool), but `report` reads one run only: comparing two meant reading two `report.md` files side by side, and nothing
said which task got worse.

## Decision

1. **`msc-bench diff <beforeRunDir> <afterRunDir>`** reads both `results.jsonl` files through `ResultsFile` (same
   strict reading and errors as `report`) and prints Markdown to standard output (`report.RunDiff`); it writes no file.
2. **Attempts match by task and mode**, not by model, so two models' runs of the same tasks compare too. The model is
   shown in a per-model pass-rate table for each side (`not reported` when the agent gave none), and when the two
   sides' models differ a line under the header says a change may be the model, not the edit.
3. **Per task and mode:** pass rate, checks passed, and before → after medians of turns, tool calls and time with the
   change in percent, plus cost; medians use the attempts that measured them, as `report` does.
4. **A regression** is a task and mode both runs attempted whose pass rate fell, or a check that passed in every before
   attempt and failed in an after attempt, or a task and mode the before run attempted and the after run did not: a run
   stopped by a usage limit records only its first attempts, and must not pass as "no regressions". With any, `diff`
   exits 3 (`FAILED`); else 0. The header gives the count. Improvements and tasks only the after run attempted are
   listed, never counted.
5. **Where the effort moved:** per task and mode, the msc-core tools whose calls per attempt (attempts that started
   the agent) changed, biggest change first, so a run that stopped calling `world_render` before finishing shows at a glance.

## Consequences

- A guide or check change can be measured: run the bench before and after, `diff` names what got worse and why.
- Village runs (`village` command, saved worlds and transcripts) are not covered: their scores come from the blind
  judge outside the repo; their transcript waste is already in `village review`. Comparing them stays manual.
- Direction 3 asked for one model's best attempt against its worst; `diff` compares two run folders. Picking the best
  and worst attempt of one task inside a run is left for later, if run folders prove too coarse.
- No statistics: with a few attempts per task a pass rate swings by chance (ADR 0123's point); `diff` shows counts
  (`2/3 → 1/3`) so the reader sees the sample size, and leaves deciding to them.
