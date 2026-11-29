# ADR 0145: A build review is a record; nothing parses its text back

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 20 (card MSC-26), within the from-scratch rule
(ADR 0106): a refactor, it generates nothing and changes no review text.

## Context

- `BuildReview.review()` returned one string. `OpenReviews` read the fix labels back with a regex (`[^:;]+` before a
  colon) and the stall score with another, `Tour.fixes()` split the text on `N) `, `TourStops` found `(first at x,y,z)`
  with a third, and `BuildLedger` and a town's per-building check went through `OpenReviews.fixes`.
- Every wording change risked silently breaking the open-review list, the stall check (ADR 0117), tour stops (ADR
  0094) and the ledger (ADR 0113). The `guides:` line (ADR 0135) only stayed harmless by how the patterns were written;
  a fix with `;` before its first colon was already dropped from the labels.

## Decision

1. `BuildReview.review()` returns `Review(header, numbers, verdict, fixes, guides)` with
   `Fix(label, value, firstAt, text)`. `Review.render()` gives exactly the old text; tools print it, so output is
   unchanged.
2. A fix's fields are read once, from that fix's own text when the review is built (`Review.Fix.of`): the label is the
   text before its first colon, the value the number right after `label: `, `firstAt` the `x,y,z` of
   `(first at x,y,z)`. Nothing reads them from the whole review any more.
3. `OpenReviews` (record, stall check, unchanged answers), `BuildLedger`, `Tour`/`TourStops` and the town check take
   the record and read its fields. `OpenReviews` keeps the last `Review` per region instead of its text.
4. `review-golden.txt` holds the text every `BuildReviewTest` and `LandReviewTest` fixture gave before this change;
   `ReviewFixtures` fails when `render()` differs. A wording change on purpose updates its entry there.

## Consequences

- Review wording can change freely without breaking the stall check, tour stops or the ledger; only the golden file
  needs the new text.
- Labels may now hold `;`. A label still cannot hold `:`, since the first colon ends it.
  Building `Fix` objects in the producers (which still return strings) is the next step if a label ever needs one.
- A finding needs a colon after its label: without one its label is its whole text, numbers included, and it
  could never stall. `ReviewFixtures` checks every fixture's findings for it.
- Other reviews (texture, source, lag) still return strings; they have no readers that parse them back.
