package io.github.imnotstable.msc.stdlib.vanilla;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;

import java.util.Optional;
import java.util.UUID;

/**
 * Prefixes, suffixes and name colours over heads and in the tab list: ranks, teams, roles. Uses one team per player on
 * the server's main scoreboard, so it shows for everyone. A player is in one team per scoreboard: setting a nametag moves
 * them out of any team the game or a command put them in.
 *
 * <pre>{@code
 * Nametags.set(player, Component.literal("[RED] "), Component.empty(), TeamColor.RED);
 * Nametags.clear(player);
 * }</pre>
 */
public final class Nametags {
    private Nametags() {}

    /** Set the player's prefix, suffix and name colour ({@code color} may be null to keep the current one). */
    public static void set(ServerPlayer player, Component prefix, Component suffix, TeamColor color) {
        set(Hooks.server().getScoreboard(), player, prefix, suffix, color);
    }

    /**
     * The same on a given scoreboard. Only a server scoreboard sends teams to players: a plain
     * {@code new Scoreboard()} shows nothing.
     */
    public static void set(Scoreboard board, ServerPlayer player, Component prefix, Component suffix, TeamColor color) {
        apply(board, player.getUUID(), player.getScoreboardName(), prefix, suffix, color);
    }

    public static void clear(ServerPlayer player) {
        clear(Hooks.server().getScoreboard(), player);
    }

    public static void clear(Scoreboard board, ServerPlayer player) {
        PlayerTeam team = board.getPlayerTeam(teamName(player.getUUID()));
        if (team != null) {
            board.removePlayerTeam(team);
        }
    }

    static PlayerTeam apply(Scoreboard board, UUID id, String entry, Component prefix, Component suffix, TeamColor color) {
        String name = teamName(id);
        PlayerTeam team = board.getPlayerTeam(name);
        if (team == null) {
            team = board.addPlayerTeam(name);
        }
        team.setPlayerPrefix(prefix);
        team.setPlayerSuffix(suffix);
        if (color != null) {
            team.setColor(Optional.of(color));
        }
        board.addPlayerToTeam(entry, team);
        return team;
    }

    static String teamName(UUID id) {
        return "msc_" + id.toString().substring(0, 12);
    }
}
