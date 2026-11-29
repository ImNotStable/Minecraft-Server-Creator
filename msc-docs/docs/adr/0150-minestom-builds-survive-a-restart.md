# ADR 0150: Minestom builds survive a restart: stdlib Structures.place and a stop warning

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 26, within the from-scratch rule (ADR 0106): a
format reader for the agent's own files, not content. Extends the stdlib adapters (ADR 0066) on one platform (ADR 0027).

## Context

- A `minestom-server` project keeps its world in memory: every restart starts it fresh. An agent that builds an arena
  with `build_batch`, as the guides teach, loses it at the next `dev_cycle`, and nothing says so.
- `structure_save` already writes a Sponge schematic (`.schem`, msc-core's `Schematic`), but nothing in
  msc-stdlib-minestom reads one, so a saved build had no way back.
- Core keeps each build edit with its run, its id and the positions it set (`WorldService`, ADR 0049).

## Decision

1. msc-stdlib-minestom gets `Structures`: `place(Instance, Path, Point)` reads a Sponge schematic (versions 2 and 3:
   gzip NBT, palette, varint block data, block entity data; not entities) with adventure-nbt, which Minestom ships,
   loads every chunk it covers and sets the blocks, air included, in one `AbsoluteBlockBatch`; the returned future
   completes when they are set. `size(Path)` gives its width, height and length. A broken file is an `IOException`
   naming what is wrong.
2. When `dev_cycle` (restart) or `server_stop` stops a Minestom server whose run still has build edits applied, the
   result says so in one line: `Minestom keeps no world: the N blocks build tools set this run (edits ..., region ...)
   are gone after this stop; structure_save that region to a .schem and place it in main with Structures.place at its
   min corner x,y,z`: a .schem keeps no position, so the line gives the corner to place it at. On
   `server_stop` it joins the stop line, so its result keeps its one documented line. Other platforms save their world
   and get nothing.
3. The template's CLAUDE.md says the same in its layout line on the world. `Structures` documents that the origin is
   the min corner of the region `structure_save` was given.

## Consequences

- A Minestom game made with MSC's build tools keeps its arena across restarts: save it once, place it in `main`.
- `Structures` holds no stock content: it places only the file it is given, so `FromScratchTest` needs no allowlist.
- The warning counts positions per edit; overlapping edits count a position once per edit.
