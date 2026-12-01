package io.github.imnotstable.msc.stdlib.fabric;

import io.github.imnotstable.msc.stdlib.geom.Cuboid;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import io.github.imnotstable.msc.stdlib.text.Messages;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import java.util.UUID;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FabricToolkitTest {
    private static boolean bound;

    @BeforeAll
    static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        if (!bound) {
            bound = true;
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
                    .forEach(DataComponentInitializers.PendingComponents::apply);
        }
    }

    @Test
    void customItemsKeepTheirId() {
        CustomItems.register("dash", () -> ItemBuilder.of(Items.FEATHER).name(Component.literal("Dash")).build());
        ItemStack dash = CustomItems.create("dash");
        assertThat(CustomItems.is(dash, "dash")).isTrue();
        assertThat(CustomItems.id(new ItemStack(Items.STONE))).isEmpty();
    }

    @Test
    void regionsAndLanguages() {
        Regions.define("spawn", Level.OVERWORLD, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).noBuild();
        assertThat(Regions.denied(Level.OVERWORLD, new Vec3(5, 5, 5), a -> true)).isTrue();
        assertThat(Regions.denied(Level.NETHER, new Vec3(5, 5, 5), a -> true)).isFalse();
        Lang lang = Lang.of(Messages.of("en", Map.of("hi", "Hi <name>")));
        assertThat(lang.get("de_de", "hi", "name", "Alex")).isEqualTo("Hi Alex");
    }

    @Test
    void snapshotItemsAreCopiesAndRestoreRefillsEverySlot() {
        SimpleContainer inv = new SimpleContainer(5);
        inv.setItem(1, new ItemStack(Items.STONE, 5));
        inv.setItem(4, new ItemStack(Items.SHIELD));
        var saved = Players.copyItems(inv);
        inv.getItem(1).setCount(1);
        inv.setItem(0, new ItemStack(Items.DIRT));
        Players.putItems(inv, saved);
        assertThat(inv.getItem(0).isEmpty()).isTrue();
        assertThat(inv.getItem(1).getCount()).isEqualTo(5);
        assertThat(inv.getItem(4).is(Items.SHIELD)).isTrue();
    }

    @Test
    void nametagsSetResetAndClearOnABoard() {
        Scoreboard board = new Scoreboard();
        UUID id = UUID.fromString("12345678-1234-1234-1234-123456789abc");
        Nametags.apply(board, id, "Alex", Component.literal("[RED] "), Component.empty(), TeamColor.RED);
        var team = board.getPlayersTeam("Alex");
        assertThat(team.getPlayerPrefix().getString()).isEqualTo("[RED] ");
        assertThat(team.getColor()).contains(TeamColor.RED);
        Nametags.apply(board, id, "Alex", Component.literal("[B] "), Component.literal("!"), null);
        assertThat(board.getPlayerTeams()).hasSize(1);
        assertThat(team.getPlayerPrefix().getString()).isEqualTo("[B] ");
        assertThat(team.getPlayerSuffix().getString()).isEqualTo("!");
        assertThat(team.getColor()).contains(TeamColor.RED);
        board.removePlayerTeam(board.getPlayerTeam(Nametags.teamName(id)));
        assertThat(board.getPlayersTeam("Alex")).isNull();
    }

    @Test
    void itemBuilderEnchantFlagsHeadHideTooltip() {
        var sharp = VanillaRegistries.createWorldLookup().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        ItemStack sword = ItemBuilder.of(Items.DIAMOND_SWORD).enchant(sharp, 5)
                .flags(net.minecraft.core.component.DataComponents.ENCHANTMENTS).unbreakable().build();
        assertThat(sword.getEnchantments().getLevel(sharp)).isEqualTo(5);
        assertThat(sword.get(net.minecraft.core.component.DataComponents.TOOLTIP_DISPLAY).hiddenComponents())
                .contains(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
        assertThat(sword.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)).isTrue();
        ItemStack bare = ItemBuilder.of(Items.STONE).hideTooltip().build();
        assertThat(bare.get(net.minecraft.core.component.DataComponents.TOOLTIP_DISPLAY).hideTooltip()).isTrue();
        var profile = new com.mojang.authlib.GameProfile(UUID.randomUUID(), "Steve");
        ItemStack head = ItemBuilder.head(profile).build();
        assertThat(head.is(Items.PLAYER_HEAD)).isTrue();
        assertThat(head.get(net.minecraft.core.component.DataComponents.PROFILE).partialProfile().name())
                .isEqualTo("Steve");
    }
}
