# ADR 0126: A town is toured from its streets

Status: accepted, 2026-11-28. Decided by Claude; the Operator asked to build the open brainstorm directions (ADR 0123,
directions 2 and 3) and to decide without questions.

## What the runs show

ADR 0123 asked why the same model's villages swing on looks (Opus 5.5: 60 and 18). The blind judge sees two images per
village: the overhead render and the `world_tour` sheet of the village box. Its one-line reasons (41 judged pairs whose saved line describes both villages, in
`logs/judgements*.jsonl` on the PC) say what loses:

| Word in the judge's line | on the winner | on the loser |
|---|---|---|
| bare | 0 | 13 |
| wall ("mostly bare walls") | 1 | 22 |
| sparse | 2 | 14 |
| plain | 2 | 13 |
| tower | 28 | 13 |
| furnished | 13 | 2 |
| market | 22 | 3 |

"Bare walls" is about the tour, not the buildings: both Opus villages pass the wall checks (flat wall faces 0 and 1%).
The tour sheets show why. A village tour went to the first three doors the scan met (lowest, then northmost), an
outside and an inside view of each, so six of six frames were close-ups: a wall a block away, a bush filling the lower
half, a pillar. Which three doors came first decided what the judge saw, and the agent's own look before calling the
village done saw the same.

## Decision

In a region the size of a town (`BuildReview.TOWN_AREA`, the size at which the review splits buildings, ADR 0097),
`world_tour` spends two thirds of its stops on street views: each building, largest first, from 10 blocks in front of
it (then 13, 7, 16), on the side that faces the middle of the region, where a player standing there has a clear line
of sight to its wall. The rest go inside doors (no outside door view: the street view shows it) and, if stops are
left, the ground around. A single build's tour is as before.

It is a camera fix, not guidance: no target, no style, nothing the agent builds changes (ADR 0106).

## Consequences

- The agent sees its town as a player walking in does, so "bare walls" findings can come from the town, not the frame.
- The benchmark keeps its pinned cores (`core-v7` and earlier), so scores already judged stay comparable; a run on a
  core with this change gets a different tour sheet, and its looks score is not comparable to older ones without
  re-touring both.
- Not done: direction 2's settlement checks (focal point, height variety) wait for looks scores judged on street
  tours, since today's verdicts mix the tour's framing into every reason.

## Checked on saved villages (2026-11-28)

Opus 5.5's best and worst villages (v2-a, v1-b) were re-toured on a core with this change, beside the judged images
(`logs-0126` on the PC; the judged `logs` were not touched). Most frames became streets with a building in full view,
a tower or a plaza. Two faults showed. A street view stood on a neighbour's roof (the ground column under it was a building): fixed, and
re-toured, every street view now stands on the ground. "Inside the door" views of three doors look out at a garden
instead of into a room: leaves above a spot no longer count as a roof, but these three still pick the wrong side
(likely a porch or overhang over the outside). Fixed after: the inside of a door is the side walled in all round
(blocks within 8 along the ground in more of the four ways, 2 blocks from the door), and the roof above only breaks a
tie.

Re-toured after that fix (2026-11-29, `logs-0126b` on the PC): two of the three doors now look into a room (a
furnished interior and a corridor). One door in v1-b (-125,69,-132) still shows a building's outside past bushes under
a leafy overhang; it may be a garden gate, where neither side is a room. Left for the next tour work.
