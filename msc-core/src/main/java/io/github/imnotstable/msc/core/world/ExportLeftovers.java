package io.github.imnotstable.msc.core.world;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * What dev work leaves in a world that a production server should not inherit (ADR 0136): non-default gamerules and
 * forceloaded chunks, read from the 26.x world files. It lists, never changes: each line names the server_command that
 * fixes it.
 *
 * <p>26.x layout (checked on real Paper and Fabric 26.3 worlds): gamerules are saved data {@code game_rules.dat} with
 * namespaced snake_case ids, booleans as bytes and integers as ints, in {@code <world>/data/minecraft/} (vanilla,
 * Fabric, NeoForge) or per dimension in {@code <world>/dimensions/<ns>/<dim>/data/minecraft/} (Paper). Forced chunks
 * are the {@code minecraft:forced} entries of {@code data.tickets} in each dimension's {@code chunk_tickets.dat}.
 */
public final class ExportLeftovers {
    private static final String OVERWORLD = "minecraft:overworld";
    /** Every rule of {@code net.minecraft.world.level.gamerules.GameRules} in 26.3 with its default. */
    static final Map<String, String> RULE_DEFAULTS = parse("""
            advance_time true
            advance_weather true
            allow_entering_nether_using_portals true
            block_drops true
            block_explosion_drop_decay true
            command_blocks_work true
            command_block_output true
            drowning_damage true
            elytra_movement_check true
            ender_pearls_vanish_on_death true
            entity_drops true
            fall_damage true
            fire_damage true
            fire_spread_radius_around_player 128
            forgive_dead_players true
            freeze_damage true
            global_sound_events true
            immediate_respawn false
            keep_inventory false
            lava_source_conversion false
            limited_crafting false
            locator_bar true
            log_admin_commands true
            max_block_modifications 32768
            max_command_forks 65536
            max_command_sequence_length 65536
            max_entity_cramming 24
            max_minecart_speed 8
            max_snow_accumulation_height 1
            mob_drops true
            mob_explosion_drop_decay true
            mob_griefing true
            natural_health_regeneration true
            player_movement_check true
            players_nether_portal_creative_delay 0
            players_nether_portal_default_delay 80
            players_sleeping_percentage 100
            projectiles_can_break_blocks true
            pvp true
            raids true
            random_tick_speed 3
            reduced_debug_info false
            respawn_radius 10
            send_command_feedback true
            show_advancement_messages true
            show_death_messages true
            spawner_blocks_work true
            spawn_mobs true
            spawn_monsters true
            spawn_patrols true
            spawn_phantoms true
            spawn_wandering_traders true
            spawn_wardens true
            spectators_generate_chunks true
            spread_vines true
            tnt_explodes true
            tnt_explosion_drop_decay false
            universal_anger false
            water_source_conversion true
            """);

    private ExportLeftovers() {
    }

    /** One line per non-default gamerule, with the command that restores the default. Unknown (mod) rules are skipped. */
    public static List<String> gamerules(Path run, List<String> worlds) throws IOException {
        List<String> out = new ArrayList<>();
        for (String world : worlds) {
            List<Map.Entry<String, Path>> files = new ArrayList<>();
            files.add(Map.entry(OVERWORLD, run.resolve(world).resolve("data/minecraft/game_rules.dat")));
            files.addAll(perDimension(run.resolve(world), "game_rules.dat").entrySet());
            for (Map.Entry<String, Path> f : files) {
                for (Map.Entry<String, Object> rule : child(read(f.getValue()), "data").entrySet()) {
                    String id = rule.getKey().substring(rule.getKey().indexOf(':') + 1);
                    String def = RULE_DEFAULTS.get(id);
                    String now = switch (rule.getValue()) {
                        case Byte b -> String.valueOf(b != 0);
                        case Integer i -> String.valueOf(i);
                        default -> null;
                    };
                    if (def != null && now != null && !now.equals(def)) {
                        out.add("gamerule " + id + " is " + now + " in " + where(world, f.getKey()) + " (default "
                                + def + "): server_command \"" + in(f.getKey()) + "gamerule " + id + " " + def + "\"");
                    }
                }
            }
        }
        return out;
    }

    /** One line per dimension with forceloaded chunks, with the command that frees them. */
    public static List<String> forceloaded(Path run, List<String> worlds) throws IOException {
        List<String> out = new ArrayList<>();
        for (String world : worlds) {
            forcedChunks(run, world).forEach((dim, forced) -> out.add(forced + " forceloaded chunk(s) in "
                    + where(world, dim) + ": server_command \"" + in(dim) + "forceload remove all\""));
        }
        return out;
    }

    /** Forceloaded chunks per dimension id of one world folder, as last saved; dimensions with none are left out. */
    static Map<String, Long> forcedChunks(Path run, String world) throws IOException {
        Map<String, Long> out = new LinkedHashMap<>();
        for (Map.Entry<String, Path> f : perDimension(run.resolve(world), "chunk_tickets.dat").entrySet()) {
            long forced = child(read(f.getValue()), "data").get("tickets") instanceof List<?> tickets
                    ? tickets.stream().filter(t -> t instanceof Map<?, ?> m
                            && "minecraft:forced".equals(m.get("type"))).count() : 0;
            if (forced > 0) {
                out.put(f.getKey(), forced);
            }
        }
        return out;
    }

    /** {@code <world>/dimensions/<ns>/<dim>/data/minecraft/<file>} by dimension id, for the files that exist. */
    private static Map<String, Path> perDimension(Path world, String file) throws IOException {
        Map<String, Path> out = new LinkedHashMap<>();
        Path dims = world.resolve("dimensions");
        if (!Files.isDirectory(dims)) {
            return out;
        }
        try (Stream<Path> namespaces = Files.list(dims)) {
            for (Path ns : namespaces.filter(Files::isDirectory).sorted().toList()) {
                try (Stream<Path> names = Files.list(ns)) {
                    for (Path dim : names.sorted().toList()) {
                        Path path = dim.resolve("data/minecraft").resolve(file);
                        if (Files.isRegularFile(path)) {
                            out.put(ns.getFileName() + ":" + dim.getFileName(), path);
                        }
                    }
                }
            }
        }
        return out;
    }

    static String where(String world, String dimension) {
        return dimension.equals(OVERWORLD) ? world : world + " (" + dimension + ")";
    }

    static String in(String dimension) {
        return dimension.equals(OVERWORLD) ? "" : "execute in " + dimension + " run ";
    }

    private static Map<String, String> parse(String table) {
        Map<String, String> out = new LinkedHashMap<>();
        table.lines().map(l -> l.split(" ")).forEach(p -> out.put(p[0], p[1]));
        return Map.copyOf(out);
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
