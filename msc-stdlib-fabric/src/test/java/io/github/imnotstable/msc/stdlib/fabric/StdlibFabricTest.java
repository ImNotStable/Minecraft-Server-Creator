package io.github.imnotstable.msc.stdlib.fabric;

import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StdlibFabricTest {
    private static boolean bound;

    @BeforeAll
    static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Item components come from data in 26.x: bind the built-in ones as a server's reload would.
        if (!bound) {
            bound = true;
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
                    .forEach(DataComponentInitializers.PendingComponents::apply);
        }
    }

    @Test
    void itemsCarryNameLoreAndData() {
        ItemStack sword = ItemBuilder.of(Items.DIAMOND_SWORD).name(Component.literal("Slayer"))
                .lore(Component.literal("Kills: 3")).glow().data("kit", "slayer").amount(1).build();
        assertThat(sword.get(DataComponents.CUSTOM_NAME).getString()).isEqualTo("Slayer");
        assertThat(sword.get(DataComponents.CUSTOM_NAME).getStyle().isItalic()).isFalse();
        assertThat(sword.get(DataComponents.LORE).lines().getFirst().getString()).isEqualTo("Kills: 3");
        assertThat(ItemBuilder.read(sword, "kit")).isEqualTo("slayer");
        assertThat(ItemBuilder.read(new ItemStack(Items.STONE), "kit")).isNull();
    }

    @Test
    void anExplicitItalicNameStaysItalicAndAPaneHidesItsTooltip() {
        ItemStack it = ItemBuilder.of(Items.DIAMOND).name(Component.literal("Odd").withStyle(ChatFormatting.ITALIC)).build();
        assertThat(it.get(DataComponents.CUSTOM_NAME).getStyle().isItalic()).isTrue();
        ItemStack pane = ItemBuilder.pane(Items.STAINED_GLASS_PANE.gray());
        assertThat(pane.get(DataComponents.TOOLTIP_DISPLAY).hideTooltip()).isTrue();
    }

    @Test
    void aGuiKeepsItsItemsExceptEditableSlots() {
        Gui gui = Gui.chest(3, Component.literal("Shop")).set(13, new ItemStack(Items.DIAMOND)).editable(0)
                .fill(ItemBuilder.pane(Items.STAINED_GLASS_PANE.gray()));
        assertThat(gui.allows(13, ContainerInput.PICKUP)).isFalse();
        assertThat(gui.allows(0, ContainerInput.PICKUP)).isTrue();
        assertThat(gui.allows(40, ContainerInput.PICKUP)).isTrue();      // the player's own inventory
        assertThat(gui.allows(40, ContainerInput.QUICK_MOVE)).isFalse(); // shift-click into the menu
        assertThat(gui.item(5).is(Items.STAINED_GLASS_PANE.gray())).isTrue();
    }

    @Test
    void aClickHandlerSeesTheStackBeforeTheClickMovesIt() {
        List<ItemStack> seen = new ArrayList<>();
        Gui[] holder = new Gui[1];
        Gui gui = holder[0] = Gui.chest(3, Component.literal("Shop"))
                .set(0, new ItemStack(Items.DIAMOND, 3), c -> seen.add(holder[0].item(0).copy())).editable(0);
        ChestMenu menu = gui.menu(new Inventory(null, new EntityEquipment()));
        // vanilla's click needs a real player and throws without one; the handler has run by then, before the move
        assertThatThrownBy(() -> menu.clicked(0, 0, ContainerInput.PICKUP, null)).isInstanceOf(RuntimeException.class);
        assertThat(seen).hasSize(1);
        assertThat(seen.getFirst().getCount()).isEqualTo(3);
        assertThat(gui.item(0).getCount()).isEqualTo(3);
    }

    @Test
    void shiftClickMovesAnEditableSlotButNotAFixedOne() {
        Gui gui = Gui.chest(3, Component.literal("Shop")).set(0, new ItemStack(Items.DIAMOND, 3))
                .set(1, new ItemStack(Items.GOLD_INGOT, 2)).editable(0);
        ChestMenu menu = gui.menu(new Inventory(null, new EntityEquipment()));
        menu.quickMoveStack(null, 0);
        menu.quickMoveStack(null, 1);
        assertThat(gui.item(0).isEmpty()).isTrue();
        assertThat(menu.slots.stream().skip(27).anyMatch(s -> s.getItem().is(Items.DIAMOND))).isTrue();
        assertThat(gui.item(1).getCount()).isEqualTo(2);
    }

    @Test
    void aThemeFillsTheBorderThenTheRest() {
        ItemStack border = new ItemStack(Items.STONE), filler = new ItemStack(Items.DIRT);
        Gui gui = Gui.chest(3, Component.literal("Shop")).set(13, new ItemStack(Items.DIAMOND))
                .theme(new Gui.Theme(border, filler, null));
        assertThat(gui.item(0).is(Items.STONE)).isTrue();
        assertThat(gui.item(13).is(Items.DIAMOND)).isTrue();
        assertThat(gui.item(10).is(Items.DIRT)).isTrue();
    }

    @Test
    void aPagedGuiTurnsPages() {
        List<Integer> picked = new ArrayList<>();
        Gui gui = Gui.paged(2, Component.literal("Numbers"), IntStream.range(0, 20).boxed().toList(),
                i -> new ItemStack(Items.STONE, i + 1), (i, c) -> picked.add(i),
                new Gui.Nav(new ItemStack(Items.ARROW), new ItemStack(Items.ARROW),
                        (n, of) -> ItemBuilder.of(Items.PAPER).name(Component.literal("Page " + n + "/" + of)).build()));
        gui.dispatch(null, 17, 0, ContainerInput.PICKUP);
        gui.dispatch(null, 0, 0, ContainerInput.PICKUP);
        assertThat(picked).containsExactly(9);
        assertThat(gui.item(13).get(DataComponents.CUSTOM_NAME).getString()).isEqualTo("Page 2/3");
    }

    @Test
    void aThrowingTaskDoesNotStallTheTick() {
        TickScheduler s = new TickScheduler();
        int[] count = {0};
        s.later(0, () -> {
            throw new IllegalStateException("boom");
        });
        s.repeat(0, 1, () -> count[0]++);
        s.tick();
        s.tick();
        assertThat(count[0]).isEqualTo(2);
    }

    @Test
    void theSchedulerRunsOnTicks() {
        TickScheduler s = new TickScheduler();
        List<String> ran = new ArrayList<>();
        s.later(2, () -> ran.add("later"));
        var repeat = s.repeat(0, 3, () -> ran.add("repeat"));
        s.countdown(1, n -> ran.add("tick" + n), () -> ran.add("done"));
        for (int i = 0; i < 25; i++) {
            s.tick();
            if (i == 6) {
                repeat.cancel();
            }
        }
        assertThat(ran).containsExactly("repeat", "tick1", "later", "repeat", "repeat", "done");
    }

    @Test
    void aLayoutBindsClicksAndRefreshesWhileOpen() {
        List<Integer> clicks = new ArrayList<>();
        int[] runs = {0};
        Gui gui = Gui.chest(2, Component.literal("Menu")).layout("#a#a#####", "    b    ")
                .bind('a', new ItemStack(Items.DIAMOND), c -> clicks.add(c.slot()))
                .refreshEvery(2, g -> runs[0]++)
                .animate(13, 2, List.of(new ItemStack(Items.APPLE), new ItemStack(Items.CARROT)));
        assertThat(gui.slots('a')).containsExactly(1, 3);
        assertThat(gui.item(1).is(Items.DIAMOND)).isTrue();
        gui.dispatch(null, 3, 0, ContainerInput.PICKUP);
        assertThat(clicks).containsExactly(3);
        gui.update(0, new ItemStack(Items.EMERALD));
        assertThat(gui.item(0).is(Items.EMERALD)).isTrue();
        assertThat(gui.refreshing()).isFalse();
        gui.opened(null); // no player without a server: the viewer set only counts them
        assertThat(gui.viewers()).hasSize(1);
        for (int i = 0; i < 8; i++) {
            Hooks.scheduler().tick();
        }
        assertThat(runs[0]).isPositive();
        assertThat(gui.item(13).is(Items.APPLE) || gui.item(13).is(Items.CARROT)).isTrue();
        gui.closed(null);
        int after = runs[0];
        for (int i = 0; i < 8; i++) {
            Hooks.scheduler().tick();
        }
        assertThat(runs[0]).isEqualTo(after);
        assertThat(gui.refreshing()).isFalse();
    }

    @Test
    void reopeningTheSameMenuKeepsItRefreshing() {
        Gui gui = Gui.chest(1, Component.literal("Menu")).refreshEvery(2, g -> {});
        // what open() does for a player who has it open: the old container closes first, then the new one is opened
        gui.opened(null);
        gui.closed(null);
        gui.opened(null);
        for (int i = 0; i < 8; i++) {
            Hooks.scheduler().tick();
        }
        assertThat(gui.refreshing()).isTrue();
        assertThat(gui.viewers()).hasSize(1);
        gui.closed(null);
    }
}
