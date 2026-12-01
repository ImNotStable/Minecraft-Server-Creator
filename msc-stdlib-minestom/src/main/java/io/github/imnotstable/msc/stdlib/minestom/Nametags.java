package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.text.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.color.TeamColor;
import net.minestom.server.entity.Player;
import net.minestom.server.scoreboard.Team;
import net.minestom.server.scoreboard.TeamManager;

import java.util.Locale;

/**
 * Prefixes, suffixes and name colours over heads and in the tab list: ranks, teams, roles. One team per player on
 * Minestom's team manager, so it shows for everyone. Same calls as the Paper {@code Nametags}.
 *
 * <pre>{@code
 * Nametags.set(player, "<red>[RED] ", "", NamedTextColor.RED);
 * Nametags.clear(player);
 * }</pre>
 */
public final class Nametags {
    private Nametags() {}

    /** Sets the tag; a null {@code color} keeps the team's current colour. Prefix and suffix are MiniMessage. */
    public static void set(Player player, String prefix, String suffix, NamedTextColor color) {
        TeamManager teams = MinecraftServer.getTeamManager();
        String name = teamName(player);
        Team team = teams.getTeam(name);
        if (team == null) {
            team = teams.createTeam(name);
        }
        team.updatePrefix(Text.mm(prefix));
        team.updateSuffix(Text.mm(suffix));
        if (color != null) {
            team.updateTeamColor(teamColor(color));
        }
        team.addMember(player.getUsername());
    }

    public static void clear(Player player) {
        MinecraftServer.getTeamManager().deleteTeam(teamName(player));
    }

    private static TeamColor teamColor(NamedTextColor color) {
        return TeamColor.valueOf(NamedTextColor.NAMES.keyOrThrow(color).toUpperCase(Locale.ROOT));
    }

    private static String teamName(Player p) {
        return "msc_" + p.getUuid().toString().substring(0, 12);
    }
}
