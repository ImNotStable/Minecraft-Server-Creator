package io.github.imnotstable.msc.stdlib.minestom;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.ItemEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.potion.Potion;

import java.time.Duration;
import java.util.List;

/** Everyday player chores in one call. */
public final class Players {
    private Players() {}

    /**
     * Gives items; a stack that does not fit drops at the player's feet. True when everything fit. Unlike Paper,
     * Minestom does not pick items up by itself: players collect the drop only once the game handles pickup
     * ({@code setCanPickupItem(true)} plus a {@code PickupItemEvent} listener that adds the item).
     */
    public static boolean give(Player player, ItemStack... items) {
        boolean all = true;
        for (ItemStack i : items) {
            if (!player.getInventory().addItemStack(i)) {
                all = false;
                ItemEntity drop = new ItemEntity(i);
                drop.setPickupDelay(Duration.ofMillis(500));
                drop.setInstance(player.getInstance(), player.getPosition());
            }
        }
        return all;
    }

    /** Free slots in the main inventory (the 36 storage slots, not armor or the off hand). */
    public static int freeSlots(Player player) {
        int free = 0;
        for (int i = 0; i < 36; i++) {
            if (player.getInventory().getItemStack(i).isAir()) {
                free++;
            }
        }
        return free;
    }

    public static void heal(Player player) {
        player.setHealth((float) player.getAttributeValue(Attribute.MAX_HEALTH));
        player.setFood(20);
        player.setFoodSaturation(20);
        player.setFireTicks(0);
    }

    /** Healed, no effects, empty inventory, no XP, given game mode. */
    public static void reset(Player player, GameMode mode) {
        heal(player);
        player.clearEffects();
        player.getInventory().clear();
        player.setLevel(0);
        player.setExp(0);
        player.setGameMode(mode);
    }

    /**
     * Everything a player carries into a game: every inventory slot (armor and off hand included), XP, health, food,
     * effects, game mode and place. Items are immutable, so the array is a plain copy. It lives in memory: a game that
     * must survive a restart stores it itself. Effects keep their full duration, not the time left; fire ticks are
     * left out on purpose, {@link #reset} clears them.
     */
    public record Snapshot(ItemStack[] items, int level, float exp, float health, int food, float saturation,
                           List<Potion> effects, GameMode mode, Instance instance, Pos position) {}

    /**
     * Copies the player's state: {@code Snapshot s = snapshot(p)} on join, {@link #reset} and play, then {@link #restore}.
     * The location is the one at {@code snapshot} time; {@code restore} sets slot by slot without clearing the inventory first
     * (call {@link #reset} or clear it yourself if the player may hold extra items) and can move the player to another instance.
     */
    public static Snapshot snapshot(Player player) {
        return new Snapshot(player.getInventory().getItemStacks(), player.getLevel(), player.getExp(),
                player.getHealth(), player.getFood(), player.getFoodSaturation(),
                player.getActiveEffects().stream().map(t -> t.potion()).toList(), player.getGameMode(),
                player.getInstance(), player.getPosition());
    }

    /**
     * Puts a {@link Snapshot} back, removing effects that were not in it, and moves the player to the saved place.
     * The move is asynchronous: the position reads the old place until the teleport completes.
     */
    public static void restore(Player player, Snapshot s) {
        var inv = player.getInventory();
        for (int i = 0; i < s.items().length; i++) {
            inv.setItemStack(i, s.items()[i]);
        }
        player.clearEffects();
        s.effects().forEach(player::addEffect);
        player.setLevel(s.level());
        player.setExp(s.exp());
        // A snapshot of a dead player (health 0) would kill them again on restore.
        player.setHealth(Math.max(1, Math.min(s.health(), (float) player.getAttributeValue(Attribute.MAX_HEALTH))));
        player.setFood(s.food());
        player.setFoodSaturation(s.saturation());
        player.setGameMode(s.mode());
        if (player.getVehicle() != null) player.getVehicle().removePassenger(player); // a passenger moves with its vehicle
        if (s.instance() == null || s.instance() == player.getInstance()) {
            player.teleport(s.position());
        } else {
            player.setInstance(s.instance(), s.position());
        }
    }
}
