package io.github.imnotstable.msc.stdlib.vanilla;

import com.mojang.math.Transformation;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import io.github.imnotstable.msc.stdlib.util.ChunkHolds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import org.joml.Vector3f;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Floating text (a text display entity): lobby leaderboards, labels. Lines join with newlines. A hologram keeps its
 * chunk loaded until {@code remove()} (a forced chunk, shared by the holograms in one chunk, left forced if the game
 * forced it first), so a leaderboard keeps updating with no player near. The forced chunks are un-forced when the server
 * stops; after a crash, run {@code forceload remove} on the hologram chunks once.
 * Known limit: displays saved by a build before the tag (#318) carry no tag and are never swept; clear them once with
 * {@code kill @e[type=text_display]}, run once before the game spawns its holograms (for example right after the first
 * start on the new build): it also kills live displays and leaves their handles invalid.
 *
 * <pre>{@code
 * Hologram top = Hologram.spawn(level, new Vec3(0, 65, 0), Component.literal("Top killers"), Component.literal("1. Alex"));
 * }</pre>
 */
public final class Hologram {
    // shortcut: the text display's setters are private in Minecraft; reflection reaches them (names are stable now that
    // Minecraft ships unobfuscated). Switch to an access widener if this library becomes a full mod.
    private static final Method SET_TEXT = method(Display.TextDisplay.class, "setText", Component.class);
    private static final Method SET_BILLBOARD = method(Display.class, "setBillboardConstraints", Display.BillboardConstraints.class);
    private static final Method SET_BACKGROUND = method(Display.TextDisplay.class, "setBackgroundColor", int.class);
    private static final Method SET_TRANSFORMATION = method(Display.class, "setTransformation", Transformation.class);
    private static final Method GET_FLAGS = method(Display.TextDisplay.class, "getFlags");
    private static final Method SET_FLAGS = method(Display.TextDisplay.class, "setFlags", byte.class);

    /** Scoreboard tag on every hologram's display. */
    static final String TAG = "msc_hologram";
    // Minecraft has no "do not save" flag on an entity, so the display is written to the chunk: a tagged display this
    // run did not spawn is a leftover from the last run, and Hooks.tick discards it.
    private static final Set<UUID> LIVE = ConcurrentHashMap.newKeySet();

    private record Chunk(ServerLevel level, int x, int z) {}

    private static final ChunkHolds<Chunk> HOLDS = new ChunkHolds<>();

    private final Display.TextDisplay display;
    private Chunk chunk; // null until spawn forces a chunk, and again once removed

    private Hologram(Display.TextDisplay display) {
        this.display = display;
    }

    private static Method method(Class<?> owner, String name, Class<?>... types) {
        try {
            Method m = owner.getDeclaredMethod(name, types);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Minecraft changed Display: " + name, e);
        }
    }

    private Object call(Method m, Object... args) {
        try {
            return m.invoke(display, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Spawns turning to face each viewer. Platform: Minecraft saves it with the chunk, so the library discards saved copies on restart (spawn again on start); keeps its chunk loaded (forced) until {@code remove()} or server stop. */
    public static Hologram spawn(ServerLevel level, Vec3 at, Component... lines) {
        Display.TextDisplay d = EntityTypes.TEXT_DISPLAY.create(level, EntitySpawnReason.COMMAND);
        if (d == null) {
            throw new IllegalStateException("Cannot create a text display");
        }
        d.setPos(at.x(), at.y(), at.z());
        Hologram h = new Hologram(d);
        h.call(SET_BILLBOARD, Display.BillboardConstraints.CENTER);
        h.lines(lines);
        h.track();
        // addFreshEntity into an unloaded chunk spawns nothing: force the chunk first. setChunkForced is true only when it changed the flag.
        h.chunk = new Chunk(level, ((int) Math.floor(at.x())) >> 4, ((int) Math.floor(at.z())) >> 4);
        HOLDS.acquire(h.chunk, () -> level.setChunkForced(h.chunk.x(), h.chunk.z(), true));
        level.addFreshEntity(d);
        return h;
    }

    public Hologram lines(Component... lines) {
        Component text = Component.empty();
        for (int i = 0; i < lines.length; i++) {
            text = text.copy().append(i == 0 ? Component.empty() : Component.literal("\n")).append(lines[i]);
        }
        call(SET_TEXT, text);
        return this;
    }

    public Hologram text(Component text) {
        call(SET_TEXT, text);
        return this;
    }

    /** Size: 1 normal, 2 double. */
    public Hologram scale(float scale) {
        call(SET_TRANSFORMATION, new Transformation(null, null, new Vector3f(scale, scale, scale), null));
        return this;
    }

    public Hologram shadow(boolean shadow) {
        return flag(Display.TextDisplay.FLAG_SHADOW, shadow);
    }

    /** Visible through blocks. */
    public Hologram seeThrough(boolean see) {
        return flag(Display.TextDisplay.FLAG_SEE_THROUGH, see);
    }

    private Hologram flag(byte mask, boolean on) {
        byte flags = (byte) call(GET_FLAGS);
        call(SET_FLAGS, (byte) (on ? flags | mask : flags & ~mask));
        return this;
    }

    /** {@code FIXED} keeps it facing one way (a sign on a wall); {@code CENTER} turns to each viewer. */
    public Hologram billboard(Display.BillboardConstraints billboard) {
        call(SET_BILLBOARD, billboard);
        return this;
    }

    /** ARGB background, 0 for none. */
    public Hologram background(int argb) {
        call(SET_BACKGROUND, argb);
        return this;
    }

    public Hologram teleport(Vec3 to) {
        display.teleportTo(to.x(), to.y(), to.z());
        return this;
    }

    void track() {
        display.addTag(TAG);
        LIVE.add(display.getUUID());
    }

    /** Un-forces every chunk this run forced: Minecraft saves forced chunks, so they would stay held after a restart. */
    static void releaseChunks() {
        HOLDS.drainTaken(c -> c.level().setChunkForced(c.x(), c.z(), false));
    }

    /** True for a hologram display left in a chunk by an earlier run. */
    static boolean stale(net.minecraft.world.entity.Entity e) {
        return e instanceof Display.TextDisplay && e.entityTags().contains(TAG) && !LIVE.contains(e.getUUID());
    }

    /** Discards the leftover displays in every loaded level; called every few seconds from the tick hook. */
    static void sweep(net.minecraft.server.MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            // Collect first: discard() removes from the entity map being iterated (fastutil skips entries silently).
            List<net.minecraft.world.entity.Entity> stale = new ArrayList<>();
            level.getAllEntities().forEach(e -> {
                if (stale(e)) {
                    stale.add(e);
                }
            });
            stale.forEach(net.minecraft.world.entity.Entity::discard);
        }
    }

    public void remove() {
        LIVE.remove(display.getUUID());
        display.discard();
        Chunk c = chunk;
        chunk = null;
        if (c != null) {
            HOLDS.release(c, () -> c.level().setChunkForced(c.x(), c.z(), false));
        }
    }

    /** False once removed. */
    public boolean valid() {
        return display.isAlive();
    }

    public Display.TextDisplay entity() {
        return display;
    }
}
