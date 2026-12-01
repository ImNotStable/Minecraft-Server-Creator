package io.github.imnotstable.msc.stdlib.paper;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

/** Everyday player chores in one call. */
public final class Players {
    private Players() {}

    /** Gives items, dropping what does not fit at the player's feet. Returns true when everything fit. */
    public static boolean give(Player player, ItemStack... items) {
        Map<Integer, ItemStack> left = player.getInventory().addItem(items);
        left.values().forEach(i -> player.getWorld().dropItemNaturally(player.getLocation(), i));
        return left.isEmpty();
    }

    /** Full health, food and saturation, no fire, no fall distance. */
    public static void heal(Player player) {
        var max = player.getAttribute(Attribute.MAX_HEALTH);
        player.setHealth(max == null ? 20 : max.getValue());
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setFireTicks(0);
        player.setFallDistance(0);
    }

    /** Ready for a fresh round: healed, no effects, empty inventory, no XP, given game mode. */
    public static void reset(Player player, GameMode mode) {
        heal(player);
        player.getActivePotionEffects().stream().map(PotionEffect::getType).forEach(player::removePotionEffect);
        player.getInventory().clear();
        player.setLevel(0);
        player.setExp(0);
        player.setGameMode(mode);
    }

    /** Free slots in the main inventory. */
    public static int freeSlots(Player player) {
        int free = 0;
        for (ItemStack i : player.getInventory().getStorageContents()) {
            if (i == null || i.isEmpty()) {
                free++;
            }
        }
        return free;
    }

    /**
     * Everything a player carries into a game: storage, armor and off hand, XP, health, food, effects, game mode and
     * place. Item arrays are copies. It lives in memory: a game that must survive a restart stores it itself, for
     * example with {@code PlayerData}. Fire ticks and fall distance are left out on purpose: {@link #reset} clears them.
     */
    public record Snapshot(ItemStack[] storage, ItemStack[] armor, ItemStack offHand, int level, float exp,
                           double health, int food, float saturation, Collection<PotionEffect> effects,
                           GameMode mode, Location location) {}

    /**
     * Copies the player's state. A game hands a player back as they came: {@code Snapshot s = snapshot(p)} on join,
     * {@link #reset} and play, then {@link #restore} on leave and on quit. Platform: {@code restore} clears the inventory
     * first, restores armour and offhand and teleports across worlds, to the location at {@code snapshot} time.
     */
    public static Snapshot snapshot(Player player) {
        var inv = player.getInventory();
        return new Snapshot(copy(inv.getStorageContents()), copy(inv.getArmorContents()), copy(inv.getItemInOffHand()),
                player.getLevel(), player.getExp(), player.getHealth(), player.getFoodLevel(), player.getSaturation(),
                player.getActivePotionEffects().stream().toList(), player.getGameMode(),
                player.getLocation());
    }

    /** Puts a {@link Snapshot} back, removing effects that were not in it, and teleports the player to the saved place. */
    public static void restore(Player player, Snapshot s) {
        var inv = player.getInventory();
        inv.clear();
        inv.setStorageContents(copy(s.storage()));
        inv.setArmorContents(copy(s.armor()));
        inv.setItemInOffHand(copy(s.offHand()));
        player.getActivePotionEffects().stream().map(PotionEffect::getType).forEach(player::removePotionEffect);
        player.addPotionEffects(s.effects());
        player.setLevel(s.level());
        player.setExp(s.exp());
        var max = player.getAttribute(Attribute.MAX_HEALTH);
        // A snapshot of a dead player (health 0) would kill them again on restore.
        player.setHealth(Math.max(1, Math.min(s.health(), max == null ? 20 : max.getValue())));
        player.setFoodLevel(s.food());
        player.setSaturation(s.saturation());
        player.setGameMode(s.mode());
        player.leaveVehicle(); // Paper refuses to teleport a rider
        player.teleport(s.location());
    }

    private static ItemStack[] copy(ItemStack[] items) {
        return Arrays.stream(items).map(Players::copy).toArray(ItemStack[]::new);
    }

    private static ItemStack copy(ItemStack item) {
        return item == null ? null : item.clone();
    }
}
