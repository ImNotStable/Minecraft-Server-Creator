package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.bot.Bot;

/** Lets core-package tests hand PlayerTools a joined player without a Minecraft server. */
public final class PlayerToolsAccess {
    private PlayerToolsAccess() {
    }

    public static Bot adopt(PlayerTools players, Bot bot) {
        return players.adopt(bot);
    }

    /** Joins through the test bot factory instead of a game server. */
    public static void rejoin(PlayerTools players, java.util.function.Function<String, Bot> join) {
        players.joining = (name, proxy, gamemode, out) -> {
            Bot bot = players.adopt(join.apply(name));
            out.append("joined as ").append(name);
            return bot;
        };
    }

    public static boolean joined(PlayerTools players) {
        return players.joined();
    }
}
