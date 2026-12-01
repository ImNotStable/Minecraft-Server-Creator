package io.github.imnotstable.msc.stdlib.vanilla;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Playing a sound you chose to one player: {@code Sounds.play(player, "block.amethyst_block.chime", 0.8f, 1.3f)}. No stock sounds (ADR 0106). */
public final class Sounds {
    private Sounds() {}

    /**
     * Heard only by {@code player}. {@code key} is a sound id: {@code block.amethyst_block.chime} (the
     * {@code minecraft:} namespace) or a pack sound such as {@code mygame:ui.click}. An id the registry lacks is sent as
     * a variable-range event, as {@code /playsound} does, so the client plays it from the pack.
     */
    public static void play(ServerPlayer player, String key, float volume, float pitch) {
        player.connection.send(packet(key, player.getX(), player.getY(), player.getZ(), volume, pitch,
                player.getRandom().nextLong()));
    }

    static ClientboundSoundPacket packet(String key, double x, double y, double z, float volume, float pitch, long seed) {
        Identifier id = Identifier.parse(key);
        Holder<SoundEvent> sound = BuiltInRegistries.SOUND_EVENT.get(id).<Holder<SoundEvent>>map(h -> h)
                .orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(id)));
        return new ClientboundSoundPacket(sound, SoundSource.MASTER, x, y, z, volume, pitch, seed);
    }
}
