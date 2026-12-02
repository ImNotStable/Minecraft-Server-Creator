package io.github.imnotstable.msc.stdlib.fabric;

import io.github.imnotstable.msc.stdlib.geom.Cuboid;
import io.github.imnotstable.msc.stdlib.geom.Region;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import io.github.imnotstable.msc.stdlib.text.Messages;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import java.util.UUID;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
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
    void regionsGetAtRegionPlayersBypassAndNoDamage() {
        var area = Regions.define("arena", Level.OVERWORLD, Cuboid.of(new Vec3(1000, 0, 1000), new Vec3(1010, 100, 1010)))
                .noDamage().bypass("arena.build");
        assertThat(Regions.get("arena")).isSameAs(area);
        assertThat(Regions.get("none")).isNull();
        assertThat(Regions.at(Level.OVERWORLD, new Vec3(1005, 5, 1005))).containsExactly(area);
        assertThat(Regions.at(Level.OVERWORLD, new Vec3(1050, 5, 1005))).isEmpty();
        assertThat(Regions.at(Level.NETHER, new Vec3(1005, 5, 1005))).isEmpty();
        assertThat(area.region().contains(new Vec3(1005, 5, 1005))).isTrue();
        assertThat(area.players()).isEmpty(); // no server has ticked
        assertThat(area.bypass).isEqualTo("arena.build");
        assertThat(Regions.denied(Level.OVERWORLD, new Vec3(1005, 5, 1005), a -> a.noDamage)).isTrue();
        var in = new Vec3(1005, 5, 1005);
        assertThat(Regions.damageAllowed(Level.OVERWORLD, in, false, false)).isFalse();
        assertThat(Regions.damageAllowed(Level.OVERWORLD, new Vec3(1050, 5, 1005), false, false)).isTrue();
        assertThat(Regions.damageAllowed(Level.NETHER, in, false, false)).isTrue();
        // void and /kill bypass invulnerability and go through
        assertThat(Regions.damageAllowed(Level.OVERWORLD, in, true, false)).isTrue();
        Regions.remove("arena");
    }

    @Test
    void bucketNeedsBothTheClickedBlockAndItsNeighbourBuildable() {
        Regions.define("bucketspawn", Level.OVERWORLD, Cuboid.of(new Vec3(2000, 0, 2000), new Vec3(2010, 100, 2010))).noBuild();
        java.util.function.Predicate<net.minecraft.core.BlockPos> rule = pos -> Regions.canBuild(Level.OVERWORLD, pos);
        var in = new net.minecraft.core.BlockPos(2005, 5, 2005);
        assertThat(Regions.bucketAllowed(in, net.minecraft.core.Direction.UP, rule)).isFalse();
        // clicked block outside, its neighbour inside the area
        var edge = new net.minecraft.core.BlockPos(1999, 5, 2005);
        assertThat(Regions.bucketAllowed(edge, net.minecraft.core.Direction.EAST, rule)).isFalse();
        assertThat(Regions.bucketAllowed(new net.minecraft.core.BlockPos(2050, 5, 2050), net.minecraft.core.Direction.UP, rule)).isTrue();
        // a bypass holder passes every position
        assertThat(Regions.bucketAllowed(in, net.minecraft.core.Direction.UP, pos -> true)).isTrue();
        assertThat(Regions.canUseBucket(null, new ItemStack(Items.STONE))).isTrue();
        Regions.remove("bucketspawn");
    }

    @Test
    void decorationAttackAndInteractionUseTheTargetsPosition() {
        Regions.define("framespawn", Level.OVERWORLD, Cuboid.of(new Vec3(3000, 0, 3000), new Vec3(3010, 100, 3010))).noBuild();
        try {
            for (var type : java.util.List.of(EntityTypes.ITEM_FRAME, EntityTypes.GLOW_ITEM_FRAME,
                    EntityTypes.PAINTING, EntityTypes.ARMOR_STAND)) {
                assertThat(Regions.canModifyDecoration(null, Level.OVERWORLD, type, new Vec3(3005, 5, 3005))).isFalse();
                assertThat(Regions.canModifyDecoration(null, Level.OVERWORLD, type, new Vec3(3050, 5, 3050))).isTrue();
            }
        } finally {
            Regions.remove("framespawn");
        }
    }

    @Test
    void registeredDecorationCallbacksUseTheFramesPosition() throws ReflectiveOperationException {
        Stdlib.init();
        // The callbacks only read the frame's type, dimension and position.
        var level = allocate(ServerLevel.class);
        setField(Level.class, level, "dimension", Level.OVERWORLD);
        var frame = allocate(ItemFrame.class);
        setField(Entity.class, frame, "type", EntityTypes.ITEM_FRAME);
        setField(Entity.class, frame, "level", level);

        Regions.define("callbackspawn", Level.OVERWORLD, Cuboid.of(new Vec3(4000, 0, 4000), new Vec3(4010, 100, 4010)))
                .noBuild();
        try {
            setField(Entity.class, frame, "position", Locations.minecraft(new Vec3(4005, 5, 4005)));
            assertThat(UseEntityCallback.EVENT.invoker().interact(null, level, InteractionHand.MAIN_HAND, frame, null))
                    .isEqualTo(InteractionResult.FAIL);
            assertThat(AttackEntityCallback.EVENT.invoker().interact(null, level, InteractionHand.MAIN_HAND, frame, null))
                    .isEqualTo(InteractionResult.FAIL);

            setField(Entity.class, frame, "position", Locations.minecraft(new Vec3(4050, 5, 4050)));
            assertThat(UseEntityCallback.EVENT.invoker().interact(null, level, InteractionHand.MAIN_HAND, frame, null))
                    .isEqualTo(InteractionResult.PASS);
            assertThat(AttackEntityCallback.EVENT.invoker().interact(null, level, InteractionHand.MAIN_HAND, frame, null))
                    .isEqualTo(InteractionResult.PASS);
        } finally {
            Regions.remove("callbackspawn");
        }
    }

    @Test
    void freeSlotsCountsStorageOnly() {
        SimpleContainer inv = new SimpleContainer(41);
        assertThat(Players.freeSlots(inv)).isEqualTo(36);
        inv.setItem(0, new ItemStack(Items.STONE));
        inv.setItem(35, new ItemStack(Items.STONE));
        inv.setItem(39, new ItemStack(Items.SHIELD)); // armor and off hand slots do not count
        assertThat(Players.freeSlots(inv)).isEqualTo(34);
    }

    @Test
    void healClearsAccumulatedFallDistance() throws ReflectiveOperationException {
        var player = allocate(ServerPlayer.class);
        initializeEntityData(player, Player.class);
        setField(LivingEntity.class, player, "attributes", new AttributeMap(Player.createAttributes().build()));
        setField(Player.class, player, "foodData", new FoodData());
        setField(Player.class, player, "abilities", new Abilities());
        player.fallDistance = 12.0;

        Players.heal(player);

        assertThat(player.fallDistance).isZero();
    }

    private static void initializeEntityData(Entity entity, Class<? extends Entity> dataOwner)
            throws ReflectiveOperationException {
        var builder = new SynchedEntityData.Builder(entity);
        // What Entity's constructor defines before the subclass does.
        var base = SynchedEntityData.Builder.class.getMethod("define", EntityDataAccessor.class, Object.class);
        Object[][] defaults = {{"DATA_SHARED_FLAGS_ID", (byte) 0}, {"DATA_AIR_SUPPLY_ID", 300},
                {"DATA_CUSTOM_NAME_VISIBLE", false}, {"DATA_CUSTOM_NAME", java.util.Optional.empty()},
                {"DATA_SILENT", false}, {"DATA_NO_GRAVITY", false}, {"DATA_POSE", net.minecraft.world.entity.Pose.STANDING},
                {"DATA_TICKS_FROZEN", 0}};
        for (Object[] d : defaults) {
            var f = Entity.class.getDeclaredField((String) d[0]);
            f.setAccessible(true);
            base.invoke(builder, f.get(null), d[1]);
        }
        var define = dataOwner.getDeclaredMethod("defineSynchedData", SynchedEntityData.Builder.class);
        define.setAccessible(true);
        define.invoke(entity, builder);
        setField(Entity.class, entity, "entityData", builder.build());
    }

    @Test
    void hologramSettersReadBack() throws Exception {
        var display = allocate(Display.TextDisplay.class);
        initializeEntityData(display, Display.TextDisplay.class);
        var ctor = Hologram.class.getDeclaredConstructor(Display.TextDisplay.class);
        ctor.setAccessible(true);
        Hologram h = ctor.newInstance(display);

        h.text(Component.literal("Top")).billboard(Display.BillboardConstraints.CENTER).scale(2f)
                .shadow(true).seeThrough(true);
        assertThat(read(display, Display.TextDisplay.class, "getText")).hasToString("literal{Top}");
        assertThat(read(display, Display.class, "getBillboardConstraints")).isEqualTo(Display.BillboardConstraints.CENTER);
        assertThat(scale(display).x()).isEqualTo(2f);
        assertThat((byte) read(display, Display.TextDisplay.class, "getFlags")).isEqualTo((byte) 3);
        h.shadow(false);
        assertThat((byte) read(display, Display.TextDisplay.class, "getFlags")).isEqualTo(Display.TextDisplay.FLAG_SEE_THROUGH);
        h.seeThrough(false);
        assertThat((byte) read(display, Display.TextDisplay.class, "getFlags")).isZero();
        assertThat(h.valid()).isTrue();
        var tags = Entity.class.getDeclaredField("tags"); // the test display skips the constructor
        tags.setAccessible(true);
        tags.set(display, new java.util.HashSet<String>());
        var uuid = Entity.class.getDeclaredField("uuid");
        uuid.setAccessible(true);
        uuid.set(display, java.util.UUID.randomUUID());
        assertThat(Hologram.stale(display)).as("untagged").isFalse();
        display.addTag(Hologram.TAG);
        assertThat(Hologram.stale(display)).as("tagged, not spawned this run: a leftover").isTrue();
        h.track();
        assertThat(Hologram.stale(display)).as("spawned this run").isFalse();
        var removed = Entity.class.getDeclaredField("removalReason");
        removed.setAccessible(true);
        removed.set(display, Entity.RemovalReason.DISCARDED);
        assertThat(h.valid()).isFalse();
    }

    private static <T> T allocate(Class<T> type) throws ReflectiveOperationException {
        // Allocate entities without a running server and without a compile-time reference to Unsafe.
        var unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafe.setAccessible(true);
        return type.cast(unsafe.getType().getMethod("allocateInstance", Class.class).invoke(unsafe.get(null), type));
    }

    private static void setField(Class<?> owner, Object target, String name, Object value) throws ReflectiveOperationException {
        var field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object read(Display d, Class<?> owner, String getter) throws Exception {
        var m = owner.getDeclaredMethod(getter);
        m.setAccessible(true);
        return m.invoke(d);
    }

    private static org.joml.Vector3fc scale(Display d) throws Exception {
        var f = Display.class.getDeclaredField("DATA_SCALE_ID");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        var accessor = (EntityDataAccessor<org.joml.Vector3fc>) f.get(null);
        return d.getEntityData().get(accessor);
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
    void itemBuilderLoreListReplaces() {
        var lore = net.minecraft.core.component.DataComponents.LORE;
        ItemStack lored = ItemBuilder.of(Items.STONE).lore(net.minecraft.network.chat.Component.literal("a"),
                net.minecraft.network.chat.Component.literal("b")).build();
        ItemStack again = ItemBuilder.from(lored).lore(java.util.List.of(net.minecraft.network.chat.Component.literal("c"))).build();
        assertThat(again.get(lore).lines()).hasSize(1);
        assertThat(ItemBuilder.from(lored).lore(net.minecraft.network.chat.Component.literal("c")).build().get(lore).lines()).hasSize(3);
        assertThat(ItemBuilder.from(lored).lore(java.util.List.of()).build().get(lore).lines()).isEmpty();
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

    @Test
    void noPvpStopsPlayerDamageAndBlocksAreTestedAtTheirCentre() {
        Regions.define("lobby", Level.OVERWORLD, Region.sphere(new Vec3(2000.5, 50.5, 2000.5), 3.2)).noPvp();
        var in = new Vec3(2000, 50, 2000);
        assertThat(Regions.damageAllowed(Level.OVERWORLD, in, false, true)).isFalse(); // a player's arrow too
        assertThat(Regions.damageAllowed(Level.OVERWORLD, in, false, false)).isTrue(); // a mob or fall
        // block (1997, 50, 2000): corner 3.5 from the middle, centre 3.0 (radius 3.2): in by centre only
        assertThat(Regions.at(Level.OVERWORLD, Locations.vec(new net.minecraft.core.BlockPos(1997, 50, 2000)))).hasSize(1);
        assertThat(Locations.vec(new net.minecraft.core.BlockPos(1, 2, 3))).isEqualTo(new Vec3(1.5, 2.5, 3.5));
        Regions.remove("lobby");
    }
}
