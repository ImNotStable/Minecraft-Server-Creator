package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.server.BedrockConfig;
import io.github.imnotstable.msc.core.server.FabricDownloader;
import io.github.imnotstable.msc.core.server.GeyserDownloader;
import io.github.imnotstable.msc.core.server.LoaderInstaller;
import io.github.imnotstable.msc.core.server.MachineEula;
import io.github.imnotstable.msc.core.server.Network;
import io.github.imnotstable.msc.core.server.PaperDownloader;
import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.server.ProxyForwarding;
import io.github.imnotstable.msc.core.server.ServerManager;
import io.github.imnotstable.msc.core.server.ServerFiles;
import io.github.imnotstable.msc.core.server.ServerProperties;
import io.github.imnotstable.msc.core.server.WorkspaceProjects;
import io.github.imnotstable.msc.core.tool.Args;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.process.AtomicFile;
import io.github.imnotstable.msc.process.ServerAddress;
import io.github.imnotstable.msc.process.ServerPropertiesFile;
import io.github.imnotstable.msc.templates.ScaffoldResult;
import io.github.imnotstable.msc.templates.TemplateVariables;
import io.github.imnotstable.msc.templates.Templates;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/** {@code server_setup} for each platform, and where the msc agent jar for a platform comes from. */
final class ServerSetup {
    private final CoreConfig config;
    private final ServerManager server;
    private final PaperDownloader paper;
    private final FabricDownloader fabric;
    private final LoaderInstaller loaders;
    private final GeyserDownloader geyser;
    private final BedrockConfig.PortCheck ports = BedrockConfig::udpFree;
    private final EulaPrompts eula;

    ServerSetup(CoreConfig config, ServerManager server, PaperDownloader paper, FabricDownloader fabric,
                EulaPrompts eula) {
        this.config = config;
        this.server = server;
        this.paper = paper;
        this.fabric = fabric;
        this.loaders = new LoaderInstaller(config.loaderUrls(), config.cacheDir(),
                config.javaCommand(), config.downloadStore());
        this.geyser = new GeyserDownloader(config.loaderUrls().geyserApi(), config.cacheDir(),
                config.downloadStore());
        this.eula = eula;
    }

    /** What a Minecraft or loader version can be, so it goes into a download URL as it is. */
    private static final java.util.regex.Pattern VERSION = java.util.regex.Pattern.compile("[A-Za-z0-9][A-Za-z0-9._+-]*");

    String run(Args args) throws IOException, InterruptedException {
        if (server.running()) {
            throw new ToolException("stop the server before server_setup");
        }
        // The setup would replace the files of another live session's server (ADR 0037).
        server.checkNoOtherSession();
        // Chosen here, remembered for the workspace only once the setup succeeded: a refused or failed setup
        // (unsupported version, download error) leaves the workspace as it was, its working server included.
        Platform chosen = args.str("platform", null) == null ? null : Platform.of(args.str("platform"));
        Platform platform = chosen == null ? server.platform() : chosen;
        // An argument this platform does not read is refused, not dropped with an OK (#619).
        List<String> servers = args.has("servers") ? Network.names(args.strings("servers")) : null;
        WayArgs.check(args, servers != null ? Set.of(platform.id(), WayArgs.NETWORK) : Set.of(platform.id()),
                WayArgs.SETUP);
        String version = args.str("version", config.minecraft()).strip();
        if (!VERSION.matcher(version).matches()) {
            throw new ToolException("version must look like " + config.minecraft()
                    + " (letters, digits, '.', '-', '_' and '+'), not \"" + version + "\"");
        }
        boolean acceptEula = args.bool("acceptEula", false);
        ServerProperties.Mode mode;
        try {
            mode = args.has("mode") ? ServerProperties.Mode.of(args.str("mode").strip()) : null;
        } catch (IllegalArgumentException e) {
            throw new ToolException(e.getMessage());
        }
        Integer port = args.has("port") ? args.integer("port", 25565, 1, 65535 - RCON_OFFSET) : null;
        Forward forwarding = forwarding(args.str("proxy", null), platform);
        Boolean bedrock = args.has("bedrock") ? args.bool("bedrock", false) : null;
        // One check of Geyser against the final platform and forwarding, before anything changes (ADR 0046, #590).
        BedrockRule.Action geyser = BedrockRule.decide(platform, forwarding != null ? forwarding != Forward.NONE
                : BedrockRule.forwards(config.serverDir()), bedrock,
                GeyserDownloader.Flavor.installed(BedrockRule.plugins(config.serverDir())));
        Path dir = OutputFile.checkFolder(config.serverDir(), "server folder");
        Steps steps = new Steps("server_setup");
        String rememberFails = "the server folder is set up, but the workspace platform is still "
                + Platform.current(config).id() + ": run server_setup again";
        if (platform.proxy()) {
            if (servers != null && !acceptEula && config.machineEula().read().isEmpty()) {
                throw new ToolException("the network's backends run Mojang's server, and the Minecraft EULA is not "
                        + "accepted on this machine: once the user agrees to https://aka.ms/MinecraftEULA, run "
                        + "server_setup again with acceptEula=true");
            }
            String backends = args.has("version") ? version : platform == Platform.WATERFALL
                    ? pinned("waterfallMinecraftVersion", "Waterfall's Minecraft") : config.minecraft();
            return proxy(steps, platform, chosen, dir, geyser, rememberFails, servers, backends, acceptEula);
        }
        if (platform == Platform.MINESTOM) {
            steps.then(CREATE_FOLDER);
            planBedrock(steps, geyser, "the server folder is set up; server_setup again finishes it");
            if (chosen != null) {
                steps.then(REMEMBER).ifFails(REMEMBER, rememberFails);
            }
            // A server.jar another platform left (NeoForge's starter, a vanilla jar) is not this project: dev_cycle puts it.
            String removed = steps.run(CREATE_FOLDER,
                    () -> LoaderInstaller.claimSharedJar(Files.createDirectories(dir), MINESTOM_ID));
            StringBuilder geyserOut = new StringBuilder();
            runBedrock(steps, geyser, dir, List.of(), geyserOut);
            remember(steps, chosen);
            return LoaderInstaller.removedLine(removed, "dev_cycle deploys this project's jar there") + geyserOut
                    + (mode == null ? "" : "mode ignored: Minestom has no " + ServerPropertiesFile.NAME + "; set the game mode in your "
                    + "join handler (player.setGameMode) and the difficulty in your own code\n")
                    + "minestom needs no server download and has no EULA step: the project's own jar is the server and "
                    + "the msc agent is built into it. Server directory: " + dir + "; next: "
                    + WorkspaceProjects.nextDevCycle(config);
        }
        // The fallible part first (version checks, downloads, installers); the rest of run/ only once it is through.
        boolean defaults = Templates.ids().contains(Templates.PAPER_SERVER);
        steps.then(INSTALL);
        if (defaults) {
            steps.then(DEFAULTS);
        }
        if (mode != null) {
            steps.then(MODE);
        }
        if (port != null) {
            steps.then(PORT);
        }
        if (forwarding != null) {
            steps.then(FORWARDING);
        }
        steps.then(AGENT);
        planBedrock(steps, geyser, null);
        steps.then(EULA);
        if (chosen != null) {
            steps.then(REMEMBER).ifFails(REMEMBER, rememberFails);
        }
        String partly = "server_setup again finishes it";
        for (String step : List.of(DEFAULTS, MODE, PORT, FORWARDING, AGENT, BEDROCK, EULA)) {
            steps.ifFails(step, "the server is installed but not fully set up; " + partly);
        }
        StringBuilder installed = new StringBuilder();
        List<GeyserDownloader.Download> bedrockJars = new java.util.ArrayList<>();
        steps.run(INSTALL, () -> {
            switch (platform) {
                case FABRIC -> fabric(version, dir, installed);
                case QUILT -> quilt(version, dir, installed);
                case NEOFORGE -> neoforge(version, dir, installed);
                case FORGE -> forge(version, dir, installed);
                case PURPUR -> report("purpur", loaders.purpur(version, dir), installed);
                case FOLIA -> fill(Platform.FOLIA, version, dir, installed).append(FOLIA_NOTE).append('\n');
                default -> paper(version, dir, installed);
            }
            // The Minecraft version plugin installs match (ADR 0057).
            AtomicFile.write(dir.resolve(PluginTools.VERSION_FILE), to -> Files.writeString(to, version + "\n"));
            if (geyser == BedrockRule.Action.INSTALL) {
                bedrockJars.addAll(downloadBedrock(platform, dir, installed));
            }
        });
        StringBuilder out = new StringBuilder();
        if (defaults) {
            int written = steps.run(DEFAULTS, () -> writeMissingDefaults(dir, acceptEula));
            if (written > 0) {
                out.append("wrote ").append(written).append(" default config files\n");
            }
        }
        if (mode != null) {
            steps.run(MODE, () -> ServerPropertiesFile.set(dir.resolve(ServerPropertiesFile.NAME), mode.settings()));
            out.append("mode ").append(mode.id()).append(": ").append(mode.settings().get("gamemode")).append(", ")
                    .append(mode.settings().get("difficulty")).append(" difficulty from the next start\n");
        }
        if (port != null) {
            steps.run(PORT, () -> ServerPropertiesFile.set(dir.resolve(ServerPropertiesFile.NAME), java.util.Map.of(
                    ServerAddress.GAME_PORT_KEY, String.valueOf(port), ServerAddress.RCON_PORT_KEY,
                    String.valueOf(freePort(port + RCON_OFFSET)))));
            out.append("port ").append(port).append(": server-port ").append(port).append(", RCON on the first free port from ")
                    .append(port + RCON_OFFSET).append(" (rcon.port in ").append(ServerPropertiesFile.NAME).append(")\n");
        }
        if (forwarding != null) {
            steps.run(FORWARDING, () -> forward(dir, forwarding));
            out.append(switch (forwarding) {
                case VELOCITY -> "proxy velocity: players join only through the Velocity proxy (modern forwarding, "
                        + "this machine's secret); proxy=none undoes it\n";
                case BUNGEECORD -> "proxy bungeecord: players join through the Waterfall proxy (BungeeCord IP "
                        + "forwarding, settings.bungeecord in spigot.yml); proxy=none undoes it\n";
                case NONE -> "proxy none: players join directly\n";
            });
        }
        out.append(installed);
        // The addon folder exists after setup even without an agent, for the deploys that follow.
        steps.run(AGENT, () -> installAgent(platform, Files.createDirectories(dir.resolve(platform.addonDir())), out));
        runBedrock(steps, geyser, dir, bedrockJars, out);
        steps.run(EULA, () -> eulaStep(dir.resolve("eula.txt"), acceptEula, out));
        remember(steps, chosen);
        out.append(platform.id()).append(" server ready in ").append(dir).append("; next: server_start or ")
                .append(WorkspaceProjects.nextDevCycle(config));
        return out.toString();
    }

    /** The marker id of a Minestom folder; dev_cycle's Minestom deploy marks the folder with it too. */
    public static final String MINESTOM_ID = "minestom";
    static final String CREATE_FOLDER = "create the server folder";
    static final String INSTALL = "download and install the server";
    static final String DEFAULTS = "write missing default config files";
    static final String MODE = "set the game mode in " + ServerPropertiesFile.NAME;
    static final String PORT = "set the game and RCON ports in " + ServerPropertiesFile.NAME;
    static final String AGENT = "install the msc agent";
    static final String BEDROCK = "install or remove Geyser and Floodgate";
    static final String EULA = "apply the EULA answer";
    static final String REMEMBER = "remember the workspace platform";
    static final String FORWARDING = "set up proxy forwarding";
    static final String NETWORK = "set up the network's backend servers";
    /** Said once a Folia server is installed: what a plugin needs there (ADR 0045, 0100). */
    static final String FOLIA_NOTE = "folia: plugins load only with folia-supported: true in plugin.yml and must use "
            + "Folia's region schedulers; MSC's world tools run on the region that owns each area";

    /** How a Paper-family backend lets players in: through Velocity, through BungeeCord (Waterfall), or directly. */
    enum Forward { VELOCITY, BUNGEECORD, NONE }

    /** {@code proxy=}: the forwarding asked for, null when not given. Refused before anything changes. */
    static Forward forwarding(String proxy, Platform platform) {
        if (proxy == null) {
            return null;
        }
        Forward on = switch (proxy.strip().toLowerCase(java.util.Locale.ROOT)) {
            case "velocity" -> Forward.VELOCITY;
            case "bungeecord", "waterfall" -> Forward.BUNGEECORD;
            case "none" -> Forward.NONE;
            default -> throw new ToolException("proxy must be velocity, bungeecord or none, not \"" + proxy.strip()
                    + "\"");
        };
        if (!platform.agent().equals("paper")) {
            throw new ToolException("proxy= sets up a paper, purpur or folia backend, not " + platform.id()
                    + (platform.proxy() ? ": the proxy itself always forwards" : ""));
        }
        return on;
    }

    /** Sets a backend's forwarding to {@code forwarding}, the other kind off. */
    private void forward(Path dir, Forward forwarding) throws IOException {
        ProxyForwarding.backend(dir, forwarding == Forward.VELOCITY
                ? ProxyForwarding.secret(config.proxySecretFile()) : null);
        ProxyForwarding.bungeeBackend(dir, forwarding == Forward.BUNGEECORD);
    }

    /**
     * A proxy, Velocity or Waterfall: the pinned jar (it serves every recent Minecraft version, so {@code version} is
     * refused, as is {@code mode}: {@link WayArgs#SETUP}), its config, and for Velocity the machine's forwarding
     * secret. No defaults, game mode, agent or EULA: it is not a Minecraft server. With {@code servers}, a network
     * (ADR 0088): a Paper backend per name in {@code servers/<name>/}, forwarding from this proxy, on its own port, and
     * the proxy's server list pointing at them.
     */
    private String proxy(Steps steps, Platform platform, Platform chosen, Path dir, BedrockRule.Action geyser,
                         String rememberFails, List<String> servers, String backends, boolean acceptEula)
            throws InterruptedException {
        String version = platform == Platform.WATERFALL ? pinned("waterfallVersion", "Waterfall")
                : pinned("velocityVersion", "Velocity");
        String partly = "the proxy is installed but not fully set up; server_setup again finishes it";
        steps.then(INSTALL).then(FORWARDING).ifFails(FORWARDING, partly);
        if (servers != null) {
            steps.then(NETWORK).ifFails(NETWORK, partly);
        }
        planBedrock(steps, geyser, partly);
        if (chosen != null) {
            steps.then(REMEMBER).ifFails(REMEMBER, rememberFails);
        }
        StringBuilder out = new StringBuilder();
        List<Network.Member> members = servers == null ? List.of() : Network.plan(dir, servers);
        List<GeyserDownloader.Download> bedrockJars = new java.util.ArrayList<>();
        steps.run(INSTALL, () -> {
            fill(platform, version, dir, out);
            if (geyser == BedrockRule.Action.INSTALL) {
                bedrockJars.addAll(downloadBedrock(platform, dir, out));
            }
            for (Network.Member m : members) {
                fill(Platform.PAPER, backends, m.dir(), new StringBuilder());
            }
            if (!members.isEmpty()) {
                out.append("paper ").append(backends).append(" for ").append(members.size())
                        .append(members.size() == 1 ? " backend\n" : " backends\n");
            }
        });
        steps.run(FORWARDING, () -> {
            String written = platform == Platform.WATERFALL ? ProxyForwarding.waterfall(dir)
                    : ProxyForwarding.proxy(dir, ProxyForwarding.secret(config.proxySecretFile()));
            // With a network, its line below says where players go instead of the single-backend default.
            out.append(servers == null && Network.members(dir).isEmpty() ? written : written.lines().filter(l -> !l.startsWith("backend: "))
                    .map(l -> l.replaceFirst(", sent to the backend at \\S+ by", ", forwarding by"))
                    .map(l -> l + "\n").reduce("", String::concat));
            Files.createDirectories(dir.resolve(platform.addonDir()));
        });
        if (servers != null) {
            steps.run(NETWORK, () -> network(platform, dir, members, acceptEula, out));
        }
        runBedrock(steps, geyser, dir, bedrockJars, out);
        remember(steps, chosen);
        return out.append(platform.id()).append(" proxy ready in ").append(dir).append(" (no EULA step, no msc "
                + "agent); next: server_start or " + WorkspaceProjects.nextDevCycle(config)).toString();
    }

    /** The network's backends set up, listed in the proxy's config and in {@link Network#FILE}. */
    private void network(Platform proxy, Path dir, List<Network.Member> members, boolean acceptEula,
                         StringBuilder out) throws IOException {
        if (acceptEula) {
            // The user's yes on this call, as for the server's own eula.txt: the one opt-in (ADR 0020).
            Files.createDirectories(members.getFirst().dir());
            eulaStep(members.getFirst().dir().resolve("eula.txt"), true, out);
        }
        java.util.SequencedMap<String, String> list = new java.util.LinkedHashMap<>();
        for (Network.Member m : members) {
            Path b = m.dir();
            writeMissingDefaults(b, acceptEula);
            ServerPropertiesFile.set(b.resolve(ServerPropertiesFile.NAME), java.util.Map.of("server-port",
                    String.valueOf(m.port()), "server-ip", "127.0.0.1", "online-mode", "false", "motd", m.name()));
            forward(b, proxy == Platform.WATERFALL ? Forward.BUNGEECORD : Forward.VELOCITY);
            Files.createDirectories(b.resolve(Platform.PAPER.addonDir()));
            config.machineEula().applyTo(b.resolve("eula.txt"));
            list.put(m.name(), m.address());
        }
        ProxyForwarding.servers(dir, proxy, list);
        Network.write(dir, members);
        out.append("network: ");
        for (int i = 0; i < members.size(); i++) {
            Network.Member m = members.get(i);
            out.append(i == 0 ? "" : ", ").append(m.name()).append(" on ").append(m.address())
                    .append(i == 0 ? " (players land here)" : "");
        }
        out.append(". Each is a Paper server in ").append(Network.DIR).append("/<name>/ that server_start starts "
                + "after the proxy; switch with /server <name>; plugins for a backend go in its plugins/\n");
    }

    /** Declares the Geyser step when {@code geyser} does something, with {@code ifFails} when not null. */
    private static void planBedrock(Steps steps, BedrockRule.Action geyser, String ifFails) {
        if (geyser != BedrockRule.Action.NONE) {
            steps.then(BEDROCK);
            if (ifFails != null) {
                steps.ifFails(BEDROCK, ifFails);
            }
        }
    }

    /** Installs ({@code jars}, downloaded in the install step) or removes Geyser and Floodgate, as planned. */
    private void runBedrock(Steps steps, BedrockRule.Action geyser, Path dir, List<GeyserDownloader.Download> jars,
                            StringBuilder out) throws InterruptedException {
        if (geyser == BedrockRule.Action.INSTALL) {
            steps.run(BEDROCK, () -> installBedrock(dir, BedrockRule.plugins(dir), jars, out));
        } else if (geyser == BedrockRule.Action.REMOVE) {
            steps.run(BEDROCK, () -> removeBedrock(BedrockRule.plugins(dir), out));
        }
    }

    /** Last: a refused or failed setup leaves the workspace's platform, and with it its working server, as it was. */
    private void remember(Steps steps, Platform chosen) throws InterruptedException {
        if (chosen != null) {
            steps.run(REMEMBER, () -> Platform.remember(config, chosen));
        }
    }

    /** RCON starts this far above the game port, so the two never meet and 25565 keeps 25575. */
    static final int RCON_OFFSET = 10;

    /** The first port from {@code from} up that nothing listens on; {@code from} itself when none is found by 65535. */
    static int freePort(int from) {
        for (int p = from; p <= 65535; p++) {
            try {
                new java.net.ServerSocket(p).close();
                // a loopback-only listener can sit beside a wildcard bind (Windows), so probe loopback too
                new java.net.ServerSocket(p, 50, java.net.InetAddress.getLoopbackAddress()).close();
                return p;
            } catch (IOException held) {
                // taken: try the next one
            }
        }
        return from;
    }

    /**
     * Writes each paper-server default (plain vanilla config: server.properties, eula.txt, so every platform uses it)
     * that {@code dir} lacks. Per file, not per folder: dev_cycle or server_start acceptEula=true may have put
     * something in {@code run/} before the first server_setup.
     */
    private int writeMissingDefaults(Path dir, boolean acceptEula) throws IOException {
        Path staging = Files.createTempDirectory(Files.createDirectories(config.dataDir()), "server-defaults-");
        try {
            ScaffoldResult defaults = Templates.scaffold(Templates.PAPER_SERVER, staging.resolve("server"),
                    TemplateVariables.of("server").withAcceptEula(acceptEula)
                            .withRconPort(freePort(TemplateVariables.of("server").serverPort() + RCON_OFFSET)));
            int written = 0;
            for (Path file : defaults.files()) {
                Path target = dir.resolve(defaults.root().relativize(file).toString());
                if (!Files.exists(target)) {
                    Files.createDirectories(target.getParent());
                    Files.move(file, target);
                    written++;
                }
            }
            return written;
        } finally {
            Scaffold.deleteTree(staging);
        }
    }

    private void paper(String version, Path dir, StringBuilder out) throws IOException, InterruptedException {
        fill(Platform.PAPER, version, dir, out);
    }

    /** A jar from PaperMC's Fill service (Paper, Folia, Velocity), placed as the platform's server jar. */
    private StringBuilder fill(Platform platform, String version, Path dir, StringBuilder out)
            throws IOException, InterruptedException {
        PaperDownloader.Download d = note(paper.download(platform, version), PaperDownloader.Download::note, out);
        ServerFiles.place(d.jar(), dir, platform.serverJar());
        if (platform == Platform.WATERFALL) {
            // BungeeCord's own commands (/server, /glist, ...) are modules; it fetches missing ones from a retired API.
            for (java.util.Map.Entry<String, Path> m : paper.modules(platform, version, d.build()).entrySet()) {
                ServerFiles.place(m.getValue(), Files.createDirectories(dir.resolve("modules")), m.getKey());
            }
        }
        return out.append(platform.id()).append(' ').append(d.version()).append(" build ").append(d.build())
                .append(d.cached() ? " (cached)" : " (downloaded)").append('\n');
    }

    /** Fabric: the server launcher plus the Fabric API mod, at the versions the fabric-mod template pins. */
    private void fabric(String version, Path dir, StringBuilder out) throws IOException, InterruptedException {
        String loader = pinned("fabricLoaderVersion", "Fabric Loader");
        String api = fabricApi(version);
        FabricDownloader.Download launcher = fabric.launcher(version, loader);
        FabricDownloader.Download apiJar = fabric.api(api);
        ServerFiles.place(launcher.jar(), dir, Platform.FABRIC.serverJar());
        // The launcher starts server.jar as the vanilla server and downloads it only when it is missing (#513).
        out.append(LoaderInstaller.removedLine(LoaderInstaller.claimSharedJar(dir, "fabric " + version),
                "the launcher downloads the vanilla server on first start"));
        out.append("fabric launcher for ").append(version).append(", loader ").append(loader)
                .append(launcher.cached() ? " (cached)" : " (downloaded)")
                .append("; it downloads the Minecraft server on first start\n");
        installFabricApi(api, apiJar, dir.resolve(Platform.FABRIC.addonDir()), out);
    }

    /** Quilt: its launcher, plus Fabric API, which Quilt loads like any Fabric mod. The Fabric agent runs on it. */
    private void quilt(String version, Path dir, StringBuilder out) throws IOException, InterruptedException {
        String loader = pinned("quiltLoaderVersion", "Quilt");
        String api = fabricApi(version);
        FabricDownloader.Download apiJar = fabric.api(api);
        report("quilt loader", loaders.quilt(version, loader, pinned("quiltInstallerVersion", "Quilt"), dir), out);
        installFabricApi(api, apiJar, dir.resolve(Platform.QUILT.addonDir()), out);
    }

    private static void installFabricApi(String api, FabricDownloader.Download apiJar, Path mods, StringBuilder out)
            throws IOException {
        ScanFolders.copy(apiJar.jar(), mods.resolve("fabric-api.jar"), mods.getParent());
        out.append("fabric api ").append(api).append(apiJar.cached() ? " (cached)" : " (downloaded)").append('\n');
    }

    private void neoforge(String version, Path dir, StringBuilder out) throws IOException, InterruptedException {
        String neoforge = pinned("neoforgeVersion", "NeoForge");
        if (!neoforge.startsWith(version + ".")) {
            throw new ToolException("NeoForge setup supports Minecraft " + neoforge.substring(0, neoforge.lastIndexOf('.'))
                    + " (the pinned NeoForge is " + neoforge + "), not " + version);
        }
        report("neoforge", loaders.neoforge(neoforge, dir), out);
    }

    private void forge(String version, Path dir, StringBuilder out) throws IOException, InterruptedException {
        String forge = pinned("forgeVersion", "Forge");
        if (!forge.startsWith(version + "-")) {
            throw new ToolException("Forge setup supports Minecraft " + forge.substring(0, forge.indexOf('-'))
                    + " (the pinned Forge is " + forge + "), not " + version);
        }
        report("forge", loaders.forge(forge, dir), out);
    }

    private static String pinned(String key, String what) {
        String v = Templates.versions().get(key);
        if (v == null) {
            throw new ToolException("this build of msc-core has no " + what + " version pinned");
        }
        return v;
    }

    private static String fabricApi(String version) {
        String api = pinned("fabricApiVersion", "Fabric API");
        if (!api.endsWith("+" + version)) {
            throw new ToolException("Fabric setup supports Minecraft " + api.substring(api.indexOf('+') + 1)
                    + " (the pinned Fabric API is " + api + "), not " + version);
        }
        return api;
    }

    private static void report(String what, LoaderInstaller.Result r, StringBuilder out) {
        note(r, LoaderInstaller.Result::note, out);
        out.append(what).append(' ').append(r.version()).append(r.cached() ? " (already there)" : " (installed)")
                .append('\n');
    }

    /** Adds a download's note, the line saying why a cached build is used (#589), to {@code out}. */
    private static <T> T note(T download, java.util.function.Function<T, String> note, StringBuilder out) {
        String line = note.apply(download);
        if (line != null) {
            out.append(line).append('\n');
        }
        return download;
    }

    /**
     * Geyser-Spigot and Floodgate into {@code plugins/} (replacing older builds under the same names), then Geyser's
     * config: written when missing, else kept with a free Bedrock port (ADR 0046).
     */
    private void installBedrock(Path dir, Path pluginDir, List<GeyserDownloader.Download> jars, StringBuilder out)
            throws IOException {
        Files.createDirectories(pluginDir);
        // Another platform's build of the two (a switch between Paper and a proxy) is loaded by neither: it goes.
        for (GeyserDownloader.Flavor f : GeyserDownloader.Flavor.values()) {
            if (jars.stream().noneMatch(d -> d.flavor() == f)) {
                for (GeyserDownloader.Project p : GeyserDownloader.Project.values()) {
                    Files.deleteIfExists(pluginDir.resolve(f.jarName(p)));
                }
            }
        }
        StringBuilder names = new StringBuilder();
        for (GeyserDownloader.Download d : jars) {
            Path target = pluginDir.resolve(d.flavor().jarName(d.project()));
            boolean same = Files.exists(target) && Files.mismatch(d.jar(), target) == -1;
            if (!same) {
                ScanFolders.copy(d.jar(), target, dir);
            }
            names.append(names.isEmpty() ? "" : ", ").append(d.describe())
                    .append(same ? " (already there)" : d.cached() ? " (cached)" : " (downloaded)");
        }
        out.append(names).append('\n');
        BedrockConfig.Result r = BedrockConfig.configure(dir, ports);
        if (r.change() == BedrockConfig.Change.MOVED) {
            out.append("bedrock.port was taken, moved to ").append(r.port()).append('\n');
        }
        out.append(BedrockConfig.line(dir)).append('\n');
    }

    /** The newest Geyser and Floodgate in the flavor {@code platform} loads, falling back to the ones installed. */
    private List<GeyserDownloader.Download> downloadBedrock(Platform platform, Path dir, StringBuilder out)
            throws IOException, InterruptedException {
        GeyserDownloader.Flavor flavor = GeyserDownloader.Flavor.of(platform);
        List<GeyserDownloader.Download> jars = new java.util.ArrayList<>();
        for (GeyserDownloader.Project p : GeyserDownloader.Project.values()) {
            jars.add(note(this.geyser.download(p, flavor, BedrockRule.plugins(dir).resolve(flavor.jarName(p))),
                    GeyserDownloader.Download::note, out));
        }
        return jars;
    }

    /** bedrock=false: the two jars go, every flavor; their config folders stay for a later bedrock=true. */
    private static void removeBedrock(Path pluginDir, StringBuilder out) throws IOException {
        int removed = 0;
        for (GeyserDownloader.Flavor f : GeyserDownloader.Flavor.values()) {
            for (GeyserDownloader.Project p : GeyserDownloader.Project.values()) {
                if (Files.deleteIfExists(pluginDir.resolve(f.jarName(p)))) {
                    removed++;
                }
            }
        }
        if (removed > 0) {
            out.append("removed Geyser and Floodgate from plugins/ (their config folders stay)\n");
        }
    }

    private void installAgent(Platform platform, Path addons, StringBuilder out) throws IOException {
        Path agent = findAgentJar(platform);
        if (agent != null) {
            // Through a temp file outside the addon folder, where a loader could load it (#417).
            ScanFolders.copy(agent, addons.resolve(platform.agentJar()), addons.getParent());
            out.append("agent installed in ").append(platform.addonDir()).append("/\n");
        } else {
            out.append(missingAgent(platform, config.dataDir().resolve("agent"))).append('\n');
        }
    }

    /**
     * The warning when no agent jar was found, naming the agent the platform runs ({@link Platform#agent()}) and the
     * jar a build produces for it, never the platform: Quilt runs the Fabric agent, Purpur the Paper one.
     */
    static String missingAgent(Platform platform, Path agentDir) {
        String agent = platform.agent();
        String shared = agent.equals(platform.id()) ? "" : " (" + platform.displayName() + " runs the " + agent + " agent)";
        return "warning: msc " + agent + " agent not found" + shared + ", so world and build tools will not work. Put "
                + platform.agentJar() + " in " + agentDir + " or set MSC_AGENT_JAR, then run server_setup again";
    }

    private void eulaStep(Path file, boolean accept, StringBuilder out) throws IOException {
        if (accept && Files.exists(file) && !ServerManager.eulaAccepted(file)) {
            Files.writeString(file, Files.readString(file).replaceAll("(?m)^eula=false[ \t]*$", "eula=true"));
        }
        if (accept) {
            out.append(eula.recordForMachine());
        }
        Optional<MachineEula.Acceptance> machine = config.machineEula().applyTo(file);
        if (machine.isPresent()) {
            out.append("eula.txt has eula=true from the owner's one-time acceptance for this machine (")
                    .append(machine.get().describe()).append(")\n");
        } else if (!ServerManager.eulaAccepted(file)) {
            out.append("the Minecraft EULA is not accepted, so server_start refuses. Next: ")
                    .append(EulaPrompts.EULA_QUESTION).append(eula.oneTimeHint())
                    .append("\nOn yes: server_setup acceptEula=true (or set eula=true in ").append(file).append(")\n");
        } else {
            out.append("note: eula.txt has eula=true; running the server means the user agrees to https://aka.ms/MinecraftEULA\n");
        }
    }

    /**
     * The agent jar for a platform: the configured one, else the best match in {@code .msc/agent}, else the one
     * shipped in the core's install folder ({@code agents/}).
     */
    Path findAgentJar(Platform platform) throws IOException {
        if (config.agentJar() != null) {
            return Files.exists(config.agentJar()) ? config.agentJar() : null;
        }
        Path found = agentIn(config.dataDir().resolve("agent"), platform);
        if (found == null && config.installDir() != null) {
            found = agentIn(config.installDir().resolve("agents"), platform);
        }
        return found;
    }

    /** Whole words only, so {@code msc-agent-neoforge.jar} is not taken for Forge. */
    static boolean namesAgent(Path jar, String agent) {
        return Arrays.asList(jar.getFileName().toString().split("[-_.]")).contains(agent);
    }

    private static Path agentIn(Path dir, Platform platform) throws IOException {
        if (!Files.isDirectory(dir)) {
            return null;
        }
        try (Stream<Path> list = Files.list(dir)) {
            List<Path> jars = list.filter(p -> p.getFileName().toString().endsWith(".jar")).sorted().toList();
            for (Path jar : jars) {
                if (namesAgent(jar, platform.agent())) {
                    return jar;
                }
            }
            // A jar named for another platform would not load; an unmarked one is taken on trust.
            return jars.stream().filter(jar -> Arrays.stream(Platform.values())
                    .noneMatch(other -> namesAgent(jar, other.agent()))).findFirst().orElse(null);
        }
    }
}
