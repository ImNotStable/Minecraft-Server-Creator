TEXTURE GUIDE: pixel art that looks made for this server, not generated.

THE RULE
- Everything from scratch: draw every item and block yourself with rows=, its own silhouette and details. msc has no stock shapes or patterns; copy= only recolors a texture you drew.

DRAWING A 16x16 ITEM
1. Silhouette first: one readable shape that fills most of the 16x16, centred, 1-pixel dark outline (not pure black: a dark shade of the main colour). Tools and weapons run diagonally, bottom-left to top-right.
2. Light from the top left. Each material gets a ramp of 3-4 tones: outline, shadow, base, highlight. Shift hue as well as brightness: shadows cooler (towards blue or purple), highlights warmer (towards yellow).
3. Materials read by their ramps: metal has high contrast and a sharp 1-2 pixel highlight; wood has grain lines; gems have facets (a light and a dark triangle) and a white glint; cloth and leather are low contrast.
4. Detail last: rivets, a gem in a hilt, glowing runes (an accent colour used in 2-6 pixels only), wear marks.
5. Count every row: each must have exactly 16 symbols. Check the result with texture_view and fix what reads wrong.
- 6-12 colours is typical. The texture tool warns when a drawing has too few tones or one colour floods it.

BLOCKS
- Blocks tile: edges must meet their neighbours. Draw the base yourself (a 3-5 tone ramp scattered unevenly, grain, mortar lines, whatever the material is), then the signature (cracks, runes, inlays, ore flecks). Check the tiling by viewing it in world_render.
- Keep contrast lower than items (a wall of high-contrast blocks is noise). Make variants (cracked, mossy, carved) so builds can mix them.
- animate=pulse for things that glow, scroll for fluids and energy.

A SET LOOKS LIKE A SET
- Pick one palette per faction or region (5-8 colours) and reuse it across that set's items, blocks and GUI icons. Same outline colour, same light direction, same pixel density.
- Name by theme (shattered_meridian:item/meridian_shard), give every custom item a model and an item definition (model_create) and use it from code (ItemBuilder.model(key) in the standard library).

CHECK BEFORE PACKING
- texture_view each new texture; world_render shows placed blocks with the pack's textures.
- pack sends the pack to the running server; look in game: dark textures vanish in shadow, tiny highlights vanish at distance.

TEXTURE REVIEW (list only: nothing here stops a pack build, but msc_status lists failing ones and the work is not done until they pass)
- texture prints "review:" lines for what it just wrote; pack and pack check=true review every block and item texture and the pack. Each finding names its fix; redraw with texture rows= (or fix the file) and the finding clears.
- speckle: over 30% of pixels differ from all four neighbours (random mixing). Grow each tone into 2-4 pixel patches, grain lines or strata; vary by cluster, not by pixel.
- flat fill: one colour over 70%. Add a darker and a lighter tone as grain, scratches or dither.
- too many colors / too few colors: over 24 at 16 px (1.5 per pixel of width), under 3. Merge near-identical tones into 4-8, or shade with outline, shadow, base, highlight.
- low contrast: darkest to lightest tone (5th to 95th percentile) differ by under 32 of 255, so it turns to mush at 16 px. Darken the shadow, lighten the highlight.
- alpha holes (blocks only): up to 25% see-through pixels. Fill them with the base tone; glass, leaves and plants that are mostly see-through are not flagged.
- tiling seam (blocks only): opposite edges differ more than neighbouring pixels do. Redraw the edge row or column as a continuation of the one across the edge.
- unreferenced texture / unreferenced model: no model uses the texture, no item definition, blockstate or model names the model. model_create it into use, or delete the file.
- missing file: an item_model, model texture or parent, or font glyph file the pack does not have. Write it (texture, model_create, pack_asset) or change the id.
- tall glyph: a font bitmap height over 9 overlaps the line above. Set height to 9 or less and redraw at that size.

BEYOND TEXTURES
- HUD icons and glyphs in chat, titles and boss bars, sounds, lang, models with elements, item definitions, armour as worn, GUI sprites (nine_slice), shaders: pack_asset. msc_status guide=pack has every format.
