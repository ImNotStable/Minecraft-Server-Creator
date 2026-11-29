# ADR 0134: The village benchmark lives in msc-bench

Status: accepted, 2026-11-29. Decided by Darryl for the offline village benchmark (MSC-1).

## Context

The village field defined in ADRs 0118 and 0123 used separate review, judge, score and waste scripts.
Reproducing a result required the operator's local paths and a copy of those scripts.

## Decision

`msc-bench village` reads one field file listing saved workspaces, transcripts, builders, judges and a pinned core.
It re-reviews copies of the worlds and saves a common overhead render and tour for each. The builder's original
transcript and stall log supply the usage figures.

Each pair receives two anonymous image packets with opposite positions. A judge must be independent of both builders.
Operators can return ballots offline or import existing judgements for the same images. A complete field gets one
Markdown report using the 70/20/10 score and the failing-village cap of 50.

## Consequences

The review and scoring rules can be tested without a builder, judge service or quota. A re-review needs disk space
for one temporary workspace copy and a locally installed core and server. Building villages and commissioning new
judge responses remain separate operations.
