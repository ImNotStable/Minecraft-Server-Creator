package io.github.imnotstable.msc.core.world;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * A build review as data (ADR 0145). The tools print {@link #render()}; the open reviews, the ledger and the tour read
 * the fields, so rewording a review cannot break the stall check, the tour stops or the ledger.
 *
 * @param header  the first line ("review: 120 blocks, 9 types: ...")
 * @param numbers the lines of numbers under it, the land's included, or empty
 * @param verdict "verdict: NOT DONE, ..." (ADR 0084), the pass line, or empty when there was nothing to judge
 * @param fixes   the findings, in the order the review lists them; empty when it passed
 * @param guides  the guide sections that teach the fixes, each once (ADR 0135), or empty
 */
public record Review(String header, String numbers, String verdict, List<Fix> fixes, String guides) {
    static final String PASS = "no number below the bar; now judge the render: silhouette, story, scale";

    public Review {
        fixes = List.copyOf(fixes);
    }

    /**
     * The review of {@code text} (its header, then lines of numbers) with {@code fixes}. With none it passes, except
     * when nothing was {@code built} and there are no numbers: then there was nothing to judge and it has no verdict.
     */
    public static Review of(String text, List<String> fixes, boolean built) {
        int nl = text.indexOf('\n');
        String header = nl < 0 ? text : text.substring(0, nl);
        String numbers = nl < 0 ? "" : text.substring(nl + 1);
        List<Fix> list = fixes.stream().map(Fix::of).toList();
        // A plain verdict first: agents read "fix first" as advice and called failing builds done (ADR 0084).
        String verdict = !list.isEmpty()
                ? "verdict: NOT DONE, " + list.size() + (list.size() == 1 ? " check" : " checks") + " below the bar"
                : built || !numbers.isEmpty() ? PASS : "";
        // Each section once, at the end: a fix line that named its own section cost tokens on every review.
        String guides = list.stream().map(f -> BuildReview.guideFor(f.text())).distinct()
                .collect(Collectors.joining(", "));
        return new Review(header, numbers, verdict, list, guides);
    }

    /** The review as the tools print it. */
    public String render() {
        StringBuilder out = new StringBuilder(header);
        for (String part : new String[] {numbers, verdict}) {
            if (!part.isEmpty()) {
                out.append('\n').append(part);
            }
        }
        return fixes.isEmpty() ? out.toString() : out.append('\n').append(fixLine()).append("\nguides: ").append(guides)
                .toString();
    }

    /** "fix first: 1) ...; 2) ...; then review this region again", or empty when it passed. */
    public String fixLine() {
        if (fixes.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder("fix first:");
        for (int i = 0; i < fixes.size(); i++) {
            out.append(i == 0 ? " " : "; ").append(i + 1).append(") ").append(fixes.get(i).text());
        }
        return out.append("; then review this region again").toString();
    }

    public boolean passed() {
        return fixes.isEmpty();
    }

    /** The fixes' short names ("bare base", "empty rooms"), in order. */
    public List<String> labels() {
        return fixes.stream().map(Fix::label).toList();
    }

    /**
     * The sum of the numbers the fixes open with ("bare base: 72%", "floating: 80 blocks"): lower is better. Counting
     * only percentages called a village's fields stalled while its floating blocks went 80, 20, 3 (ADR 0119).
     */
    public int score() {
        return fixes.stream().mapToInt(f -> f.value() == null ? 0 : f.value()).sum();
    }

    /**
     * One finding.
     *
     * @param label   its short name, the text before its first colon ("bare base")
     * @param value   the number right after the label ("bare base: 72%" is 72), or null
     * @param firstAt where it was first seen ("x,y,z", from "(first at x,y,z)"), or null
     * @param text    the whole finding as the review prints it
     */
    public record Fix(String label, Integer value, String firstAt, String text) {
        private static final Pattern VALUE = Pattern.compile(": (\\d+)");
        private static final Pattern FIRST_AT = Pattern.compile("\\(first at (-?\\d+,-?\\d+,-?\\d+)\\)");

        /** The fields of one finding, read from its own text as the review is built, never from the whole review. */
        static Fix of(String text) {
            int colon = text.indexOf(':');
            Matcher value = VALUE.matcher(text);
            Matcher at = FIRST_AT.matcher(text);
            return new Fix((colon < 0 ? text : text.substring(0, colon)).trim(),
                    colon >= 0 && value.find(colon) && value.start() == colon ? Integer.valueOf(value.group(1)) : null,
                    at.find() ? at.group(1) : null, text);
        }
    }
}
