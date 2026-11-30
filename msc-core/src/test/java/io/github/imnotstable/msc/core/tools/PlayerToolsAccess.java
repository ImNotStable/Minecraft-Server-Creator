package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.process.ServerAddress;
import java.util.function.BiFunction;

/** Lets core-package tests hand PlayerTools a joined player without a Minecraft server. */
public final class PlayerToolsAccess {
    private PlayerToolsAccess() {
    }

    public static Bot adopt(PlayerTools players, Bot bot) {
        return players.adopt(bot);
    }

    /** Joins through the test bot factory instead of a game server. */
    public static void rejoin(PlayerTools players, java.util.function.Function<String, Bot> join) {
        players.joining = (name, proxy, gamemode, out, unconfirmedPorts) -> {
            Bot bot = players.adopt(join.apply(name));
            out.append("joined as ").append(name);
            return bot;
        };
    }

    /** Replaces only the network connection, retaining address selection and join reporting. */
    public static void gameConnection(PlayerTools players, BiFunction<String, ServerAddress, Bot> connect) {
        players.gameConnection = (name, proxy, address) -> connect.apply(name, address);
    }

    public static boolean joined(PlayerTools players) {
        return players.joined();
    }
}
