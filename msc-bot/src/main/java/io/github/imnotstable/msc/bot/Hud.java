package io.github.imnotstable.msc.bot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.data.game.BossBarColor;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.BlankFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.FixedFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.NumberFormat;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ObjectiveAction;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamAction;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundBossEventPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundTabListPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundResetScorePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetDisplayObjectivePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetObjectivePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetPlayerTeamPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetScorePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundClearTitlesPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetActionBarTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetSubtitleTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitleTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitlesAnimationPacket;

/**
 * What is on the test player's screen besides the world: boss bars, the sidebar, the last action bar and title, the
 * tab list header, and whether the resource pack loaded. Reported only by the {@code hud} action.
 */
final class Hud {
    private static final int SIDEBAR_LINES = 15;
    private static final int SIDEBAR_WIDTH = 40;
    private static final long ACTIONBAR_MIN_MS = 1000;
    private static final int TITLE_MAX_TICKS = 200;
    private static final int TITLE_DEFAULT_TICKS = 10 + 70 + 20;
    /** How long the client keeps an action bar on screen after it last came: 60 ticks. */
    private static final long ACTIONBAR_SHOWN_MS = 3000;
    // Digits and bar glyphs are what a live bar (countdown, health, combo) changes; what is left is the message.
    private static final Pattern LIVE_PART = Pattern.compile("[\\d.,:%/|\u2580-\u259f\u25a0-\u25a1\u25ae-\u25af]");
    private static final Pattern RAW_JSON = Pattern.compile("^\\s*[\\[{]\\s*\"(text|translate|color|extra)\"");
    private static final Pattern LEGACY_CODES = Pattern.compile("\u00a7.");

    private record Bar(String title, float health, BossBarColor color) {
    }

    /** {@code format}: null for the plain number, "" for blank, else the fixed text the client shows instead. */
    private record Score(int value, String display, String format) {
    }

    private record Team(String prefix, String suffix) {
    }

    /**
     * Texts the game showed this call as "channel text" (title, subtitle, chat, actionbar, sidebar, bossbar), the
     * newest {@link #MAX_SEEN}. Chat is system chat only: a player's line, a bot's own say included, is no game text.
     */
    private final Set<String> seen = new LinkedHashSet<>();
    static final int MAX_SEEN = 5_000;
    private final Map<UUID, Bar> bars = new LinkedHashMap<>();
    private final Map<String, String> objectives = new HashMap<>();
    /** Each objective's number format, as {@link Score#format}; absent for the plain number. */
    private final Map<String, String> formats = new HashMap<>();
    private final Map<String, Map<String, Score>> scores = new HashMap<>();
    private final Map<String, Team> teams = new HashMap<>();
    private final Map<String, String> teamOf = new HashMap<>();
    private String sidebar;
    private String actionBar;
    private String title;
    private String subtitle;
    private String tabHeader;
    private String pack = "none offered";
    private final LongSupplier clock;
    private long actionBarAt;
    private long actionBarLast;
    private int actionBarFlicker;
    private String flickerFrom;
    private String flickerTo;
    private int titleTicks;
    private boolean titleTimed;
    private long titleAt;
    /** When the first sidebar, title and chat line reached this player (clock time), for the time line; null: not yet. */
    private Long firstSidebarAt;
    private Long firstTitleAt;
    private String firstTitle;
    private Long firstChatAt;

    Hud() {
        this(System::nanoTime);
    }

    /** A clock in nanoseconds, so a test can place action bars in time. */
    Hud(LongSupplier clock) {
        this.clock = clock;
    }

    /** Take in a packet; false when it is not about the screen. */
    synchronized boolean accept(Packet packet) {
        boolean screen = screen(packet);
        if (sidebar != null && (packet instanceof ClientboundSetScorePacket
                || packet instanceof ClientboundSetPlayerTeamPacket || packet instanceof ClientboundSetDisplayObjectivePacket)) {
            sidebarRows().forEach(l -> see("sidebar", l));
        }
        return screen;
    }

    private boolean screen(Packet packet) {
        switch (packet) {
            case ClientboundBossEventPacket p -> boss(p);
            case ClientboundSetObjectivePacket p -> {
                if (p.getAction() == ObjectiveAction.REMOVE) {
                    objectives.remove(p.getName());
                    formats.remove(p.getName());
                    scores.remove(p.getName());
                } else {
                    objectives.put(p.getName(), Text.plain(p.getDisplayName()));
                    String format = format(p.getNumberFormat());
                    if (format == null) {
                        formats.remove(p.getName());
                    } else {
                        formats.put(p.getName(), format);
                    }
                }
            }
            case ClientboundSetDisplayObjectivePacket p -> {
                if (p.getPosition() == ScoreboardPosition.SIDEBAR) {
                    sidebar = p.getName() == null || p.getName().isEmpty() ? null : p.getName();
                }
            }
            case ClientboundSetScorePacket p -> scores.computeIfAbsent(p.getObjective(), k -> new HashMap<>())
                    .put(p.getOwner(), new Score(p.getValue(), p.getDisplay() == null ? null : Text.plain(p.getDisplay()),
                            format(p.getNumberFormat())));
            case ClientboundResetScorePacket p -> {
                if (p.getObjective() == null) {
                    scores.values().forEach(s -> s.remove(p.getOwner()));
                } else {
                    scores.getOrDefault(p.getObjective(), Map.of()).remove(p.getOwner());
                }
            }
            case ClientboundSetPlayerTeamPacket p -> team(p);
            case ClientboundSetActionBarTextPacket p -> actionBar(Text.plain(p.getText()));
            case ClientboundSystemChatPacket p -> {
                if (!p.isOverlay()) {
                    see("chat", Text.plain(p.getContent()));
                    return false;
                }
                actionBar(Text.plain(p.getContent()));
            }
            case ClientboundSetTitlesAnimationPacket p -> {
                titleTicks = p.getFadeIn() + p.getStay() + p.getFadeOut();
                titleTimed = true;
            }
            // Like the client, a title keeps the subtitle: servers send the subtitle first (Adventure, /title).
            case ClientboundSetTitleTextPacket p -> {
                title = Text.plain(p.getText());
                see("title", title);
                // Times apply to the one title that follows them; a title sent without any runs on the default.
                if (!titleTimed) {
                    titleTicks = TITLE_DEFAULT_TICKS;
                }
                titleTimed = false;
                titleAt = clock.getAsLong();
            }
            case ClientboundSetSubtitleTextPacket p -> {
                subtitle = Text.plain(p.getText());
                see("subtitle", subtitle);
            }
            // The last title stays reported; its subtitle is gone, so the next title shows without it.
            case ClientboundClearTitlesPacket p -> {
                subtitle = null;
                titleTicks = 0;
                titleTimed = false;
            }
            case ClientboundTabListPacket p -> {
                String header = Text.plain(p.getHeader());
                String footer = Text.plain(p.getFooter());
                tabHeader = (header + (footer.isEmpty() ? "" : " / " + footer)).strip();
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /**
     * An unrelated text inside a second is gone before a player reads it.
     * The same message with a new value (a countdown, a bar) is one live bar and is fine.
     */
    private void actionBar(String text) {
        see("actionbar", text);
        long now = clock.getAsLong();
        actionBarLast = now;
        boolean quick = actionBar != null && (now - actionBarAt) / 1_000_000 < ACTIONBAR_MIN_MS;
        if (quick && !actionBar.equals(text) && !LIVE_PART.matcher(actionBar).replaceAll("").equals(LIVE_PART.matcher(text).replaceAll(""))) {
            actionBarFlicker++;
            flickerFrom = actionBar;
            flickerTo = text;
        }
        if (!text.equals(actionBar)) {
            actionBarAt = now;
        }
        actionBar = text;
    }

    private void see(String channel, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        String entry = channel + " " + LEGACY_CODES.matcher(text).replaceAll("").strip();
        switch (channel) {
            case "sidebar" -> firstSidebarAt = firstSidebarAt == null ? clock.getAsLong() : firstSidebarAt;
            case "chat" -> firstChatAt = firstChatAt == null ? clock.getAsLong() : firstChatAt;
            case "title" -> {
                if (firstTitleAt == null) {
                    firstTitleAt = clock.getAsLong();
                    firstTitle = entry.substring("title ".length());
                }
            }
            default -> {
                // the time line follows the sidebar, title and chat: what a joining player reads first
            }
        }
        seen.remove(entry); // seen again: now among the newest
        if (seen.size() >= MAX_SEEN) {
            seen.remove(seen.iterator().next()); // a ticking countdown must not crowd out the final title
        }
        seen.add(entry);
    }

    /** What {@link #seen} holds, for objective checks (ADR 0132). */
    synchronized Set<String> seen() {
        return Set.copyOf(seen);
    }

    /**
     * How long after {@code since} (clock time, the join) the first sidebar, title and chat line came, such as
     * {@code sidebar 0.1 s, title 0.4 s ("Arena"), first chat 0.4 s}; what never came is left out.
     */
    synchronized String firstSeen(long since) {
        List<String> parts = new ArrayList<>();
        if (firstSidebarAt != null) {
            parts.add("sidebar " + seconds(firstSidebarAt - since));
        }
        if (firstTitleAt != null) {
            parts.add("title " + seconds(firstTitleAt - since) + " (\"" + firstTitle + "\")");
        }
        if (firstChatAt != null) {
            parts.add("first chat " + seconds(firstChatAt - since));
        }
        return String.join(", ", parts);
    }

    /** Nanoseconds as "1.2 s"; text that came before the join counts as at once. */
    static String seconds(long nanos) {
        return String.format(Locale.ROOT, "%.1f s", Math.max(0, nanos) / 1e9);
    }

    /** A new player_test call: what earlier calls showed no longer counts. */
    synchronized void clearSeen() {
        seen.clear();
    }

    synchronized void pack(String state) {
        pack = state;
    }

    private void boss(ClientboundBossEventPacket p) {
        UUID id = p.getUuid();
        Bar old = bars.get(id);
        switch (p.getAction()) {
            case ADD -> {
                bars.put(id, new Bar(Text.plain(p.getTitle()), p.getHealth(), p.getColor()));
                see("bossbar", Text.plain(p.getTitle()));
            }
            case REMOVE -> bars.remove(id);
            case UPDATE_HEALTH -> {
                if (old != null) {
                    bars.put(id, new Bar(old.title(), p.getHealth(), old.color()));
                }
            }
            case UPDATE_TITLE -> {
                if (old != null) {
                    bars.put(id, new Bar(Text.plain(p.getTitle()), old.health(), old.color()));
                    see("bossbar", Text.plain(p.getTitle()));
                }
            }
            case UPDATE_STYLE -> {
                if (old != null) {
                    bars.put(id, new Bar(old.title(), old.health(), p.getColor()));
                }
            }
            default -> {
                // flags (fog, dark sky) do not change what the bar says
            }
        }
    }

    private void team(ClientboundSetPlayerTeamPacket p) {
        String name = p.getTeamName();
        switch (p.getAction()) {
            case REMOVE -> {
                teams.remove(name);
                teamOf.values().removeIf(name::equals);
                return;
            }
            case CREATE, UPDATE -> teams.put(name, new Team(plain(p.getPlayerPrefix()), plain(p.getPlayerSuffix())));
            default -> {
                // members only
            }
        }
        if (p.getPlayers() != null) {
            for (String player : p.getPlayers()) {
                if (p.getAction() == TeamAction.REMOVE_PLAYER) {
                    teamOf.remove(player, name);
                } else {
                    teamOf.put(player, name);
                }
            }
        }
    }

    private static String plain(Component c) {
        return Text.raw(c);
    }

    synchronized String report() {
        List<String> lines = new ArrayList<>();
        for (Bar bar : bars.values()) {
            lines.add(String.format("bossbar \"%s\" %.0f%% %s", bar.title(), bar.health() * 100,
                    bar.color() == null ? "" : bar.color().name().toLowerCase(Locale.ROOT)).strip());
        }
        if (sidebar != null) {
            List<String> shown = sidebarRows();
            lines.add("sidebar \"" + objectives.getOrDefault(sidebar, sidebar) + "\": "
                    + (shown.isEmpty() ? "no lines" : String.join(" | ", shown)));
        }
        if (actionBar != null && !actionBar.isEmpty()) {
            lines.add("last actionbar: " + actionBar);
        }
        if (title != null && !title.isEmpty()) {
            lines.add("last title: " + title + (subtitle != null && !subtitle.isEmpty() ? " / " + subtitle : ""));
        }
        if (tabHeader != null && !tabHeader.isEmpty()) {
            lines.add("tab list: " + tabHeader);
        }
        lines.add("pack: " + pack);
        lines.addAll(findings());
        return String.join("\n", lines);
    }

    /** The sidebar's lines as shown, top first. */
    private List<String> sidebarRows() {
        return shownScores().stream().map(row -> line(row.getKey(), row.getValue())).toList();
    }

    /** The sidebar's scores the client draws, top first: highest score first, then by owner. */
    private List<Map.Entry<String, Score>> shownScores() {
        List<Map.Entry<String, Score>> rows = new ArrayList<>(scores.getOrDefault(sidebar, Map.of()).entrySet());
        rows.sort(Comparator.<Map.Entry<String, Score>>comparingInt(e -> -e.getValue().value())
                .thenComparing(Map.Entry::getKey));
        return rows.subList(0, Math.min(SIDEBAR_LINES, rows.size()));
    }

    /** The sidebar as the view draws it: the title, then each line with its score text apart, as the client does. */
    private List<Screen.Row> screenRows() {
        if (sidebar == null) {
            return List.of();
        }
        List<Screen.Row> rows = new ArrayList<>(List.of(new Screen.Row(objectives.getOrDefault(sidebar, sidebar), null)));
        String objectiveFormat = formats.get(sidebar);
        for (Map.Entry<String, Score> row : shownScores()) {
            Score score = row.getValue();
            String format = score.format() != null ? score.format() : objectiveFormat;
            String text = LEGACY_CODES.matcher(lineText(row.getKey(), score, true)).replaceAll("").strip();
            rows.add(new Screen.Row(text, format == null ? Integer.toString(score.value())
                    : format.isEmpty() ? null : format));
        }
        return rows;
    }

    /** A number format as {@link Score#format}; a styled format still shows the number. */
    private static String format(NumberFormat format) {
        return switch (format) {
            case BlankFormat _ -> "";
            case FixedFormat f -> LEGACY_CODES.matcher(Text.plain(f.getValue())).replaceAll("").strip();
            case null, default -> null;
        };
    }

    /** The sidebar's title then its lines; empty with no sidebar shown. For until. */
    synchronized List<String> sidebar() {
        if (sidebar == null) {
            return List.of();
        }
        List<String> all = new ArrayList<>(List.of(objectives.getOrDefault(sidebar, sidebar)));
        all.addAll(sidebarRows());
        return all;
    }

    /** The boss bars' titles. For until. */
    synchronized List<String> bossbars() {
        return bars.values().stream().map(Bar::title).toList();
    }

    /** The last action bar text, else null. For until. */
    synchronized String actionBar() {
        return actionBar;
    }

    /** The last title, else null. For until's miss report. */
    synchronized String title() {
        return title;
    }

    /** The screen as a client shows it now, for the view action: only the title and action bar still on screen. */
    synchronized Screen screen(String world, double x, double eyeY, double z, float yaw, float pitch,
                               List<String> hotbar, int selected, List<Screen.Entity> entities) {
        long now = clock.getAsLong();
        boolean titleOn = title != null && !title.isEmpty() && (now - titleAt) / 50_000_000L < titleTicks;
        boolean barOn = actionBar != null && !actionBar.isEmpty() && (now - actionBarLast) / 1_000_000 < ACTIONBAR_SHOWN_MS;
        List<Screen.Bar> shownBars = bars.values().stream().map(b -> new Screen.Bar(b.title(), b.health())).toList();
        return new Screen(world, x, eyeY, z, yaw, pitch, screenRows(), shownBars, titleOn ? title : null,
                titleOn && subtitle != null && !subtitle.isEmpty() ? subtitle : null, barOn ? actionBar : null,
                hotbar, selected, entities);
    }

    /** What would read badly on a real client, each with its fix. Measured only: nothing is generated or refused. */
    private List<String> findings() {
        List<String> out = new ArrayList<>();
        List<String> shown = new ArrayList<>(); // text a player reads, for raw JSON
        for (Bar bar : bars.values()) {
            shown.add(bar.title());
            if (bar.title().isEmpty()) {
                out.add("HUD FINDING: a boss bar has an empty title. Fix: give it a title, or remove the bar.");
            }
        }
        if (sidebar != null) {
            Map<String, Score> rows = scores.getOrDefault(sidebar, Map.of());
            if (rows.size() > SIDEBAR_LINES) {
                out.add("HUD FINDING: the sidebar has " + rows.size() + " lines and a client draws " + SIDEBAR_LINES
                        + ". Fix: cut it to " + SIDEBAR_LINES + " or fewer, or move the rest to the tab list or a menu.");
            }
            int widest = 0;
            for (Map.Entry<String, Score> row : rows.entrySet()) {
                String text = lineText(row.getKey(), row.getValue(), false);
                shown.add(text);
                widest = Math.max(widest, LEGACY_CODES.matcher(text).replaceAll("").strip().length());
            }
            if (widest > SIDEBAR_WIDTH) {
                out.add("HUD FINDING: a sidebar line is " + widest + " characters wide, over " + SIDEBAR_WIDTH
                        + ". Fix: shorten it so it does not crowd the screen.");
            }
        }
        shown.add(actionBar);
        shown.add(title);
        shown.add(subtitle);
        shown.add(tabHeader);
        if (shown.stream().anyMatch(t -> t != null && RAW_JSON.matcher(t).find())) {
            out.add("HUD FINDING: raw JSON shows as text in the HUD. Fix: turn it into formatted "
                    + "text before sending, not the JSON string as plain text.");
        }
        if (actionBarFlicker > 0) {
            out.add("HUD FINDING: the action bar was replaced " + actionBarFlicker + " time"
                    + (actionBarFlicker == 1 ? "" : "s") + " within 1 s (\"" + flickerFrom + "\" -> \"" + flickerTo
                    + "\"). Fix: keep one message on screen for at least a second; "
                    + "a value that ticks inside one message is fine.");
        }
        boolean titleOn = (clock.getAsLong() - titleAt) / 50_000_000L < titleTicks; // still on screen
        if (title != null && !title.isEmpty() && titleTicks > TITLE_MAX_TICKS && titleOn) {
            out.add("HUD FINDING: the title stays " + titleTicks / 20 + " s and nothing cleared it. Fix: shorter "
                    + "title times (stay 40 to 70 ticks), or clear it with clearTitle.");
        }
        if (pack.startsWith("FAILED")) {
            out.add("HUD FINDING: the resource pack failed (" + pack + "). Fix: serve it at a URL a client reaches, "
                    + "with the SHA-1 of the file you serve.");
        }
        return out;
    }

    private String line(String owner, Score score) {
        String text = LEGACY_CODES.matcher(lineText(owner, score, true)).replaceAll("").strip();
        String format = score.format() != null ? score.format() : formats.get(sidebar);
        // A blank number format (26.x sidebars) draws no number; a fixed one draws its text instead.
        return format == null ? text + " " + score.value() : format.isEmpty() ? text : text + " " + format;
    }

    /** The line's words; a colour-code owner is how sidebar plugins name a line, so findings leave it out. */
    private String lineText(String owner, Score score, boolean withOwner) {
        String text;
        // Sidebar plugins name their lines with colour codes and put the words in a team prefix.
        // Minestom's sidebar sends an empty display and puts the words in the team prefix.
        if (score.display() != null && !score.display().isEmpty()) {
            text = score.display();
        } else {
            Team team = teams.get(teamOf.get(owner));
            String name = withOwner || team == null ? owner : "";
            // An empty display with no team is a blank line (vanilla Sidebar's spacer), not an unnamed one.
            text = team != null ? (team.prefix() + name + team.suffix()).strip()
                    : score.display() != null ? "" : name;
        }
        return text;
    }
}
