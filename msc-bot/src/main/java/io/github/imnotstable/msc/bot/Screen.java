package io.github.imnotstable.msc.bot;

import java.util.List;

/**
 * What one {@code view} step saw: the eye pose and the HUD on screen at that moment, for the core to render as the
 * player's screen (ADR 0152). Shared with bots in their own class loader, so it holds only JDK types and {@link Bar}.
 *
 * @param world    the world the player is in, or null while unknown
 * @param sidebar  the sidebar's title then its lines, top first; empty with no sidebar
 * @param title    the title on screen now, or null; {@code subtitle} likewise
 * @param actionBar the action bar on screen now, or null
 * @param hotbar   the nine hotbar slots' item names, "" for an empty slot
 * @param selected the held hotbar slot, 0 to 8
 */
public record Screen(String world, double x, double eyeY, double z, float yaw, float pitch, List<String> sidebar,
                     List<Bar> bossBars, String title, String subtitle, String actionBar, List<String> hotbar,
                     int selected) {
    public Screen {
        sidebar = List.copyOf(sidebar);
        bossBars = List.copyOf(bossBars);
        hotbar = List.copyOf(hotbar);
    }

    /** A boss bar: its title and how full it is, 0 to 1. */
    public record Bar(String title, float progress) {
    }

    /** "sidebar 7 lines, 1 boss bar, title shown": what is on screen besides the hotbar. */
    public String summary() {
        int lines = Math.max(0, sidebar.size() - 1);
        return (sidebar.isEmpty() ? "no sidebar" : "sidebar " + lines + (lines == 1 ? " line" : " lines")) + ", "
                + bossBars.size() + (bossBars.size() == 1 ? " boss bar" : " boss bars")
                + (title != null ? ", title shown" : "") + (actionBar != null ? ", action bar shown" : "");
    }
}
