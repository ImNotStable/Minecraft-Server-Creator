package io.github.imnotstable.msc.bench.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.imnotstable.msc.bot.Footing;
import io.github.imnotstable.msc.protocol.message.AgentInfo;
import io.github.imnotstable.msc.protocol.op.Ops;
import io.github.imnotstable.msc.protocol.transport.AgentClient;
import io.github.imnotstable.msc.protocol.transport.Connection;
import io.github.imnotstable.msc.protocol.transport.OpRouter;
import io.github.imnotstable.msc.protocol.transport.RequestHandler;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The player check reads the game's blocks through the MSC agent in its jar, and falls back to flat ground. */
class GameAgentTest {

    private static final Duration WAIT = Duration.ofSeconds(5);
    /** A 3-high stone wall at x 2 across the path, on the flat ground of the minestom templates. */
    private static final Region AROUND_WALL = Region.of("world", 0, -61, -1, 4, -58, 1);

    /** The game's world as its agent sees it: ground up to y -61 and the wall. */
    private static BlockGrid world(Region r) {
        int[] cells = new int[(int) r.volume()];
        for (int y = r.min().y(); y <= r.max().y(); y++) {
            for (int z = r.min().z(); z <= r.max().z(); z++) {
                for (int x = r.min().x(); x <= r.max().x(); x++) {
                    cells[r.index(x, y, z)] = y <= -61 ? 1 : x == 2 && y <= -58 ? 2 : 0;
                }
            }
        }
        return new BlockGrid(r, List.of("minecraft:air", "minecraft:grass_block", "minecraft:stone"), cells);
    }

    /** Connects as the game's agent would, from the environment the check gives the server. */
    private static AgentClient.Session connectAgent(GameAgent agent, String token, RequestHandler handler,
            List<String> operations) throws Exception {
        Map<String, String> env = agent.environment(new ProcessBuilder()).environment();
        String address = env.get("MSC_CORE_ADDRESS");
        int port = Integer.parseInt(address.substring(address.lastIndexOf(':') + 1));
        return AgentClient.connect("127.0.0.1", port, token == null ? env.get("MSC_TOKEN") : token,
                new AgentInfo("minestom", "test", "26.3", operations), handler, new Connection.Listener() {
                }, WAIT);
    }

    @Test
    void theGamesAgentGivesRealBlocksAndTheWallIsInTheWay() throws Exception {
        OpRouter router = new OpRouter().on(Ops.WORLD_READ,
                p -> new Ops.ReadResult(world(p.region()), List.of(), List.of()));
        try (GameAgent agent = new GameAgent()) {
            connectAgent(agent, null, router, router.operations());

            GameAgent.Blocks blocks = agent.blocks(WAIT, PlayerCheck.FLAT);
            BlockGrid grid = blocks.source().read(AROUND_WALL);

            assertThat(blocks.note()).isEqualTo("blocks: agent");
            // Feet and head height are both blocked: the test player cannot walk or jump through.
            assertThat(grid.stateAt(2, -60, 0)).isEqualTo("minecraft:stone");
            assertThat(Footing.of(grid.stateAt(2, -60, 0))).isEqualTo(Footing.SOLID);
            assertThat(Footing.of(grid.stateAt(2, -59, 0))).isEqualTo(Footing.SOLID);
            assertThat(Footing.of(grid.stateAt(1, -60, 0))).isEqualTo(Footing.OPEN);
            // The flat fallback has no wall: there the player walked through it.
            assertThat(Footing.of(PlayerCheck.FLAT.read(AROUND_WALL).stateAt(2, -60, 0))).isEqualTo(Footing.OPEN);
        }
    }

    @Test
    void anAgentThatLeavesMidScriptHandsOverToFlatGroundAndSaysSo() throws Exception {
        OpRouter router = new OpRouter().on(Ops.WORLD_READ,
                p -> new Ops.ReadResult(world(p.region()), List.of(), List.of()));
        try (GameAgent agent = new GameAgent()) {
            AgentClient.Session session = connectAgent(agent, null, router, router.operations());
            GameAgent.Blocks blocks = agent.blocks(WAIT, PlayerCheck.FLAT);
            assertThat(blocks.source().read(AROUND_WALL).stateAt(2, -60, 0)).isEqualTo("minecraft:stone");

            session.connection().close();
            BlockGrid after = blocks.source().read(AROUND_WALL);

            // The rest of the script walks on flat ground instead of failing a correct game.
            assertThat(Footing.of(after.stateAt(2, -60, 0))).isEqualTo(Footing.OPEN);
            assertThat(blocks.note()).isEqualTo("blocks: agent then flat (agent left)");
        }
    }

    @Test
    void withNoAgentTheCheckFallsBackToFlatGroundAndSaysSo() throws Exception {
        try (GameAgent agent = new GameAgent()) {
            GameAgent.Blocks blocks = agent.blocks(Duration.ofMillis(200), PlayerCheck.FLAT);

            assertThat(blocks.note()).isEqualTo("blocks: flat");
            assertThat(blocks.source()).isSameAs(PlayerCheck.FLAT);
        }
    }

    @Test
    void anAgentThatCannotReadTheWorldOrHasTheWrongTokenGivesFlatGround() throws Exception {
        try (GameAgent agent = new GameAgent()) {
            connectAgent(agent, null, RequestHandler.none(), List.of("server.info"));
            assertThat(agent.blocks(WAIT, PlayerCheck.FLAT).note()).isEqualTo("blocks: flat");
        }
        try (GameAgent agent = new GameAgent()) {
            // The check refuses an agent that does not prove the token.
            assertThatThrownBy(() -> connectAgent(agent, "not-the-token", RequestHandler.none(),
                    List.of(Ops.WORLD_READ.name())));
            assertThat(agent.blocks(Duration.ofMillis(500), PlayerCheck.FLAT).note()).isEqualTo("blocks: flat");
        }
    }
}
