# ADR 0131: Textures and the pack get a review, list only

Status: accepted, 2026-11-29. Decided by Claude, on the Operator's hand-over of design decisions (card MSC-3, from Ryan's
proposal). Builds on [ADR 0084](0084-failing-reviews-block-done.md) in shape; [ADR 0106](0106-from-scratch.md) holds.

## Context

Builds and land have a review with fixes, an open-review list and a gate (ADR 0084, 0108, 0130). Textures and the
resource pack had none: `texture rows=` accepts anything, and Meridian run 2 shipped speckled random-mix textures.
`PackLint` already finds broken references, `drawWarnings` flags a flood of one colour, but nothing measured how a
texture reads, and nothing reached `msc_status`.

## Decision

1. **`TextureReview` (msc-textures)** measures pixels only and holds no target art (ADR 0106). Each finding is a name,
   the measurement and the fix that changes it (ADR 0122): `speckle` (over 30% of opaque pixels unlike all their
   neighbours), `flat fill` (one colour over 70%), `too many colors` (over 24, or 1.5 per pixel of width) and
   `too few colors` (under 3), `low contrast` (brightness spread, 5th to 95th percentile, under 32 of 255), and for
   `block/` textures `alpha holes` (up to 25% see-through pixels) and `tiling seam` (opposite edges differ by more
   than 1.6 times the pixel steps along that axis, plus 16). Animation strips are judged on frame 1; textures under
   64 opaque pixels are not judged.
2. **Pack-wide** (`TextureReview.pack`): `unreferenced texture` and `unreferenced model` outside `minecraft`,
   `missing file` for an `item_model`, model or font glyph id with no file (from `PackLint`), and `tall glyph` for a
   font bitmap `height` over 9, a text line.
3. **Where it shows.** `texture` appends `review:` lines to its result for the texture it wrote; `pack` (build and
   `check=true`) appends the pack review. Failing reviews go into `OpenReviews` (`recordTexture`, `replaceTextures`),
   so `msc_status` lists them, and `dev_cycle` counts them.
4. **List only.** They never hold the build gate (`OpenReviews.gate` counts regions) and never stop a pack build.
   Whether to gate is left until the thresholds have run against real packs.

## Consequences

- An agent sees a speckled or seamed texture with the fix to apply before the pack goes to players, and the work is
  not reported done while the list is non-empty.
- Thresholds are guesses until measured on real packs: leaves and glass can read as holes or flat. Tune them from
  runs, not from taste.
- Not covered: palette consistency across a set, and glyph checks beyond height.
