package io.github.imnotstable.msc.core.world;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reviews that failed and were not passed since, for this session (ADR 0084): msc_status and dev_cycle name them, so
 * an agent cannot end a run on a review it read and left failing. Only a passing review of the same region clears
 * a failed one (ADR 0095), and an edit after a pass reopens it (ADR 0096).
 */
public final class OpenReviews {
    private static final Pattern FIX = Pattern.compile("(?:fix first: |; )\\d+\\) ([^:;]+):");
    private static final int SHOWN = 6;

    private final Map<Region, List<String>> open = new LinkedHashMap<>();
    private final java.util.Set<Region> passed = new java.util.LinkedHashSet<>();
    /** Built areas no review has looked at yet, with the blocks placed in each (ADR 0109). */
    private final Map<Region, Integer> unreviewed = new LinkedHashMap<>();

    /** Blocks placed in one area before it counts as a build that needs a review (a sign or a lamp does not). */
    static final int UNREVIEWED_BLOCKS = 150;

    /** Failing reviews of one region in a row, with the same findings and no better numbers, that make a stall. */
    public static final int STALL = 3;
    /**
     * The number a finding opens with ("bare base: 72%", "floating: 80 blocks"): lower is better. Counting only
     * percentages called a village's fields stalled while its floating blocks went 80, 20, 3 (ADR 0119).
     */
    private static final Pattern PERCENT = Pattern.compile("(?:fix first: |; )\\d+\\) [^:;]+: (\\d+)");
    /** Failing texture and pack reviews (ADR 0131). */
    private final Map<String, List<String>> textures = new LinkedHashMap<>();
    private final Map<Region, int[]> streaks = new java.util.HashMap<>();
    private final Map<Region, List<String>> lastFixes = new java.util.HashMap<>();

    /**
     * Records a review (as {@link #record}) and returns a stall warning, or empty: the region failed {@link #STALL}
     * times in a row with the same findings and no finding's percentage lower. Run 34 got "bare base" 45 times and
     * rebuilt the same walls each time; nothing said it was going in circles (ADR 0117).
     */
    public synchronized String recordAndCheck(Region region, String review) {
        record(region, review);
        List<String> fixes = fixes(review);
        if (fixes.isEmpty()) {
            streaks.remove(region);
            lastFixes.remove(region);
            return "";
        }
        int score = 0;
        Matcher m = PERCENT.matcher(review.substring(Math.max(0, review.indexOf("\nfix first: ") + 1)));
        while (m.find()) {
            score += Integer.parseInt(m.group(1));
        }
        int[] s = streaks.get(region);
        boolean same = s != null && fixes.equals(lastFixes.get(region)) && score >= s[1];
        s = same ? new int[] {s[0] + 1, score} : new int[] {1, score};
        streaks.put(region, s);
        lastFixes.put(region, fixes);
        if (s[0] < STALL) {
            return "";
        }
        return "STALLED: this region has failed " + s[0] + " reviews in a row on the same findings ("
                + String.join(", ", fixes) + ") with no number better. Repeating the same edits will not change it: "
                + "do exactly what the fix names, at the place it gives, with a different step than before; if that "
                + "cannot work, stop, say so in your report, and move on.";
    }

    /** What the last review of a region saw (ADR 0119): a fingerprint of its blocks, and the review it gave. */
    private record Seen(long print, boolean devFloor, String review) {
    }

    /** A passed region with the fingerprint and floor it passed with (ADR 0119). */
    public record Passed(Region region, long print, boolean devFloor) {
    }

    /**
     * The passed regions an edit in {@code box} touches whose blocks this session fingerprinted: the builder reads them
     * after the edit and keeps the pass of each whose blocks did not change ({@link #edited(Region, int, Set)}).
     * {@code box} null: every passed region, for an edit MSC cannot locate (ADR 0130).
     */
    public synchronized List<Passed> touched(Region box) {
        List<Passed> out = new ArrayList<>();
        for (Region r : passed) {
            Seen s = seen.get(r);
            if (s != null && (box == null || overlaps(r, box))) {
                out.add(new Passed(r, s.print(), s.devFloor()));
            }
        }
        return out;
    }

    private static boolean overlaps(Region r, Region box) {
        return r.world().equals(box.world()) && r.min().x() <= box.max().x() && box.min().x() <= r.max().x()
                && r.min().y() <= box.max().y() && box.min().y() <= r.max().y()
                && r.min().z() <= box.max().z() && box.min().z() <= r.max().z();
    }

    private final Map<Region, Seen> seen = new java.util.HashMap<>();

    /**
     * A review as the tools give it (ADR 0119): {@code review} is the full review, kept for the ledger; {@code text}
     * is what the agent reads; {@code stall} is the {@code STALLED: } line for stalls.jsonl, or empty.
     */
    public record Checked(String review, String text, String stall) {
    }

    /**
     * Reviews {@code grid}, the blocks of {@code region}, with {@code reviewer}, unless no block there changed since the
     * last review of the same region: then the answer is that review again, in a few lines, and the agent is told so.
     * In the village benchmark 9-23% of a run's calls were wasted, mostly reviews of regions that had not changed since
     * their last review, each answered in full again (ADR 0119). A second failing review in a row with the same
     * findings and no better number says so at once, before the third makes a stall (ADR 0117).
     */
    public synchronized Checked review(Region region, BlockGrid grid, boolean devFloor,
            java.util.function.Supplier<String> reviewer) {
        long print = print(grid, devFloor);
        Seen last = seen.get(region);
        if (last != null && last.print() == print) {
            record(region, last.review());
            return new Checked(last.review(), unchanged(last.review()), "");
        }
        String review = reviewer.get();
        seen.put(region, new Seen(print, devFloor, review));
        String stall = recordAndCheck(region, review);
        // Blocks changed, but not what the review judges (landscaping around a house): the same answer again, short.
        // Final sweeps of the village runs re-read whole identical passing reviews this way (ADR 0122). A failing one keeps
        // its full text and the SAME FINDINGS line.
        if (last != null && review.equals(last.review()) && fixes(review).isEmpty()) {
            return new Checked(review, unchanged(review, "SAME RESULT: blocks here changed since your last review of "
                    + "this region, but nothing it judges, so the answer is the same. "), "");
        }
        int[] streak = streaks.get(region);
        String same = stall.isEmpty() && streak != null && streak[0] == STALL - 1
                ? "SAME FINDINGS: the edits since your last review of this region left the same findings ("
                + String.join(", ", lastFixes.get(region)) + ") and no number better. Do what the fix names, at the "
                + "place it gives, before reviewing again.\n"
                : "";
        return new Checked(review, same + review, stall);
    }

    /** The short answer for a region whose blocks are the same as at its last review (ADR 0119). */
    static String unchanged(String review) {
        return unchanged(review, "UNCHANGED: no block in this region changed since your last review of it, so the "
                + "answer is the same. ");
    }

    static String unchanged(String review, String head) {
        List<String> fixes = fixes(review);
        if (fixes.isEmpty()) {
            return head + "It passed and still passes (no number below the bar): nothing more to check here, move on.";
        }
        String verdict = review.lines().filter(l -> l.startsWith("verdict: ")).findFirst().orElse("verdict: NOT DONE");
        String fix = review.substring(review.indexOf("\nfix first: ") + 1).lines().findFirst().orElse("");
        return head + "Reviewing again before an edit there gives this answer again.\n" + verdict + "\n" + fix;
    }

    /** A fingerprint of a grid's blocks, in order, and of the floor it was judged on: equal grids, equal prints. */
    public static long print(BlockGrid grid, boolean devFloor) {
        long[] states = new long[grid.palette().size()];
        for (int i = 0; i < states.length; i++) {
            long h = 0xcbf29ce484222325L;
            for (char c : grid.palette().get(i).toCharArray()) {
                h = (h ^ c) * 0x100000001b3L;
            }
            states[i] = h;
        }
        long h = devFloor ? 0x9E3779B97F4A7C15L : 0x632BE59BD9B4E019L;
        for (int b : grid.blocks()) {
            h = Long.rotateLeft(h ^ (b < 0 ? 0x5bd1e995L : states[b]), 27) * 0x9E3779B97F4A7C15L + 0x165667B19E3779F9L;
        }
        return h ^ grid.blocks().length;
    }

    /** Records a review's text for its region: failed when it has fixes, else passed. */
    public synchronized void record(Region region, String review) {
        // Only a review of the same region settles it: run 8 widened failing regions a block at a time until a
        // wider one passed (ADR 0095).
        open.remove(region);
        passed.remove(region);
        unreviewed.keySet().removeIf(b -> b.world().equals(region.world())
                && region.contains((b.min().x() + b.max().x()) / 2, (b.min().y() + b.max().y()) / 2,
                (b.min().z() + b.max().z()) / 2));
        List<String> fixes = fixes(review);
        if (!fixes.isEmpty()) {
            open.put(region, fixes);
        } else {
            passed.add(region);
        }
    }

    /**
     * A build edit in {@code box}: a passed review it touches no longer holds and is listed until reviewed again. Run
     * 9 landscaped its whole town after reviewing each house, and two houses no longer passed (ADR 0096).
     */
    public synchronized void edited(Region box) {
        edited(box, 0);
    }

    /**
     * The same, with the blocks the edit changed: areas built nearby merge, and one with {@link #UNREVIEWED_BLOCKS}+
     * blocks that no later review covers is listed as never reviewed. Sonnet 5.5 built a dock and reported done
     * without ever reviewing it (ADR 0109).
     */
    public synchronized void edited(Region box, int changed) {
        edited(box, changed, Set.of());
    }

    /**
     * The same, keeping the passes of {@code same}: passed regions the edit's box touched whose blocks are as they
     * were when they passed. Sonnet 5.5 landscaped around a village and re-reviewed all ten houses, unchanged, three
     * times over, because the box of the landscaping reopened every house it overlapped (ADR 0119).
     */
    public synchronized void edited(Region box, int changed, Set<Region> same) {
        // An edit inside a region already reviewed is tracked there (failing, or edited since it passed): listing it
        // again as never reviewed told Sonnet 5.5 its own fixes were unreviewed, 42 times in one town (ADR 0109).
        if (reviewed(box)) {
            changed = 0;
        }
        Region area = box;
        int blocks = changed;
        for (boolean merged = true; merged; ) {
            merged = false;
            for (Map.Entry<Region, Integer> e : unreviewed.entrySet()) {
                Region u = e.getKey();
                // Touching edits are one build; a gap between them makes separate builds, each reviewed on its own.
                if (near(u, area, 1)) {
                    area = Region.of(area.world(), Math.min(u.min().x(), area.min().x()), Math.min(u.min().y(),
                            area.min().y()), Math.min(u.min().z(), area.min().z()), Math.max(u.max().x(), area.max().x()),
                            Math.max(u.max().y(), area.max().y()), Math.max(u.max().z(), area.max().z()));
                    blocks += e.getValue();
                    unreviewed.remove(u);
                    merged = true;
                    break;
                }
            }
        }
        if (blocks > 0) {
            unreviewed.put(area, blocks);
        }
        reopen(box, same);
    }

    /**
     * Passed regions in {@code box} (null: anywhere) that are not in {@code same} reopen as edited since they passed: a
     * change MSC did not place itself (a console command, an undo, a backup restored) touched them (ADR 0130).
     */
    public synchronized void reopen(Region box, Set<Region> same) {
        for (java.util.Iterator<Region> it = passed.iterator(); it.hasNext(); ) {
            Region r = it.next();
            if ((box == null || overlaps(r, box)) && !same.contains(r)) {
                it.remove();
                open.put(r, List.of("edited since it passed"));
            }
        }
    }

    /**
     * An undo or a restored backup changed {@code box} (null: anywhere): a failing region there is no longer what its
     * review judged, so it says so and asks for a review again, which settles it (an emptied area passes) (ADR 0130).
     */
    public synchronized void undone(Region box) {
        // A build never reviewed and now undone is gone, not waiting for a review.
        unreviewed.keySet().removeIf(u -> box == null || u.world().equals(box.world()) && box.contains(u.min().x(),
                u.min().y(), u.min().z()) && box.contains(u.max().x(), u.max().y(), u.max().z()));
        open.replaceAll((r, fixes) -> box == null || overlaps(r, box)
                ? List.of("changed by an undo or backup since it failed: review it again") : fixes);
    }

    /**
     * Failing regions saved by an earlier session (the ledger, ADR 0113), open again so a restarted core keeps the
     * gate and the failing count (ADR 0130). A region this session already reviewed keeps this session's result.
     */
    public synchronized void restore(Map<Region, List<String>> failing) {
        failing.forEach((r, fixes) -> {
            if (!passed.contains(r)) {
                open.putIfAbsent(r, List.copyOf(fixes));
            }
        });
    }

    /** Drops every review of {@code world}: world_create removed it, so its failing reviews can never be fixed. */
    public synchronized void forget(String world) {
        open.keySet().removeIf(r -> r.world().equals(world));
        passed.removeIf(r -> r.world().equals(world));
        unreviewed.keySet().removeIf(r -> r.world().equals(world));
    }

    private boolean reviewed(Region box) {
        int x = (box.min().x() + box.max().x()) / 2;
        int y = (box.min().y() + box.max().y()) / 2;
        int z = (box.min().z() + box.max().z()) / 2;
        return java.util.stream.Stream.concat(open.keySet().stream(), passed.stream())
                .anyMatch(r -> r.world().equals(box.world()) && r.contains(x, y, z));
    }

    private static boolean near(Region a, Region b, int gap) {
        return a.world().equals(b.world()) && a.min().x() <= b.max().x() + gap && b.min().x() <= a.max().x() + gap
                && a.min().y() <= b.max().y() + gap && b.min().y() <= a.max().y() + gap
                && a.min().z() <= b.max().z() + gap && b.min().z() <= a.max().z() + gap;
    }

    private List<Region> neverReviewed() {
        return unreviewed.entrySet().stream().filter(e -> e.getValue() >= UNREVIEWED_BLOCKS).map(Map.Entry::getKey)
                .toList();
    }

    /** The short names of a review's fixes ("bare base", "empty rooms"), in its order; empty when it passed. */
    static List<String> fixes(String review) {
        int at = review.indexOf("\nfix first: ");
        List<String> out = new ArrayList<>();
        if (at < 0) {
            return out;
        }
        Matcher m = FIX.matcher(review.substring(at + 1));
        while (m.find()) {
            out.add(m.group(1).trim());
        }
        return out;
    }

    /**
     * One short line for results of other tools ("2 reviews still failing (msc_status lists them)"), or empty: run 13's
     * agent read the full list at the end of dev_cycle four times and reported done without it (ADR 0105).
     */
    public synchronized String count() {
        int never = neverReviewed().size();
        String packs = textures.isEmpty() ? "" : textures.size() + (textures.size() == 1 ? " texture or pack review"
                : " texture or pack reviews") + " still failing";
        if (open.isEmpty() && never == 0) {
            return packs.isEmpty() ? "" : packs + " (msc_status lists them): the work is not done";
        }
        String failing = open.size() + (open.size() == 1 ? " review" : " reviews") + " still failing";
        String unseen = never + (never == 1 ? " build" : " builds") + " never reviewed";
        return (never == 0 ? failing : open.isEmpty() ? unseen : failing + ", " + unseen)
                + (packs.isEmpty() ? "" : ", " + packs) + " (msc_status lists them): the work is not done";
    }

    /** Failing reviews at which building elsewhere stops until one is fixed (ADR 0108). */
    public static final int GATE = 3;

    /**
     * Why a build in {@code box} may not go ahead, or null: with {@link #GATE} or more reviews failing, only builds
     * that touch a failing region (fixing it) are allowed. Codex runs 13-18 read every failing review and moved on to
     * new builds; Gemini runs fixed theirs (ADR 0108). {@code box} null: a change MSC cannot locate, which is refused
     * while the gate holds (ADR 0130).
     */
    public synchronized String gate(Region box) {
        if (open.size() < GATE) {
            return null;
        }
        for (Region r : open.keySet()) {
            if (box != null && overlaps(r, box)) {
                return null;
            }
        }
        return "nothing placed: " + open.size() + " reviews still fail, so no new build starts until they are fixed. "
                + "build_batch (or a server_command fill, setblock or clone at absolute coordinates) inside a failing "
                + "region works (that is the fix), then world_summary review=true on the same region:\n" + line().substring(line().indexOf('\n') + 1);
    }

    /** One line per failing review, or empty when none is open. */
    public synchronized String line() {
        List<Region> never = neverReviewed();
        if (open.isEmpty() && never.isEmpty()) {
            return textureLines();
        }
        StringBuilder out = new StringBuilder(open.isEmpty() ? "builds never reviewed (" + never.size() + "; the work "
                + "is not done until each is reviewed and passes):" : "reviews still failing (" + open.size() + "; the "
                + "work is not done until each passes: fix, then world_summary review=true on the same region):");
        for (Region r : never) {
            out.append("\n- ").append(show(r)).append(": never reviewed (").append(unreviewed.get(r))
                    .append(" blocks placed): world_summary review=true on it");
        }
        int shown = 0;
        for (Map.Entry<Region, List<String>> e : open.entrySet()) {
            if (shown++ == SHOWN) {
                out.append("\n- ").append(open.size() - SHOWN).append(" more");
                break;
            }
            out.append("\n- ").append(show(e.getKey())).append(": ").append(String.join(", ", e.getValue()));
        }
        // The batched call, ready to copy: Sonnet re-checked fixes one region per turn even with the option documented,
        // and each turn re-reads the whole conversation (ADR 0124).
        List<Region> all = new ArrayList<>(never);
        all.addAll(open.keySet());
        String world = all.get(0).world();
        List<String> same = all.stream().filter(r -> r.world().equals(world)).limit(SHOWN)
                .map(r -> show(r).substring(world.length() + 1)).toList();
        if (same.size() > 1) {
            out.append("\nre-check them in one call: world_summary world=").append(world).append(" region=\"")
                    .append(String.join("; ", same)).append("\" review=true");
        }
        String packs = textureLines();
        return packs.isEmpty() ? out.toString() : out.append('\n').append(packs).toString();
    }

    /**
     * Texture and pack reviews still failing (ADR 0131), by what they judged ("texture msc:item/ruby", "pack"). List
     * only: they never close the build gate. An empty {@code fixes} passes the review.
     */
    public synchronized void recordTexture(String what, List<String> fixes) {
        if (fixes.isEmpty()) {
            textures.remove(what);
        } else {
            textures.put(what, List.copyOf(fixes));
        }
    }

    /** A review of the whole pack settles every texture review at once: only {@code failing} stays open. */
    public synchronized void replaceTextures(Map<String, List<String>> failing) {
        textures.clear();
        failing.forEach(this::recordTexture);
    }

    private String textureLines() {
        if (textures.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder("texture and pack reviews still failing (" + textures.size() + "; fix, "
                + "then texture_view and pack check=true):");
        textures.entrySet().stream().limit(SHOWN).forEach(e -> out.append("\n- ").append(e.getKey()).append(": ")
                .append(String.join(", ", e.getValue())));
        if (textures.size() > SHOWN) {
            out.append("\n- ").append(textures.size() - SHOWN).append(" more");
        }
        return out.toString();
    }

    private static String show(Region r) {
        return r.world() + " " + r.min().x() + "," + r.min().y() + "," + r.min().z() + " " + r.max().x() + ","
                + r.max().y() + "," + r.max().z();
    }
}
