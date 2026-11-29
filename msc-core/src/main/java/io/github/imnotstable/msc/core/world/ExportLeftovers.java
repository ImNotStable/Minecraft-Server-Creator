package io.github.imnotstable.msc.core.world;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What dev work leaves in a world that a production server should not inherit (ADR 0135): non-default gamerules and
 * forceloaded chunks, read from the world files. It lists, never changes: each line names the server_command that fixes it.
 */
public final class ExportLeftovers {
    /**
     * Vanilla's defaults for the rules MSC's guides touch. shortcut: a rule missing here is not reported, and a
     * default a newer Minecraft changes reports falsely; extend when a release moves one.
     */
    private static final Map<String, String> RULE_DEFAULTS = Map.ofEntries(Map.entry("doDaylightCycle", "true"),
            Map.entry("doWeatherCycle", "true"), Map.entry("doMobSpawning", "true"), Map.entry("doMobLoot", "true"),
            Map.entry("mobGriefing", "true"), Map.entry("keepInventory", "false"), Map.entry("doFireTick", "true"),
            Map.entry("doImmediateRespawn", "false"), Map.entry("announceAdvancements", "true"),
            Map.entry("commandBlockOutput", "true"), Map.entry("doTileDrops", "true"),
            Map.entry("doEntityDrops", "true"), Map.entry("naturalRegeneration", "true"),
            Map.entry("randomTickSpeed", "3"), Map.entry("doInsomnia", "true"), Map.entry("pvp", "true"));

    private ExportLeftovers() {
    }

    /** One line per world: its non-default gamerules, each with the command that restores the default. */
    public static List<String> gamerules(Path run, List<String> worlds) throws IOException {
        List<String> out = new ArrayList<>();
        for (String world : worlds) {
            Map<String, Object> rules = child(child(read(run.resolve(world).resolve("level.dat")), "Data"), "GameRules");
            for (Map.Entry<String, String> d : RULE_DEFAULTS.entrySet()) {
                Object now = rules.get(d.getKey());
                if (now != null && !String.valueOf(now).equals(d.getValue())) {
                    out.add("gamerule " + d.getKey() + " is " + now + " in " + world + " (default " + d.getValue()
                            + "): server_command \"gamerule " + d.getKey() + " " + d.getValue() + "\"");
                }
            }
        }
        return out;
    }

    /** One line per world with forceloaded chunks, with the command that frees them. */
    public static List<String> forceloaded(Path run, List<String> worlds) throws IOException {
        List<String> out = new ArrayList<>();
        for (String world : worlds) {
            for (String file : List.of("data/chunks.dat", "data/minecraft/chunks.dat")) {
                Object forced = child(read(run.resolve(world).resolve(file)), "data").get("Forced");
                if (forced instanceof long[] chunks && chunks.length > 0) {
                    out.add(chunks.length + " forceloaded chunk(s) in " + world + ": server_command \"forceload "
                            + "remove all\"");
                }
            }
        }
        return out;
    }

    private static Map<String, Object> read(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            return Map.of();
        }
        try (InputStream in = Files.newInputStream(file)) {
            return Nbt.read(in);
        } catch (IOException e) {
            return Map.of(); // an unreadable file is not a leftover to report: the export itself does not read it
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> child(Map<String, Object> parent, String key) {
        return parent.get(key) instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }
}
