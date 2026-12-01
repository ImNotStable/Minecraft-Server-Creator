package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.text.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.component.DataComponent;
import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.component.EnchantmentList;
import net.minestom.server.item.component.TooltipDisplay;
import net.minestom.server.item.enchant.Enchantment;
import net.minestom.server.network.player.ResolvableProfile;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Items in one expression; strings are MiniMessage without the default italics.
 *
 * <pre>{@code
 * ItemStack sword = ItemBuilder.of(Material.DIAMOND_SWORD).name("<red>Slayer").lore("<gray>Kills: <k>", "k", 0)
 *         .glow().tag(KIT_TAG, "slayer").build();
 * }</pre>
 */
public final class ItemBuilder {
    private final ItemStack.Builder builder;
    private final List<Component> lore = new ArrayList<>();
    // enchantments and flags merge into what the item already has, so they run on the built stack
    private final List<UnaryOperator<ItemStack>> edits = new ArrayList<>();

    private ItemBuilder(ItemStack.Builder builder) {
        this.builder = builder;
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(ItemStack.builder(material));
    }

    /** A copy of {@code item} to change; its lore is kept, so {@code lore("x")} appends to it. */
    public static ItemBuilder from(ItemStack item) {
        ItemBuilder b = new ItemBuilder(item.builder());
        b.lore.addAll(item.get(DataComponents.LORE, List.of()));
        return b;
    }

    /** A player head with {@code skin}. */
    public static ItemBuilder head(PlayerSkin skin) {
        return of(Material.PLAYER_HEAD).raw(b -> b.set(DataComponents.PROFILE, new ResolvableProfile(skin)));
    }

    /** {@code material} with no name and no tooltip, for menu borders and backgrounds you choose. */
    public static ItemStack pane(Material material) {
        return of(material).name(Component.empty()).hideTooltip().build();
    }

    public ItemBuilder amount(int amount) {
        builder.amount(amount);
        return this;
    }

    public ItemBuilder name(String miniMessage, Object... placeholders) {
        return name(Text.item(miniMessage, placeholders));
    }

    public ItemBuilder name(Component name) {
        builder.customName(name.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        return this;
    }

    /** One lore line, placeholders as in {@link Text#mm}. */
    public ItemBuilder lore(String miniMessage, Object... placeholders) {
        lore.add(Text.item(miniMessage, placeholders));
        return this;
    }

    /** Replaces the lore (what {@link #lore(String, Object...)} added before is dropped), one MiniMessage line each. */
    public ItemBuilder lore(List<String> lines) {
        lore.clear();
        lines.forEach(l -> lore.add(Text.item(l)));
        if (lines.isEmpty()) {
            builder.lore(List.of());
        }
        return this;
    }

    public ItemBuilder glow() {
        builder.glowing();
        return this;
    }

    /** No tooltip at all (name and lore too); {@link #flags} keeps its hidden set. */
    public ItemBuilder hideTooltip() {
        edits.add(i -> i.with(DataComponents.TOOLTIP_DISPLAY,
                new TooltipDisplay(true, i.get(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.EMPTY).hiddenComponents())));
        return this;
    }

    public ItemBuilder enchant(RegistryKey<Enchantment> enchantment, int level) {
        edits.add(i -> i.with(DataComponents.ENCHANTMENTS,
                i.get(DataComponents.ENCHANTMENTS, EnchantmentList.EMPTY).with(enchantment, level)));
        return this;
    }

    public ItemBuilder unbreakable() {
        builder.set(DataComponents.UNBREAKABLE);
        return this;
    }

    /** Hides these components from the tooltip, e.g. {@code flags(DataComponents.ENCHANTMENTS)}. */
    public ItemBuilder flags(DataComponent<?>... hidden) {
        for (DataComponent<?> c : hidden) {
            edits.add(i -> {
                // built by hand: TooltipDisplay.with(c) in this Minestom build leaves the set unchanged when c is absent
                TooltipDisplay d = i.get(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.EMPTY);
                Set<DataComponent<?>> hide = new HashSet<>(d.hiddenComponents());
                hide.add(c);
                return i.with(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(d.hideTooltip(), hide));
            });
        }
        return this;
    }

    /** Stores a value on the item, same as {@link #tag}. */
    public <T> ItemBuilder data(Tag<T> tag, T value) {
        return tag(tag, value);
    }

    /** The model from a resource pack ({@code namespace:path}). */
    public ItemBuilder model(String model) {
        builder.itemModel(model);
        return this;
    }

    /** Stores a value on the item, read back with {@link #read}. */
    public <T> ItemBuilder tag(Tag<T> tag, T value) {
        builder.set(tag, value);
        return this;
    }

    /** The rest of Minestom's builder (data components). */
    public ItemStack.Builder raw() {
        return builder;
    }

    private ItemBuilder raw(java.util.function.Consumer<ItemStack.Builder> edit) {
        edit.accept(builder);
        return this;
    }

    public ItemStack build() {
        if (!lore.isEmpty()) {
            builder.lore(lore);
        }
        ItemStack out = builder.build();
        for (UnaryOperator<ItemStack> e : edits) {
            out = e.apply(out);
        }
        return out;
    }

    public static <T> T read(ItemStack item, Tag<T> tag) {
        return item.getTag(tag);
    }
}
