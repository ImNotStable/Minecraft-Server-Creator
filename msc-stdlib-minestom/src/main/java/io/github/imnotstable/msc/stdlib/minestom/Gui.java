package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.ui.GuiLayout;
import io.github.imnotstable.msc.stdlib.ui.Refreshers;
import net.kyori.adventure.text.Component;
import net.minestom.server.entity.Player;
import net.minestom.server.event.Event;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A chest menu. Items cannot be taken or put in except in {@link #editable} slots; clicks go to the slot's handler.
 * Needs {@link Stdlib#init}.
 *
 * <pre>{@code
 * Gui.chest(3, Text.mm("<gold>Shop"))
 *         .fill(ItemBuilder.pane(Material.BROWN_STAINED_GLASS_PANE))
 *         .set(13, ItemBuilder.of(Material.DIAMOND).name("<aqua>Buy").build(), click -> buy(click.player()))
 *         .open(player);
 * }</pre>
 */
public final class Gui {
    private static final InventoryType[] CHESTS = {InventoryType.CHEST_1_ROW, InventoryType.CHEST_2_ROW,
            InventoryType.CHEST_3_ROW, InventoryType.CHEST_4_ROW, InventoryType.CHEST_5_ROW, InventoryType.CHEST_6_ROW};

    private final Menu inventory;
    private final Map<Integer, Consumer<GuiClick>> handlers = new HashMap<>();
    private final Set<Integer> editable = new HashSet<>();
    private Consumer<Player> onClose = p -> {};
    private net.kyori.adventure.sound.Sound clickSound;
    private GuiLayout layout;
    private final Refreshers refreshers = new Refreshers();

    /**
     * A click in the menu: who, which slot, which click (left, right, shift...), and the event. A handler can cancel with
     * {@code event().setCancelled(true)}; vanilla's click has no event and decides before the handler, so code meant for both
     * should not depend on cancelling.
     */
    public record GuiClick(Player player, int slot, Click click, InventoryPreClickEvent event) {
        public void close() {
            Stdlib.scheduler().sync().execute(player::closeInventory);
        }
    }

    /** The inventory that knows its menu, so the listener can find it from the player's open inventory. */
    private static final class Menu extends Inventory {
        private final Gui gui;

        Menu(InventoryType type, Component title, Gui gui) {
            super(type, title);
            this.gui = gui;
        }
    }

    private Gui(int rows, Component title) {
        if (rows < 1 || rows > 6) {
            throw new IllegalArgumentException("A chest menu has 1 to 6 rows: " + rows);
        }
        this.inventory = new Menu(CHESTS[rows - 1], title, this);
    }

    public static Gui chest(int rows, Component title) {
        return new Gui(rows, title);
    }

    /**
     * Your look for a set of menus: {@code border} on the outer ring, {@code filler} in empty slots (either may be
     * null), {@code click} for buttons (null: silent). There are no stock themes (ADR 0106).
     */
    public record Theme(ItemStack border, ItemStack filler, net.kyori.adventure.sound.Sound click) {}

    /**
     * {@link #paged}'s buttons, made by you: {@code back} and {@code next} arrows, and {@code page} (may be null) for the
     * middle of the last row, given the page and the page count, both counted from 1. No stock look (ADR 0106).
     */
    public record Nav(ItemStack back, ItemStack next, BiFunction<Integer, Integer, ItemStack> page) {}

    /** A menu over a list, a page at a time: the last row has {@code nav}'s buttons. */
    public static <T> Gui paged(int rows, Component title, List<T> entries, Function<T, ItemStack> icon,
                                BiConsumer<T, GuiClick> onClick, Nav nav) {
        Gui gui = new Gui(Math.max(2, rows), title);
        List<T> list = List.copyOf(entries);
        int perPage = (Math.max(2, rows) - 1) * 9;
        int pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        int[] page = {0};
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            gui.clear();
            int from = page[0] * perPage;
            for (int i = 0; i < perPage && from + i < list.size(); i++) {
                T entry = list.get(from + i);
                gui.set(i, icon.apply(entry), c -> onClick.accept(entry, c));
            }
            if (page[0] > 0) {
                gui.set(perPage, nav.back(), c -> {
                    page[0]--;
                    render[0].run();
                });
            }
            if (page[0] < pages - 1) {
                gui.set(perPage + 8, nav.next(), c -> {
                    page[0]++;
                    render[0].run();
                });
            }
            if (nav.page() != null) {
                gui.set(perPage + 4, nav.page().apply(page[0] + 1, pages));
            }
        };
        render[0].run();
        return gui;
    }

    public Gui set(int slot, ItemStack item) {
        return set(slot, item, c -> {});
    }

    public Gui set(int slot, ItemStack item, Consumer<GuiClick> onClick) {
        inventory.setItemStack(slot, item);
        handlers.put(slot, onClick);
        return this;
    }

    public Gui set(int row, int column, ItemStack item, Consumer<GuiClick> onClick) {
        return set(row * 9 + column, item, onClick);
    }

    /** Puts {@code item} in every empty slot. */
    public Gui fill(ItemStack item) {
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItemStack(i).isAir()) {
                inventory.setItemStack(i, item);
            }
        }
        return this;
    }

    /** Puts {@code item} in the empty slots of the outer ring. */
    public Gui border(ItemStack item) {
        int rows = inventory.getSize() / 9;
        for (int i = 0; i < inventory.getSize(); i++) {
            int r = i / 9, c = i % 9;
            if ((r == 0 || r == rows - 1 || c == 0 || c == 8) && inventory.getItemStack(i).isAir()) {
                inventory.setItemStack(i, item);
            }
        }
        return this;
    }

    /** Fills the border and empty slots with the theme's items and uses its click sound. Call after setting items. */
    public Gui theme(Theme theme) {
        if (theme.border() != null) {
            border(theme.border());
        }
        if (theme.filler() != null) {
            fill(theme.filler());
        }
        this.clickSound = theme.click();
        return this;
    }

    /** The sound a click on a button makes; null (the default) for none. */
    public Gui clickSound(net.kyori.adventure.sound.Sound sound) {
        this.clickSound = sound;
        return this;
    }

    public Gui editable(int... slots) {
        for (int s : slots) {
            editable.add(s);
        }
        return this;
    }

    public Gui onClose(Consumer<Player> action) {
        this.onClose = action;
        return this;
    }

    public Gui clear() {
        inventory.clear();
        handlers.clear();
        return this;
    }

    /**
     * Places items by a picture of the menu, one string per row of 9: each character stands for a button bound with
     * {@code bind}, a space leaves the slot empty.
     *
     * <pre>{@code
     * Gui.chest(3, title).layout(
     *         "#########",
     *         "# a b c #",
     *         "####x####")
     *     .bind('#', ItemBuilder.pane(Material.BLACK_STAINED_GLASS_PANE), c -> {})
     *     .bind('a', kitA, c -> pick(c.player(), "a")) ...
     * }</pre>
     */
    public Gui layout(String... rows) {
        this.layout = new GuiLayout(rows);
        return this;
    }

    /** Puts {@code item} with {@code onClick} in every slot of {@code symbol} in the {@link #layout}. */
    public Gui bind(char symbol, ItemStack item, Consumer<GuiClick> onClick) {
        if (layout == null) {
            throw new IllegalStateException("Call layout(...) before bind(...)");
        }
        layout.slots(symbol).forEach(s -> set(s, item, onClick));
        return this;
    }

    /** The slots of {@code symbol} in the {@link #layout}, in order: for lists of entries. */
    public List<Integer> slots(char symbol) {
        return layout == null ? List.of() : layout.slots(symbol);
    }

    /** Changes one slot's item in place (viewers see it at once), keeping its click handler. */
    public Gui update(int slot, ItemStack item) {
        inventory.setItemStack(slot, item);
        return this;
    }

    /**
     * Calls {@code refresh} every {@code ticks} while anyone has the menu open, for live values (a timer, a balance,
     * a cycling icon). Stops when the last viewer closes it. Add it before {@code open}: jobs added to a menu that is
     * already open start the next time it is opened.
     */
    public Gui refreshEvery(long ticks, Consumer<Gui> refresh) {
        refreshers.add(ticks, () -> refresh.accept(this));
        return this;
    }

    /** Cycles {@code frames} in {@code slot}, one every {@code ticks}, while the menu is open. */
    public Gui animate(int slot, long ticks, List<ItemStack> frames) {
        java.util.function.IntSupplier frame = GuiLayout.cycle(frames.size());
        return refreshEvery(ticks, g -> g.update(slot, frames.get(frame.getAsInt())));
    }

    /** Everyone viewing the menu. */
    public List<Player> viewers() {
        return List.copyOf(inventory.getViewers());
    }

    public Gui open(Player player) {
        Stdlib.events();
        refreshers.start(Stdlib.scheduler(), () -> !inventory.getViewers().isEmpty());
        player.openInventory(inventory);
        return this;
    }

    /** Whether its refresh jobs are scheduled: true from the first open until the last viewer closes. */
    boolean refreshing() {
        return refreshers.running();
    }

    /** A viewer closed the menu: with no one left, its refresh jobs stop. */
    void closed(Player player) {
        if (inventory.getViewers().stream().allMatch(v -> v == player)) {
            refreshers.stop();
        }
        onClose.accept(player);
    }

    public Inventory inventory() {
        return inventory;
    }

    static void listen(EventNode<Event> node) {
        node.addListener(InventoryPreClickEvent.class, e -> {
            if (!(e.getPlayer().getOpenInventory() instanceof Menu menu)) {
                return;
            }
            Gui gui = menu.gui;
            if (e.getInventory() != menu) {
                // The player's own inventory: shift-clicks and double-clicks would move items into the menu.
                if (e.getClick() instanceof Click.LeftShift || e.getClick() instanceof Click.RightShift
                        || e.getClick() instanceof Click.Double) {
                    e.setCancelled(true);
                }
                return;
            }
            int slot = e.getSlot();
            if (!gui.editable.contains(slot)) {
                e.setCancelled(true);
            }
            Consumer<GuiClick> h = gui.handlers.get(slot);
            if (h != null) {
                if (gui.clickSound != null) {
                    e.getPlayer().playSound(gui.clickSound, net.kyori.adventure.sound.Sound.Emitter.self());
                }
                h.accept(new GuiClick(e.getPlayer(), slot, e.getClick(), e));
            }
        });
        node.addListener(InventoryCloseEvent.class, e -> {
            if (e.getInventory() instanceof Menu menu) {
                menu.gui.closed(e.getPlayer());
            }
        });
    }
}
