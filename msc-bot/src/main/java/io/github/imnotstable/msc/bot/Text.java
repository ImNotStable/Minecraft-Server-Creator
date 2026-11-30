package io.github.imnotstable.msc.bot;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.event.ClickEvent;

/**
 * Chat components as plain text: literal text as is, the chat translations as the client shows them, other
 * translatable text from the client's own language file when MSC_CLIENT_JAR names the user's client jar, else as its
 * key and arguments.
 */
final class Text {
    private static final String LANG_FILE = "assets/minecraft/lang/en_us.json";
    private static final Pattern FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([sd%])");
    /** The client's English texts, read once from the user's own jar at run time: nothing from Mojang is shipped. */
    private static volatile Map<String, String> lang;

    /** The client's English text of the chat translations, which every platform's chat should read alike. */
    private static final Map<String, String> CHAT = Map.of(
            "chat.type.text", "<%s> %s",
            "chat.type.announcement", "[%s] %s",
            "chat.type.emote", "* %s %s");

    private Text() {
    }

    private static Map<String, String> lang() {
        Map<String, String> l = lang;
        if (l == null) {
            // shortcut: read straight from the environment like WorldTools.renderer; move both to CoreConfig together.
            String jar = System.getenv("MSC_CLIENT_JAR");
            l = jar == null || jar.isBlank() ? Map.of() : readLang(Path.of(jar));
            lang = l;
        }
        return l;
    }

    /** Use these texts instead of the client jar's (tests). */
    static void useLang(Map<String, String> texts) {
        lang = texts;
    }

    /** The English language file of a client jar; empty when the jar or the file is missing or unreadable. */
    static Map<String, String> readLang(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry(LANG_FILE);
            if (entry == null) {
                return Map.of();
            }
            try (Reader in = new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8)) {
                Map<String, String> read = new Gson().fromJson(in, new TypeToken<Map<String, String>>() { }.getType());
                return read == null ? Map.of() : Map.copyOf(read);
            }
        } catch (IOException | RuntimeException e) {
            return Map.of(); // no readable jar: keys and arguments, as without one
        }
    }

    /** The client's text for a translation, else null; a server's fallback text counts only for a key it lacks. */
    private static String format(TranslatableComponent t) {
        String text = lang().get(t.key());
        return text != null || t.fallback() != null ? text : CHAT.get(t.key());
    }

    static String plain(Component c) {
        return raw(c).strip();
    }

    static String chatLine(Component c) {
        if (c == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        append(c, out, true);
        return out.toString().strip();
    }

    /**
     * A menu title. The client turns a translation key into words from its language file, which the bot does not
     * have, so a bare key such as {@code entity.minecraft.villager.farmer} becomes its last part, "Farmer".
     */
    static String title(Component c) {
        if (c instanceof TranslatableComponent t && t.fallback() == null && format(t) == null && c.children().isEmpty()) {
            String key = t.key();
            String word = key.substring(key.lastIndexOf('.') + 1).replace('_', ' ');
            return word.isEmpty() ? key : Character.toUpperCase(word.charAt(0)) + word.substring(1);
        }
        return plain(c);
    }

    /**
     * The parts of a chat line that run a command when clicked, each with its own text (and its children's), as the
     * player sees it to click.
     */
    static java.util.List<TestPlayer.Clickable> clickables(Component c) {
        java.util.List<TestPlayer.Clickable> out = new java.util.ArrayList<>();
        collect(c, out);
        return out;
    }

    private static void collect(Component c, java.util.List<TestPlayer.Clickable> out) {
        if (c == null) {
            return;
        }
        ClickEvent<?> click = c.clickEvent();
        if (click != null && click.action() == ClickEvent.Action.RUN_COMMAND
                && click.payload() instanceof ClickEvent.Payload.Text command) {
            out.add(new TestPlayer.Clickable(plain(c), command.value()));
            return; // a child inherits its parent's click
        }
        for (Component child : c.children()) {
            collect(child, out);
        }
    }

    /** Plain text with its spaces kept, for pieces joined later such as a team prefix. */
    static String raw(Component c) {
        if (c == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        append(c, out, false);
        return out.toString();
    }

    private static final String NO_ARGUMENTS =
            " (sent without its arguments: fix in your code)";

    private static final String ENTITY_KEY_PREFIX = "entity.minecraft.";

    private static void appendArgument(Component c, StringBuilder out, boolean shortEntities) {
        if (shortEntities && c instanceof TranslatableComponent t && t.key().startsWith(ENTITY_KEY_PREFIX)
                && t.fallback() == null && t.arguments().isEmpty() && t.children().isEmpty() && format(t) == null) {
            out.append(t.key().substring(ENTITY_KEY_PREFIX.length()));
        } else {
            append(c, out, shortEntities);
        }
    }

    private static void append(Component c, StringBuilder out, boolean shortEntities) {
        if (c instanceof TextComponent t) {
            out.append(t.content());
        } else if (c instanceof TranslatableComponent t && format(t) != null) {
            // Rendered as the client does: chat lines some servers (Minestom) send as translations, death messages.
            String text = format(t);
            Matcher m = FORMAT.matcher(text);
            StringBuilder line = new StringBuilder();
            int next = 0;
            int at = 0;
            while (m.find()) {
                line.append(text, at, m.start());
                if (m.group().equals("%%")) {
                    line.append('%');
                } else {
                    int i = m.group(1) != null ? Integer.parseInt(m.group(1)) - 1 : next++;
                    if (i < 0 || i >= t.arguments().size()) {
                        // The client shows the template unchanged when an argument is missing; so does the report.
                        line.setLength(0);
                        line.append(text).append(NO_ARGUMENTS);
                        at = text.length();
                        break;
                    }
                    appendArgument(t.arguments().get(i).asComponent(), line, shortEntities);
                }
                at = m.end();
            }
            out.append(line).append(text, at, text.length());
        } else if (c instanceof TranslatableComponent t) {
            String fallback = t.fallback();
            out.append(fallback != null ? fallback : t.key());
            if (!t.arguments().isEmpty()) {
                out.append(" (");
                boolean first = true;
                for (TranslationArgument a : t.arguments()) {
                    if (!first) {
                        out.append(", ");
                    }
                    first = false;
                    appendArgument(a.asComponent(), out, shortEntities);
                }
                out.append(')');
            }
        }
        for (Component child : c.children()) {
            append(child, out, shortEntities);
        }
    }
}
