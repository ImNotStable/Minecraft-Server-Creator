---
paths:
  - "msc-templates/**"
  - "msc-stdlib*/**"
  - "msc-textures/**"
  - "msc-core/src/main/resources/**/guides/**"
---

# From scratch (ADR 0106), in the files MSC ships to its AI

- These files reach the AI that uses MSC. They give it general primitives, guidance and review checks, never content:
  no prefabs, presets, styles, palettes, themes, canned text, sample builds, textures, models, sounds or sample code.
- To raise output quality, add guidance (what good looks like, how to check it) to a guide in
  `msc-core/src/main/resources/io/github/imnotstable/msc/core/guides/`, or a review check, not a generator.
- A template's `CLAUDE.md` is for the AI building a server, not for this repo: it explains the tools and the rules of
  that platform and leaves every creative choice to the AI.
- `FromScratchTest` fails on new preset steps, options and stdlib constants. An allowlist entry needs a reason in an
  ADR.
- In a template's `CLAUDE.md` or `README.md`, backticks only around names that the built code has; plain words stay
  plain (`TemplateDocNamesTest`).
- A change to a `msc-stdlib*` source needs its graph regenerated on omen with `scripts/stdlib-graph.sh` and committed
  (`StdlibShippedTest`). Both are checked by `:msc-templates:test`: run it.
