package io.github.imnotstable.msc.bench.report;

import io.github.imnotstable.msc.bench.check.CheckResult;
import io.github.imnotstable.msc.bench.run.RunRecord;
import io.github.imnotstable.msc.bench.run.ToolStats;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.ToLongFunction;

/**
 * Compares two runs' {@code results.jsonl} (ADR 0123 direction 3, ADR 0143): where the second run, "after", passes
 * less than the first, "before", and where its effort went instead (turns, tool calls per tool, time, cost).
 *
 * <p>Attempts are matched by task and mode, so two models' runs of the same tasks compare too; the model each side
 * used is shown per model, with a warning line when the two sides' models differ. A <b>regression</b> is a task and
 * mode both runs attempted whose pass rate fell, a check that passed in every before attempt and failed in an after
 * attempt, or a task and mode the before run attempted and the after run did not (an after run cut short by a usage
 * limit must not pass). Figures use the same rules as
 * {@link ReportWriter}: medians over the attempts that measured them, {@code -} when none did.
 *
 * @param markdown    the comparison, as Markdown
 * @param regressions how many regressions it lists
 */
public record RunDiff(String markdown, int regressions) {

    /** The model of an attempt whose agent reported none (it timed out or never started). */
    static final String NOT_REPORTED = "not reported";

    public static RunDiff compare(List<RunRecord> before, List<RunRecord> after) {
        Map<String, List<RunRecord>> a = group(before, RunDiff::key);
        Map<String, List<RunRecord>> b = group(after, RunDiff::key);
        Set<String> keys = new TreeSet<>(a.keySet());
        keys.addAll(b.keySet());

        StringBuilder md = new StringBuilder();
        md.append("## By model\n\n| Side | Model | Pass rate |\n| --- | --- | --- |\n");
        byModel(md, "before", before);
        byModel(md, "after", after);

        md.append("\n## By task\n\nEach cell is before → after (change). Turns, calls and time are medians.\n\n");
        md.append("| Task | Mode | Pass rate | Checks passed | Turns | Tool calls | Time | Cost |\n");
        md.append("| --- | --- | --- | --- | --- | --- | --- | --- |\n");
        List<String> regressions = new ArrayList<>();
        List<String> improvements = new ArrayList<>();
        List<String> unmatched = new ArrayList<>();
        StringBuilder tools = new StringBuilder();
        for (String key : keys) {
            List<RunRecord> x = a.getOrDefault(key, List.of());
            List<RunRecord> y = b.getOrDefault(key, List.of());
            RunRecord any = x.isEmpty() ? y.getFirst() : x.getFirst();
            String name = Markdown.text(any.task()) + " (" + Markdown.text(any.mode()) + ")";
            if (x.isEmpty() || y.isEmpty()) {
                if (y.isEmpty()) {
                    regressions.add("- " + name + ": ran before, missing after (the after run stopped early or left "
                            + "it out)");
                } else {
                    unmatched.add("- " + name + ": only after");
                }
                continue;
            }
            md.append("| ").append(Markdown.text(any.task())).append(" | ").append(Markdown.text(any.mode()))
                    .append(" | ").append(passes(x)).append(" → ").append(passes(y))
                    .append(" | ").append(checkShare(x)).append(" → ").append(checkShare(y))
                    .append(" | ").append(change(ReportWriter.measured(x), ReportWriter.measured(y),
                            r -> r.agent().turns(), String::valueOf))
                    .append(" | ").append(change(ReportWriter.started(x), ReportWriter.started(y),
                            r -> r.tools().calls(), String::valueOf))
                    .append(" | ").append(change(ReportWriter.started(x), ReportWriter.started(y), RunRecord::wallMs,
                            ms -> Math.round(ms / 1000.0) + "s"))
                    .append(" | ").append(cost(x)).append(" → ").append(cost(y)).append(" |\n");
            double rateX = rate(x);
            double rateY = rate(y);
            if (rateY < rateX) {
                regressions.add("- " + name + ": pass rate " + passes(x) + " → " + passes(y));
            } else if (rateY > rateX) {
                improvements.add("- " + name + ": pass rate " + passes(x) + " → " + passes(y));
            }
            for (String check : newlyFailing(x, y)) {
                regressions.add("- " + name + ": check " + Markdown.text(check) + " passed in every before attempt, "
                        + "failed after");
            }
            toolChanges(tools, name, x, y);
        }

        section(md, "Regressions", regressions, "None.");
        section(md, "Improvements", improvements, "None.");
        if (!unmatched.isEmpty()) {
            section(md, "Only in the after run", unmatched, "");
        }
        md.append("\n## Tool calls per attempt\n\nTools whose calls per attempt changed, biggest change first: "
                + "where the effort moved.\n\n");
        md.append(tools.isEmpty() ? "No change.\n" : tools);
        String head = "# Run comparison\n\nBefore: " + before.size() + " attempts, " + models(before) + ". After: "
                + after.size() + " attempts, " + models(after) + ". Regressions: " + regressions.size() + ".\n\n";
        if (!modelSet(before).equals(modelSet(after))) {
            head += "Models differ: before " + models(before) + ", after " + models(after)
                    + "; a change may be the model, not your edit.\n\n";
        }
        return new RunDiff(head + md, regressions.size());
    }

    private static String key(RunRecord r) {
        return r.task() + "\u0000" + r.mode();
    }

    private static <K> Map<K, List<RunRecord>> group(List<RunRecord> records, Function<RunRecord, K> key) {
        Map<K, List<RunRecord>> out = new LinkedHashMap<>();
        for (RunRecord r : records) {
            out.computeIfAbsent(key.apply(r), k -> new ArrayList<>()).add(r);
        }
        return out;
    }

    private static String model(RunRecord r) {
        return r.agent().model().isBlank() ? NOT_REPORTED : r.agent().model();
    }

    /** The models the agents reported; attempts that reported none do not count. */
    private static Set<String> modelSet(List<RunRecord> runs) {
        Set<String> names = new TreeSet<>();
        runs.stream().map(r -> r.agent().model()).filter(m -> !m.isBlank()).forEach(names::add);
        return names;
    }

    private static String models(List<RunRecord> runs) {
        Set<String> names = new LinkedHashSet<>();
        runs.forEach(r -> names.add(Markdown.text(model(r))));
        return names.isEmpty() ? "no models" : String.join(", ", names);
    }

    private static void byModel(StringBuilder md, String side, List<RunRecord> runs) {
        group(runs, RunDiff::model).forEach((model, list) -> md.append("| ").append(side).append(" | ")
                .append(Markdown.text(model)).append(" | ").append(passes(list)).append(" |\n"));
    }

    private static double rate(List<RunRecord> runs) {
        return (double) runs.stream().filter(RunRecord::passed).count() / runs.size();
    }

    private static String passes(List<RunRecord> runs) {
        return runs.stream().filter(RunRecord::passed).count() + "/" + runs.size();
    }

    private static String checkShare(List<RunRecord> runs) {
        long all = runs.stream().mapToLong(r -> r.checks().size()).sum();
        return runs.stream().mapToLong(RunRecord::checksPassed).sum() + "/" + all;
    }

    private static String cost(List<RunRecord> runs) {
        List<RunRecord> measured = ReportWriter.measured(runs);
        return measured.isEmpty() ? "-" : String.format(Locale.ROOT, "$%.2f",
                measured.stream().mapToDouble(r -> r.agent().costUsd()).sum());
    }

    /** {@code before → after (±n%)} of the medians, {@code -} for a side no attempt measured. */
    private static String change(List<RunRecord> x, List<RunRecord> y, ToLongFunction<RunRecord> metric,
            LongFunction<String> shown) {
        String from = x.isEmpty() ? "-" : shown.apply(ReportWriter.median(x, metric));
        String to = y.isEmpty() ? "-" : shown.apply(ReportWriter.median(y, metric));
        long mx = x.isEmpty() ? 0 : ReportWriter.median(x, metric);
        String pct = x.isEmpty() || y.isEmpty() || mx == 0 ? ""
                : String.format(Locale.ROOT, " (%+.0f%%)", 100.0 * (ReportWriter.median(y, metric) - mx) / mx);
        return from + " → " + to + pct;
    }

    /** Checks that passed in every before attempt that ran them and failed in at least one after attempt. */
    static Set<String> newlyFailing(List<RunRecord> before, List<RunRecord> after) {
        Set<String> alwaysPassed = new TreeSet<>();
        Set<String> everFailed = new TreeSet<>();
        for (RunRecord r : before) {
            for (CheckResult c : r.checks()) {
                (c.passed() ? alwaysPassed : everFailed).add(c.name());
            }
        }
        alwaysPassed.removeAll(everFailed);
        Set<String> out = new TreeSet<>();
        after.forEach(r -> r.checks().stream().filter(c -> !c.passed() && alwaysPassed.contains(c.name()))
                .forEach(c -> out.add(c.name())));
        return out;
    }

    /** Calls per attempt that started the agent, as the Tool calls column counts them. */
    private static void toolChanges(StringBuilder md, String name, List<RunRecord> before, List<RunRecord> after) {
        List<RunRecord> x = ReportWriter.started(before);
        List<RunRecord> y = ReportWriter.started(after);
        if (x.isEmpty() || y.isEmpty()) {
            return;
        }
        Map<String, ToolStats.PerTool> tx = ToolStats.sumPerTool(x.stream().map(RunRecord::tools).toList());
        Map<String, ToolStats.PerTool> ty = ToolStats.sumPerTool(y.stream().map(RunRecord::tools).toList());
        Set<String> tools = new TreeSet<>(tx.keySet());
        tools.addAll(ty.keySet());
        record Row(String tool, double from, double to) {
        }
        List<Row> rows = new ArrayList<>();
        for (String tool : tools) {
            double from = callsOf(tx, tool) / (double) x.size();
            double to = callsOf(ty, tool) / (double) y.size();
            if (from != to) {
                rows.add(new Row(tool, from, to));
            }
        }
        if (rows.isEmpty()) {
            return;
        }
        rows.sort(Comparator.comparingDouble((Row r) -> -Math.abs(r.to() - r.from())).thenComparing(Row::tool));
        md.append("- ").append(name).append(": ").append(String.join(", ", rows.stream()
                .map(r -> String.format(Locale.ROOT, "%s %.1f → %.1f", Markdown.text(r.tool()), r.from(), r.to()))
                .toList())).append('\n');
    }

    private static int callsOf(Map<String, ToolStats.PerTool> tools, String tool) {
        ToolStats.PerTool t = tools.get(tool);
        return t == null ? 0 : t.calls();
    }

    private static void section(StringBuilder md, String title, List<String> lines, String none) {
        md.append("\n## ").append(title).append("\n\n");
        md.append(lines.isEmpty() ? none + "\n" : String.join("\n", lines) + "\n");
    }
}
