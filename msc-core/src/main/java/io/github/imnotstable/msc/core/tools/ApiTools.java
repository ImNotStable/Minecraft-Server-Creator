package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.api.ApiIndex;
import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.tool.Budget;
import io.github.imnotstable.msc.core.tool.Schema;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.core.tool.ToolRegistry;
import io.github.imnotstable.msc.core.upstream.VersionOrder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Platform API lookups from a local index, built on first use and rebuilt when the platform or its jars change
 * (another project_scaffold or server_setup platform, or a newer API version Gradle downloaded).
 */
public final class ApiTools {
    private static final String STDLIB_PACKAGE = "io.github.imnotstable.msc.stdlib.";
    private static final String STDLIB_API = "libs/stdlib/API.md";
    private final CoreConfig config;
    private ApiIndex index;
    /** The jars and their modification times the index was built from. */
    private List<JarStamp> builtFrom;

    private record JarStamp(Path jar, long modified) {
    }

    public ApiTools(CoreConfig config) {
        this.config = config;
    }

    synchronized ApiIndex index() throws IOException {
        List<Path> jars = config.apiJars();
        if (jars.isEmpty()) {
            String platform = Platform.current(config).agent();
            // The Gradle user home the core's builds use, also when GRADLE_USER_HOME moves it (#666).
            jars = ApiIndex.findJars(config.gradleUserHome(), platform);
            if (jars.isEmpty()) {
                throw new ToolException("no " + platform + " API jar found in the Gradle caches of "
                        + config.gradleUserHome() + ". Build the project once (dev_cycle) so "
                        + "Gradle downloads it, or set MSC_API_JARS.");
            }
        }
        jars = new ArrayList<>(jars);
        jars.addAll(stdlibJars());
        List<JarStamp> stamps = new ArrayList<>();
        for (Path jar : jars) {
            stamps.add(new JarStamp(jar, Files.exists(jar) ? Files.getLastModifiedTime(jar).toMillis() : -1));
        }
        if (index == null || !stamps.equals(builtFrom)) {
            index = ApiIndex.load(jars);
            builtFrom = stamps;
        }
        return index;
    }

    /** The jars of the workspace's libs/repo (msc-stdlib, ADR 0066), so api_search answers for it too; none without one. */
    private List<Path> stdlibJars() throws IOException {
        Path repo = config.workspace().resolve("libs").resolve("repo");
        if (!Files.isDirectory(repo)) {
            return List.of();
        }
        List<Path> jars;
        try (Stream<Path> files = Files.walk(repo)) {
            jars = files.filter(f -> f.toString().endsWith(".jar") && !f.toString().endsWith("-sources.jar")
                    && !f.toString().endsWith("-javadoc.jar")).toList();
        }
        // An upgrade can leave the old <artifact>/<version>/ folder: index only the newest version of each artifact.
        Map<Path, String> newest = new HashMap<>();
        for (Path jar : jars) {
            newest.merge(jar.getParent().getParent(), version(jar), (a, b) -> VersionOrder.compare(a, b) >= 0 ? a : b);
        }
        return jars.stream().filter(j -> version(j).equals(newest.get(j.getParent().getParent()))).sorted().toList();
    }

    private static String version(Path jar) {
        return jar.getParent().getFileName().toString();
    }

    public synchronized String status() {
        if (index == null) {
            return "not loaded yet (loads on first api_search)";
        }
        // Fabric indexes ~50 module jars; name the first few so msc_status stays short.
        List<String> jars = index.jars().stream().map(p -> p.getFileName().toString()).toList();
        return index.size() + " classes from " + (jars.size() <= 3 ? jars
                : jars.subList(0, 3) + " and " + (jars.size() - 3) + " more jars");
    }

    /** Most matches api_search lists. */
    static final int MAX_SEARCH = 100;
    /** Most members api_class lists. */
    static final int MAX_MEMBERS = 300;

    public void register(ToolRegistry registry) {
        registry.add("api_search",
                "Search the workspace platform's API by class, method, field or constant name; "
                        + "one line per match with full signature.",
                Schema.of().req("query", "string", "Words, e.g. \"player teleport\"")
                        .opt("kind", "string", "class, interface, enum, record, annotation or event")
                        .range("limit", 1, MAX_SEARCH, "Default 15")
                        .maxChars(),
                args -> {
                    String kind = args.str("kind", null);
                    if (kind != null && !List.of("class", "interface", "enum", "record", "annotation", "event").contains(kind)) {
                        throw new ToolException("kind must be class, interface, enum, record, annotation or event");
                    }
                    int limit = args.integer("limit", 15);
                    return Budget.truncate(index().search(args.str("query"), kind, limit, MAX_SEARCH), Budget.of(args),
                            "Add words or lower limit.");
                });
        registry.add("api_class",
                "Show one API class: supertypes, constants (with inherited) and public members with signatures.",
                Schema.of().req("name", "string", "Simple or full class name, such as Player")
                        .opt("filter", "string", "Only members whose name contains this")
                        .opt("inherited", "boolean", "Include members of supertypes")
                        .range("limit", 1, MAX_MEMBERS, "Default 40")
                        .maxChars(),
                args -> {
                    String filter = args.str("filter", null);
                    String description = index().describe(args.str("name"), filter,
                            args.bool("inherited", false), args.integer("limit", 40), MAX_MEMBERS);
                    return Budget.truncate(withPlatformNotes(description, filter), Budget.of(args), "Use filter.");
                });
    }

    private String withPlatformNotes(String description, String filter) throws IOException {
        // Use the resolved class name so simple names and case-insensitive lookups follow describe's resolution.
        String className = description.lines().findFirst().orElseThrow().split(" ", 3)[1];
        if (!className.startsWith(STDLIB_PACKAGE)) {
            return description;
        }
        Path api = config.workspace().resolve(STDLIB_API);
        if (!Files.isRegularFile(api)) {
            return description;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(api);
        } catch (NoSuchFileException e) {
            return description;
        }
        String relativeName = className.substring(STDLIB_PACKAGE.length());
        String simpleName = relativeName.substring(relativeName.lastIndexOf('.') + 1);
        String memberFilter = filter == null ? null : filter.toLowerCase(Locale.ROOT);
        StringBuilder notes = new StringBuilder();
        boolean inSection = false;
        for (String line : lines) {
            if (line.startsWith("## ") || line.startsWith("# ")) {
                if (inSection) {
                    break;
                }
                if (line.startsWith("## ")) {
                    String heading = line.substring(3).split("[<\\s]", 2)[0];
                    inSection = heading.equals(relativeName) || heading.equals(className) || heading.equals(simpleName);
                }
            } else if (inSection && line.startsWith("- ")) {
                int comment = line.indexOf("  // ");
                if (comment >= 0 && line.indexOf("Platform:", comment) >= 0
                        && (memberFilter == null || memberName(line.substring(2, comment)).contains(memberFilter))) {
                    notes.append('\n').append(line);
                }
            }
        }
        return notes.isEmpty() ? description : description + "\n\nPlatform notes (" + STDLIB_API + "):" + notes;
    }

    private static String memberName(String signature) {
        int params = signature.indexOf('(');
        String declaration = (params < 0 ? signature : signature.substring(0, params)).stripTrailing();
        return declaration.substring(declaration.lastIndexOf(' ') + 1).toLowerCase(Locale.ROOT);
    }
}
