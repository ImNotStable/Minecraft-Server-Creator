package io.github.imnotstable.msc.stdlib.vanilla;

import com.mojang.authlib.GameProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.util.Unit;

import java.util.ArrayList;
import java.util.List;

/**
 * Items in one expression. Names and lore lose the default italics unless the component sets them.
 *
 * <pre>{@code
 * ItemStack sword = ItemBuilder.of(Items.DIAMOND_SWORD).name(Component.literal("Slayer").withStyle(ChatFormatting.RED))
 *         .lore(Component.literal("Kills: 0")).glow().data("kit", "slayer").build();
 * }</pre>
 */
public final class ItemBuilder {
    private final ItemStack item;
    private final List<Component> lore = new ArrayList<>();

    private ItemBuilder(ItemStack item) {
        this.item = item;
    }

    public static ItemBuilder of(Item item) {
        return new ItemBuilder(new ItemStack(item));
    }

    /** A copy of {@code stack} to change; its lore is kept, so {@code lore(line)} appends to it. */
    public static ItemBuilder from(ItemStack stack) {
        ItemBuilder b = new ItemBuilder(stack.copy());
        b.lore.addAll(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        return b;
    }

    /** A player head with {@code profile}'s skin. */
    public static ItemBuilder head(GameProfile profile) {
        return of(Items.PLAYER_HEAD).with(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
    }

    /** {@code item} with no name, for menu borders and backgrounds you choose. */
    public static ItemStack pane(net.minecraft.world.item.Item item) {
        return of(item).name(Component.empty()).hideTooltip().build();
    }

    public ItemBuilder amount(int amount) {
        item.setCount(amount);
        return this;
    }

    public ItemBuilder name(Component name) {
        item.set(DataComponents.CUSTOM_NAME, plain(name));
        return this;
    }

    public ItemBuilder lore(Component... lines) {
        for (Component l : lines) {
            lore.add(plain(l));
        }
        return this;
    }

    /** Replaces the lore (what {@link #lore(Component...)} added before is dropped). */
    public ItemBuilder lore(List<Component> lines) {
        lore.clear();
        lines.forEach(l -> lore.add(plain(l)));
        if (lines.isEmpty()) {
            item.set(DataComponents.LORE, ItemLore.EMPTY);
        }
        return this;
    }

    public ItemBuilder glow() {
        item.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return this;
    }

    public ItemBuilder unbreakable() {
        item.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        return this;
    }

    public ItemBuilder enchant(Holder<Enchantment> enchantment, int level) {
        item.enchant(enchantment, level);
        return this;
    }

    /** Hides these components from the tooltip, e.g. {@code flags(DataComponents.ENCHANTMENTS)}. */
    public ItemBuilder flags(DataComponentType<?>... hidden) {
        TooltipDisplay d = item.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        for (DataComponentType<?> type : hidden) {
            d = d.withHidden(type, true);
        }
        item.set(DataComponents.TOOLTIP_DISPLAY, d);
        return this;
    }

    /** No tooltip at all. */
    public ItemBuilder hideTooltip() {
        TooltipDisplay d = item.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        item.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, d.hiddenComponents()));
        return this;
    }

    /** The model from a resource pack ({@code namespace:path}). */
    public ItemBuilder model(String model) {
        item.set(DataComponents.ITEM_MODEL, Identifier.parse(model));
        return this;
    }

    /** Stores text on the item (custom data), read back with {@link #read}. */
    public ItemBuilder data(String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putString(key, value));
        return this;
    }

    /** Any other data component. */
    public <T> ItemBuilder with(DataComponentType<T> type, T value) {
        item.set(type, value);
        return this;
    }

    public ItemStack build() {
        ItemStack out = item.copy();
        if (!lore.isEmpty()) {
            out.set(DataComponents.LORE, new ItemLore(List.copyOf(lore)));
        }
        return out;
    }

    /** The text {@link #data} stored, or null. */
    public static String read(ItemStack item, String key) {
        return item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(key).orElse(null);
    }

    private static Component plain(Component c) {
        // c's own style wins; italic off only where c leaves it unset (as Paper and Minestom do)
        return c.copy().withStyle(c.getStyle().applyTo(Style.EMPTY.withItalic(false)));
    }

    /** {@code Component.literal(text).withStyle(formats)}, the usual way to colour a name. */
    public static Component text(String text, ChatFormatting... formats) {
        return Component.literal(text).withStyle(formats);
    }
}
