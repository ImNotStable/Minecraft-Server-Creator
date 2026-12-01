package io.github.imnotstable.msc.stdlib.vanilla;

import io.github.imnotstable.msc.stdlib.ui.GuiLayout;
import io.github.imnotstable.msc.stdlib.ui.Refreshers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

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
 * A server-side chest menu (vanilla clients see a normal chest). Items cannot be taken or put in except in
 * {@link #editable} slots; clicks go to the slot's handler.
 *
 * <pre>{@code
 * Gui.chest(3, Component.literal("Shop"))
 *         .fill(ItemBuilder.pane(myPane))
 *         .set(13, ItemBuilder.of(Items.DIAMOND).name(Component.literal("Buy")).build(), click -> buy(click.player()))
 *         .open(player);
 * }</pre>
 */
public final class Gui {
    private static final List<MenuType<ChestMenu>> TYPES = List.of(MenuType.GENERIC_9x1, MenuType.GENERIC_9x2,
            MenuType.GENERIC_9x3, MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6);

    private final int rows;
    private final Component title;
    private final SimpleContainer container;
    private final Map<Integer, Consumer<GuiClick>> handlers = new HashMap<>();
    private final Set<Integer> editable = new HashSet<>();
    private Consumer<ServerPlayer> onClose = p -> {};
    private SoundEvent clickSound;
    private GuiLayout layout;
    private final Refreshers refreshers = new Refreshers();
    private final Set<ServerPlayer> viewers = new java.util.LinkedHashSet<>();

    /**
     * A click in the menu: who, which slot, the button (0 left, 1 right) and the kind of click. Unlike Paper's and Minestom's click,
     * it has no {@code setCancelled}: a handler cannot cancel the click. Whether the stack moves is decided before the handler
     * runs, by {@link #editable}: leave a slot out of it to stop a take.
     */
    public record GuiClick(ServerPlayer player, int slot, int button, ContainerInput input) {
        public void close() {
            Stdlib.scheduler().sync().execute(player::closeContainer);
        }
    }

    private Gui(int rows, Component title) {
        if (rows < 1 || rows > 6) {
            throw new IllegalArgumentException("A chest menu has 1 to 6 rows: " + rows);
        }
        this.rows = rows;
        this.title = title;
        this.container = new SimpleContainer(rows * 9);
    }

    public static Gui chest(int rows, Component title) {
        return new Gui(rows, title);
    }

    /**
     * Your look for a set of menus: {@code border} on the outer ring, {@code filler} in empty slots (either may be
     * null), {@code click} for buttons (null: silent). There are no stock themes (ADR 0106).
     */
    public record Theme(ItemStack border, ItemStack filler, SoundEvent click) {}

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
        container.setItem(slot, item);
        handlers.put(slot, onClick);
        return this;
    }

    public Gui set(int row, int column, ItemStack item, Consumer<GuiClick> onClick) {
        return set(row * 9 + column, item, onClick);
    }

    public Gui fill(ItemStack item) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).isEmpty()) {
                container.setItem(i, item.copy());
            }
        }
        return this;
    }

    public Gui border(ItemStack item) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            int r = i / 9, c = i % 9;
            if ((r == 0 || r == rows - 1 || c == 0 || c == 8) && container.getItem(i).isEmpty()) {
                container.setItem(i, item.copy());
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
    public Gui clickSound(SoundEvent sound) {
        this.clickSound = sound;
        return this;
    }

    public Gui editable(int... slots) {
        for (int s : slots) {
            editable.add(s);
        }
        return this;
    }

    public Gui onClose(Consumer<ServerPlayer> action) {
        this.onClose = action;
        return this;
    }

    public Gui clear() {
        container.clearContent();
        handlers.clear();
        return this;
    }

    public ItemStack item(int slot) {
        return container.getItem(slot);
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
     *     .bind('#', ItemBuilder.pane(myPane), c -> {})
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
        container.setItem(slot, item);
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
    public List<ServerPlayer> viewers() {
        return new java.util.ArrayList<>(viewers);
    }

    public Gui open(ServerPlayer player) {
        // opened last: openMenu first closes a menu the player already has, which calls closed(player) on this one
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new Menu(id, inventory), title));
        opened(player);
        return this;
    }

    /** Whether its refresh jobs are scheduled: true from the first open until the last viewer closes. */
    boolean refreshing() {
        return refreshers.running();
    }

    void opened(ServerPlayer player) {
        viewers.add(player);
        refreshers.start(Hooks.scheduler(), () -> !viewers.isEmpty());
    }

    /** A viewer closed the menu: with no one left, its refresh jobs stop. */
    void closed(ServerPlayer player) {
        viewers.remove(player);
        if (viewers.isEmpty()) {
            refreshers.stop();
        }
        onClose.accept(player);
    }

    /**
     * Whether a click goes through to vanilla (moves items): only in editable slots, and in the player's own inventory
     * except for clicks that move items into the menu (shift-click, collect all).
     */
    boolean allows(int slot, ContainerInput input) {
        if (slot >= 0 && slot < container.getContainerSize()) {
            return editable.contains(slot);
        }
        return input != ContainerInput.QUICK_MOVE && input != ContainerInput.PICKUP_ALL;
    }

    /** Runs the handler of a click on {@code slot}, if it has one. */
    void dispatch(ServerPlayer player, int slot, int button, ContainerInput input) {
        Consumer<GuiClick> h = handlers.get(slot);
        if (h != null) {
            if (clickSound != null && player != null) {
                // Only the clicker hears it, as Sounds.play does.
                player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(clickSound),
                        SoundSource.MASTER, player.getX(), player.getY(), player.getZ(), 1f, 1f, player.getRandom().nextLong()));
            }
            h.accept(new GuiClick(player, slot, button, input));
        }
    }

    /** The menu a player sees, for tests that click it without a server. */
    ChestMenu menu(Inventory inventory) {
        return new Menu(0, inventory);
    }

    private final class Menu extends ChestMenu {
        Menu(int id, Inventory inventory) {
            super(TYPES.get(rows - 1), id, inventory, container, rows);
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player player) {
            // the handler first, as on Paper and Minestom: it sees the stacks as the player clicked them
            if (slot >= 0 && slot < container.getContainerSize()) {
                dispatch(player instanceof ServerPlayer sp ? sp : null, slot, button, input);
            }
            if (allows(slot, input)) {
                super.clicked(slot, button, input, player);
            } else {
                sendAllDataToRemote(); // undo what the client already showed
            }
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            // shift-click on an editable menu slot moves the item to the player's inventory; fixed slots stay put
            return slot >= 0 && slot < container.getContainerSize() && editable.contains(slot)
                    ? super.quickMoveStack(player, slot) : ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            if (player instanceof ServerPlayer sp) {
                closed(sp);
            }
        }
    }
}
