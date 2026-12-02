package io.github.imnotstable.msc.stdlib.bungeecord;

import java.time.Duration;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.Title;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/**
 * Titles, subtitles and action bar messages with MiniMessage text.
 * Platform: BungeeCord has title and action bar only; no sounds or boss bars.
 */
public final class Feedback {
    private Feedback() {}

    /** Text above the hotbar, with placeholders as in {@link BungeeText#mm}. */
    public static void actionBar(ProxiedPlayer to, String miniMessage, Object... placeholders) {
        to.sendMessage(ChatMessageType.ACTION_BAR, BungeeText.mm(miniMessage, placeholders));
    }

    /** A title and subtitle with the standard fade in, stay and fade out. */
    public static void title(ProxiedPlayer to, String title, String subtitle, Object... placeholders) {
        var times = io.github.imnotstable.msc.stdlib.ui.Feedback.TIMES;
        title(to, ProxyServer.getInstance().createTitle(), title, subtitle, times.fadeIn(), times.stay(),
                times.fadeOut(), placeholders);
    }

    /** A title and subtitle with your own fade in, stay and fade out. */
    public static void title(ProxiedPlayer to, String title, String subtitle, Duration fadeIn, Duration stay,
                             Duration fadeOut) {
        title(to, ProxyServer.getInstance().createTitle(), title, subtitle, fadeIn, stay, fadeOut);
    }

    /** Only a subtitle (the title line empty). */
    public static void subtitle(ProxiedPlayer to, String subtitle, Object... placeholders) {
        title(to, "", subtitle, placeholders);
    }

    static void title(ProxiedPlayer to, Title packet, String title, String subtitle, Duration fadeIn, Duration stay,
                      Duration fadeOut, Object... placeholders) {
        to.sendTitle(packet.title(BungeeText.mm(title, placeholders))
                .subTitle(BungeeText.mm(subtitle, placeholders))
                .fadeIn((int) (fadeIn.toMillis() / 50))
                .stay((int) (stay.toMillis() / 50))
                .fadeOut((int) (fadeOut.toMillis() / 50)));
    }
}
