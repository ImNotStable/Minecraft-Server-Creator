package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.core.Core;
import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.SetupCheck;
import io.github.imnotstable.msc.core.agent.AgentHub;
import io.github.imnotstable.msc.core.metrics.ToolLog;
import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.server.ServerManager;
import io.github.imnotstable.msc.core.server.WorkspaceProjects;
import io.github.imnotstable.msc.core.tool.Budget;
import io.github.imnotstable.msc.core.tool.Schema;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.core.tool.ToolRegistry;
import io.github.imnotstable.msc.core.world.BuildLedger;
import io.github.imnotstable.msc.core.world.GameObjectives;
import io.github.imnotstable.msc.core.world.SourceReview;
import io.github.imnotstable.msc.protocol.transport.CoreServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Health and usage tools. */
public final class MetaTools {
    /** The guides msc_status guide= serves (ADR 0068): read on demand, so they cost nothing until needed. */
    static final List<String> GUIDES = List.of("build", "textures", "pack", "ux", "atmosphere", "game");

    private MetaTools() {
    }

    /** A guide page's size: the result cap less room for the line that points to the next page. */
    static final int GUIDE_PAGE_CHARS = Budget.DEFAULT_CHARS - 200;

    static String guide(String topic) {
        return guide(topic, 1);
    }

    /**
     * Page {@code page} of a guide (ADR 0081). A guide longer than a result's cap is cut into pages at its section
     * headings (an upper-case line after a blank one), never mid-section, so no part is cut off unseen: each page but
     * the last ends by naming the next.
     */
    static String guide(String topic, int page) {
        return guide(topic, page, null);
    }

    /** A section's name: its heading up to the first " (" or colon, e.g. "DETAIL PASS" (ADR 0135). */
    static String sectionName(String section) {
        String head = section.lines().findFirst().orElse("");
        return head.split(" \\(|:", 2)[0].strip();
    }

    /** One section of a guide by name (case-insensitive), or the names in one line when none matches. */
    static String guide(String topic, int page, String name) {
        if (!GUIDES.contains(topic)) {
            throw new ToolException("guide is one of " + String.join(", ", GUIDES) + ", not \"" + topic + "\"");
        }
        String text;
        try (InputStream in = MetaTools.class.getResourceAsStream("/io/github/imnotstable/msc/core/guides/" + topic + ".md")) {
            text = new String(Objects.requireNonNull(in, topic).readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n").strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        String[] sections = text.split("\n\n(?=[A-Z]{2}[A-Z ]*(?:[ (:][^\n]*)?\n)");
        if (name != null) {
            for (String section : sections) {
                if (sectionName(section).equalsIgnoreCase(name.strip())) {
                    return section;
                }
            }
            // A step name is not a section: point at the section whose bullet starts with it, else mentions it (MSC-115).
            String word = java.util.regex.Pattern.quote(name.strip());
            for (String lead : name.isBlank() ? new String[0] : new String[] {"(?m)^- " + word + "[ :]", "(?m)^- .*\\b" + word + "\\b"}) {
                java.util.regex.Pattern bullet = java.util.regex.Pattern.compile(lead, java.util.regex.Pattern.CASE_INSENSITIVE);
                for (String section : sections) {
                    if (bullet.matcher(section).find()) {
                        return name.strip() + " is not a section; it is in " + sectionName(section) + ":\n\n" + section;
                    }
                }
            }
            throw new ToolException("no section \"" + name + "\" in the " + topic + " guide; sections: "
                    + java.util.Arrays.stream(sections).map(MetaTools::sectionName)
                            .collect(java.util.stream.Collectors.joining(", ")));
        }
        List<String> pages = new java.util.ArrayList<>();
        List<List<String>> pageNames = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        List<String> names = new java.util.ArrayList<>();
        for (String section : sections) {
            if (!current.isEmpty() && current.length() + 2 + section.length() > GUIDE_PAGE_CHARS) {
                pages.add(current.toString());
                pageNames.add(names);
                current.setLength(0);
                names = new java.util.ArrayList<>();
            }
            current.append(current.isEmpty() ? "" : "\n\n").append(section);
            names.add(sectionName(section));
        }
        pages.add(current.toString());
        pageNames.add(names);
        if (page > pages.size()) {
            throw new ToolException("the " + topic + " guide has " + pages.size() + (pages.size() == 1 ? " page" : " pages"));
        }
        String out = pages.get(page - 1);
        return page < pages.size()
                ? out + "\n\n[page " + page + " of " + pages.size() + "; next: msc_status guide=" + topic + " page=" + (page + 1) + " (has "
                        + String.join(", ", pageNames.get(page)) + "), or section=<name> for one]"
                : out;
    }

    /**
     * How msc_status and msc_workspace name a workspace whose bench is closed: a switch failed and could not reopen
     * it, so no workspace is open until a switch opens one (#727).
     */
    public static String closedWorkspace(Path workspace) {
        return "none open (" + workspace + " was closed; msc_workspace path=" + workspace + " opens it again)";
    }

    public static void register(ToolRegistry registry, CoreConfig config, AgentHub hub, ServerManager server,
                                ToolLog log, ApiTools api, BooleanSupplier closed, Supplier<String> openReviews,
                                BuildLedger ledger, GameObjectives objectives) {
        registry.add("msc_status", "Where things stand: workspace, platform, server, agent, API index. "
                        + "stats, guide, plan, builds, source and objectives each give their own result instead.",
                Schema.of().opt("stats", "boolean", "This session's calls, errors, time and result tokens per tool")
                        .opt("guide", "string", String.join(", ", GUIDES))
                        .range("page", 1, 20, "Guide page")
                        .opt("section", "string", "With guide: one section, by name")
                        .opt("plan", "strings", "Save the site plan before building: a line for the site, then \"name: ...\" per "
                                + "build (guide=build). Kept in the build ledger")
                        .opt("builds", "boolean", "List the build ledger: plan, each reviewed build, planned ones not yet built")
                        .opt("source", "boolean", "Review src/main/java as dev_cycle does, without a build")
                        .opt("objectives", "strings", "Game objectives player_test checks, \"name: check\" per line; "
                                + "see guide=game"),
                args -> {
                    List<String> givenModes = new java.util.ArrayList<>();
                    for (String mode : List.of("guide", "plan", "objectives")) {
                        if (args.has(mode)) {
                            givenModes.add(mode);
                        }
                    }
                    for (String mode : List.of("builds", "source", "stats")) {
                        if (args.bool(mode, false)) {
                            givenModes.add(mode);
                        }
                    }
                    boolean planAndObjectives = givenModes.size() == 2
                            && givenModes.contains("plan") && givenModes.contains("objectives");
                    if (givenModes.size() > 1 && !planAndObjectives) {
                        String conflicting = givenModes.size() == 2
                                ? givenModes.get(0) + " and " + givenModes.get(1)
                                : String.join(", ", givenModes.subList(0, givenModes.size() - 1)) + " and " + givenModes.getLast();
                        throw new ToolException(conflicting + " go in separate calls: msc_status takes one of "
                                + "guide, plan, objectives, builds, source or stats per call");
                    }
                    if (planAndObjectives) {
                        String planResult;
                        try {
                            planResult = ledger.plan(String.join("\n", args.strings("plan")));
                        } catch (IllegalArgumentException e) {
                            throw new ToolException(e.getMessage());
                        }
                        String objectivesResult;
                        try {
                            objectivesResult = objectives.declare(String.join("\n", args.strings("objectives")));
                        } catch (IllegalArgumentException e) {
                            throw new ToolException("plan saved; objectives not set: " + e.getMessage());
                        }
                        return planResult + "\n\n" + objectivesResult;
                    }
                    if (args.bool("source", false)) {
                        // A list only (ADR 0133): it leaves dev_cycle's last review as it was (ADR 0149).
                        Path project = config.workspace();
                        if (!Files.isDirectory(project.resolve("src").resolve("main").resolve("java"))) {
                            return "source review: no src/main/java in " + project;
                        }
                        String found = SourceReview.line(SourceReview.scan(project));
                        return found.isEmpty() ? "source review: no findings" : found;
                    }
                    if (args.has("plan")) {
                        try {
                            return ledger.plan(String.join("\n", args.strings("plan")));
                        } catch (IllegalArgumentException e) {
                            throw new ToolException(e.getMessage());
                        }
                    }
                    if (args.has("objectives")) {
                        try {
                            return objectives.declare(String.join("\n", args.strings("objectives")));
                        } catch (IllegalArgumentException e) {
                            throw new ToolException(e.getMessage());
                        }
                    }
                    if (args.bool("builds", false)) {
                        String goals = objectives.list();
                        return goals.isEmpty() ? ledger.list() : ledger.list() + "\n" + goals;
                    }
                    if (args.has("guide")) {
                        if (args.has("section")) {
                            if (args.has("page")) {
                                throw new ToolException("give section or page, not both");
                            }
                            return guide(args.str("guide"), 1, args.str("section"));
                        }
                        return guide(args.str("guide"), args.integer("page", 1));
                    }
                    if (args.has("page") || args.has("section")) {
                        throw new ToolException("page and section are for guide; add guide= or leave them out");
                    }
                    if (args.bool("stats", false)) {
                        return log.summary();
                    }
                    StringBuilder out = new StringBuilder();
                    out.append("msc-core ").append(Core.VERSION).append(built()).append('\n');
                    out.append("workspace: ").append(closed.getAsBoolean() ? closedWorkspace(config.workspace())
                            : config.workspace()).append('\n');
                    String state = serverState(server);
                    Platform platform = server.platform();
                    boolean unchosen = state.equals("not set up") && platform == Platform.PAPER
                            && !Files.isRegularFile(Platform.file(config)) && Platform.detect(config.workspace()) == null
                            && WorkspaceProjects.find(config, config.workspace()).isEmpty();
                    out.append("platform: ").append(unchosen
                            ? "none chosen yet (paper is the default; server_setup platform= or project_scaffold picks one)"
                            : platform.id()).append('\n');
                    out.append("server: ").append(state).append(" (").append(config.serverDir())
                            .append(")\n");
                    CoreServer.AgentSession s = hub.current();
                    out.append("agent: ");
                    if (s == null) {
                        out.append("not connected");
                    } else {
                        out.append(s.agent().platform()).append(' ').append(s.agent().platformVersion())
                                .append(", minecraft ").append(s.agent().minecraftVersion()).append(", ")
                                .append(s.agent().operations().size()).append(" operations");
                        if (!server.running()) {
                            // Not a server this session runs: one attached through MSC_CORE_ADDRESS (ADR 0005).
                            out.append(", of a server started outside this session");
                        }
                    }
                    int refused = hub.refusedAgents();
                    if (refused > 0) {
                        // ADR 0050: say why an agent that knocked is not the one world tools reach. Whose it is the
                        // hub cannot know: an earlier session's leftover here carries that session's token (#734).
                        out.append("; refused ").append(refused).append(refused == 1 ? " agent" : " agents")
                                .append(" without this session's token (a server another workspace or an earlier "
                                        + "session started")
                                .append(server.leftoverPid() >= 0 ? "; server_start or dev_cycle restarts this "
                                        + "workspace's leftover under this session)" : ")");
                    }
                    out.append("\napi index: ").append(api.status());
                    for (String w : SetupCheck.warnings(config)) {
                        out.append('\n').append(w);
                    }
                    String open = openReviews.get();
                    return open.isEmpty() ? out.toString() : out.append('\n').append(open).toString();
                });
    }

    /** Running, also when an earlier session detached it: world tools then fail until a start takes it over. */
    static String serverState(ServerManager server) {
        if (server.running()) {
            return server.reportsStopping() ? "stopping" : server.detached() ? "running, detached" : "running";
        }
        var other = server.otherSession();
        if (other.isPresent()) {
            return "running under another session that is still running (server pid " + other.get().serverPid()
                    + ", MSC core pid " + other.get().corePid() + "; use that session, or end it)";
        }
        long leftover = server.leftoverPid();
        if (leftover >= 0) {
            return "running, left by an earlier session (pid " + leftover + "; server_start or dev_cycle restarts it "
                    + "under this session, server_stop stops it)";
        }
        return server.serverJar() != null ? "stopped" : "not set up";
    }

    /**
     * When the running msc-core jar was built, so a stale install shows: every build reports the same version.
     * Empty when not running from a jar (tests, IDE).
     */
    static String built() {
        try {
            var source = MetaTools.class.getProtectionDomain().getCodeSource();
            Path jar = source == null ? null : Path.of(source.getLocation().toURI());
            if (jar == null || !Files.isRegularFile(jar)) {
                return "";
            }
            var time = Files.getLastModifiedTime(jar).toInstant().truncatedTo(ChronoUnit.MINUTES);
            return " (built " + time + ", " + jar.getParent() + ")";
        } catch (IOException | URISyntaxException | RuntimeException e) {
            return "";
        }
    }
}
