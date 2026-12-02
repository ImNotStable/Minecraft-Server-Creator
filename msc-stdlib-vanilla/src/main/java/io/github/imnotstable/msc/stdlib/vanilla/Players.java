package io.github.imnotstable.msc.stdlib.vanilla;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Everyday player chores in one call. */
public final class Players {
    private Players() {}

    /** Gives items, dropping what does not fit at the player's feet; true when everything fit. */
    public static boolean give(ServerPlayer player, ItemStack... items) {
        boolean all = true;
        for (ItemStack i : items) {
            ItemStack copy = i.copy();
            if (!player.getInventory().add(copy) || !copy.isEmpty()) {
                all = false;
                player.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
        }
        return all;
    }

    /** Free slots in the main inventory (the 36 storage slots, not armor or the off hand). */
    public static int freeSlots(ServerPlayer player) {
        return freeSlots(player.getInventory());
    }

    static int freeSlots(Container inventory) {
        int free = 0;
        for (int i = 0; i < Math.min(Inventory.INVENTORY_SIZE, inventory.getContainerSize()); i++) {
            if (inventory.getItem(i).isEmpty()) {
                free++;
            }
        }
        return free;
    }

    /** Full health, food and saturation, no fire, no fall distance. */
    public static void heal(ServerPlayer player) {
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(20);
        player.clearFire();
        player.resetFallDistance();
    }

    /** Healed, no effects, empty inventory, no XP, given game mode. */
    public static void reset(ServerPlayer player, GameType mode) {
        heal(player);
        player.removeAllEffects();
        player.getInventory().clearContent();
        player.setExperienceLevels(0);
        player.setExperiencePoints(0);
        player.setGameMode(mode);
    }

    /**
     * Everything a player carries into a game: every inventory slot (storage, armor, off hand), XP, health, food,
     * effects, game mode and place. Item stacks and effects are copies. It lives in memory: a game that must survive a
     * restart stores it itself. Fire ticks and fall distance are left out on purpose: {@link #reset} clears them.
     */
    public record Snapshot(List<ItemStack> items, int level, float progress, float health, int food, float saturation,
                           List<MobEffectInstance> effects, GameType mode, ServerLevel world, double x, double y,
                           double z, float yaw, float pitch) {}

    /**
     * Copies the player's state. A game hands a player back as they came: {@code Snapshot s = snapshot(p)} on join,
     * {@link #reset} and play, then {@link #restore} on leave and on quit. Platform: {@code restore} clears the container
     * first, then puts the items back; the location is the one at {@code snapshot} time.
     */
    public static Snapshot snapshot(ServerPlayer player) {
        return new Snapshot(List.copyOf(copyItems(player.getInventory())), player.experienceLevel, player.experienceProgress, player.getHealth(),
                player.getFoodData().getFoodLevel(), player.getFoodData().getSaturationLevel(),
                player.getActiveEffects().stream().map(MobEffectInstance::new).toList(), player.gameMode(),
                player.level(), player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
    }

    /**
     * Puts a {@link Snapshot} back, removing effects that were not in it, and teleports the player to the saved place.
     * The player must be alive and online: on quit, restore before the player is removed.
     */
    public static void restore(ServerPlayer player, Snapshot s) {
        putItems(player.getInventory(), s.items());
        player.removeAllEffects();
        s.effects().forEach(e -> player.addEffect(new MobEffectInstance(e)));
        player.setExperienceLevels(s.level());
        player.experienceProgress = s.progress();
        // A snapshot of a dead player (health 0) would kill them again on restore.
        player.setHealth(Math.max(1, Math.min(s.health(), player.getMaxHealth())));
        player.getFoodData().setFoodLevel(s.food());
        player.getFoodData().setSaturation(s.saturation());
        player.setGameMode(s.mode());
        player.stopRiding(); // a rider cannot be teleported
        player.teleportTo(s.world(), s.x(), s.y(), s.z(), Set.of(), s.yaw(), s.pitch(), true);
    }

    static List<ItemStack> copyItems(Container from) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < from.getContainerSize(); i++) items.add(from.getItem(i).copy());
        return items;
    }

    static void putItems(Container to, List<ItemStack> items) {
        to.clearContent();
        for (int i = 0; i < items.size(); i++) to.setItem(i, items.get(i).copy());
    }
}
