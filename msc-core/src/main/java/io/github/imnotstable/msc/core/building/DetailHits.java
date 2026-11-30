package io.github.imnotstable.msc.core.building;

import io.github.imnotstable.msc.core.world.BlockNames;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the fittings (block entities and thin or partial blocks: lanterns, candles, signs, doors, ...) that a step
 * reshaping what is already there (weather, paint, smooth, erode) removed or moved, so the result can say so.
 */
final class DetailHits {
    private static final int POSITIONS = 5;
    // shortcut: matched by name words (not substrings: bedrock is not a bed), since the core has no block-entity list;
    // a new kind of fitting is one more word here.
    private static final List<String> DETAIL = List.of("candle", "lantern", "torch", "sign", "chest", "barrel",
            "furnace", "smoker", "shulker_box", "hopper", "dropper", "dispenser", "door", "button", "lever",
            "pressure_plate", "head", "skull", "banner", "bed", "flower_pot", "campfire", "chain", "bell", "brewing",
            "lectern", "anvil", "rod", "trapdoor");

    private record Hit(int x, int y, int z, String id) {
    }

    private final String label;
    private final Region box;
    private final Canvas.Lookup before;
    private final List<Hit> fittings = new ArrayList<>();

    private DetailHits(String label, Region box, Canvas.Lookup before) {
        this.label = label;
        this.box = box;
        this.before = before;
    }

    /** Whether {@code step} reshapes blocks that are already there, and so can reach fittings. */
    static boolean reshapes(Step step) {
        return step instanceof Step.Weather || step instanceof Step.Paint || step instanceof Step.Smooth || step instanceof Step.Erode;
    }

    static boolean detail(String state) {
        String id = Joins.id(state);
        if (BlockNames.isAir(state) || id.endsWith("sea_lantern")) {
            return false; // a full block
        }
        String words = "_" + id.substring(id.indexOf(':') + 1) + "_";
        return DETAIL.stream().anyMatch(w -> words.contains("_" + w + "_"));
    }

    /** Remember the fittings in the step's box as the canvas holds them now. */
    static DetailHits take(Canvas c, Step step, int number) throws InterruptedException {
        Region box = step.bounds();
        String label = "step " + number + " " + step.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        // One block wider each way than any of the three reads, so the step reuses this read of the world.
        Canvas.Lookup at = c.current(Detail.grow(box, 1));
        DetailHits h = new DetailHits(label, box, at);
        for (int y = box.min().y(); y <= box.max().y(); y++) {
            for (int z = box.min().z(); z <= box.max().z(); z++) {
                for (int x = box.min().x(); x <= box.max().x(); x++) {
                    String s = at.at(x, y, z);
                    if (detail(s)) {
                        h.fittings.add(new Hit(x, y, z, Joins.id(s)));
                    }
                }
            }
        }
        return h;
    }

    /** After the step is drawn: a line when it removed or moved fittings, else null. */
    String report(Canvas c) {
        // Not the Lookup taken before: planned() now holds the step's own changes.
        List<Hit> gone = new ArrayList<>();
        for (Hit f : fittings) {
            String now = c.planned(f.x(), f.y(), f.z());
            if (now != null && !detail(now)) {
                gone.add(f);
            }
        }
        if (gone.isEmpty()) {
            return null;
        }
        Map<String, Integer> appeared = new LinkedHashMap<>();
        for (int y = box.min().y(); y <= box.max().y(); y++) {
            for (int z = box.min().z(); z <= box.max().z(); z++) {
                for (int x = box.min().x(); x <= box.max().x(); x++) {
                    String now = c.planned(x, y, z);
                    if (now != null && detail(now) && !Joins.id(now).equals(Joins.id(before.at(x, y, z)))) {
                        appeared.merge(Joins.id(now), 1, Integer::sum);
                    }
                }
            }
        }
        // A fitting that is gone while another of its kind turned up in the box moved; the rest were removed.
        Map<String, List<String>> groups = new LinkedHashMap<>();
        Map<String, Integer> kinds = new LinkedHashMap<>();
        int shown = 0;
        for (Hit g : gone) {
            int left = appeared.getOrDefault(g.id(), 0);
            boolean moved = left > 0;
            appeared.put(g.id(), left - 1);
            String key = (moved ? "moved " : "removed ") + g.id().replace("minecraft:", "");
            kinds.merge(key, 1, Integer::sum);
            List<String> where = groups.computeIfAbsent(key, k -> new ArrayList<>());
            if (shown < POSITIONS) {
                where.add(g.x() + "," + g.y() + "," + g.z());
                shown++;
            }
        }
        List<String> parts = new ArrayList<>();
        kinds.forEach((key, n) -> {
            List<String> where = groups.get(key);
            String at = where.isEmpty() ? "" : " at " + String.join(" ", where);
            parts.add(key.replaceFirst(" ", " " + n + " ") + at);
        });
        return label + ": " + String.join("; ", parts) + (gone.size() > shown ? " (" + gone.size() + " fittings in all)" : "");
    }
}
