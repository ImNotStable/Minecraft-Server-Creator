package io.github.imnotstable.msc.core.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.JsonObject;
import io.github.imnotstable.msc.core.FakeAgent;
import io.github.imnotstable.msc.protocol.Limits;
import io.github.imnotstable.msc.protocol.op.Events;
import io.github.imnotstable.msc.protocol.transport.AgentClient;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class AgentHubTest {
    @Test
    void theCallTimeoutOutlastsEveryWaitOfOneAgentOperation() {
        // Else the core gives up on a write the agent still finishes, and its undo id is lost (#275).
        assertThat(AgentHub.CALL_TIMEOUT).isGreaterThan(Limits.AGENT_WAIT.multipliedBy(Limits.AGENT_WAITS_PER_OP));
    }

    @Test
    void aPlayerJoinWatchMatchesOnlyItsBotAndItsAgent() throws Exception {
        try (AgentHub hub = new AgentHub(0, "t")) {
            AgentClient.Session first = new FakeAgent().connect(hub.address(), hub.token());
            var source = hub.require();
            var seen = hub.watchPlayerJoin(source, "MscTester");
            var other = hub.watchPlayerJoin(source, "OtherPlayer");
            JsonObject player = new JsonObject();
            player.addProperty("name", "MscTester");

            AgentClient.Session second = new FakeAgent().connect(hub.address(), hub.token());
            second.connection().sendEvent(Events.PLAYER_JOIN, player);
            // The new agent's ready event is read after its join event on the same connection.
            long readyBefore = hub.readyCount();
            second.connection().sendEvent(Events.SERVER_READY, new JsonObject());
            assertThat(hub.awaitReady(readyBefore, Duration.ofSeconds(5))).isTrue();
            assertThat(seen.isDone()).isFalse();

            first.connection().sendEvent(Events.PLAYER_JOIN, player);
            seen.get(5, TimeUnit.SECONDS);
            assertThat(other.isDone()).isFalse();
            other.cancel(false);
        }
    }

    @Test
    void aFixedPortThatIsLetGoSoonIsWaitedFor() throws Exception {
        // #721: the port a switch's old workspace, or an exiting core, is still letting go.
        ServerSocket holder = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        int port = holder.getLocalPort();
        Thread release = Thread.ofVirtual().start(() -> {
            try (holder) {
                Thread.sleep(300);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
        try (AgentHub hub = new AgentHub(port, "t")) {
            assertThat(hub.address()).endsWith(":" + port);
        }
        release.join();
    }

    @Test
    void awaitGoneWaitsForAnAgentThatIsLeavingAndNotForOneThatStays() throws Exception {
        // A rollback right after server_stop saw the stopped server's agent, still connected, as another's.
        try (AgentHub hub = new AgentHub(0, "t")) {
            AgentClient.Session agent = new FakeAgent().connect(hub.address(), hub.token());
            assertThat(hub.require()).isNotNull();
            assertThat(hub.awaitGone(Duration.ofMillis(100))).isFalse();
            Thread.ofVirtual().start(() -> {
                try {
                    Thread.sleep(200);
                    agent.connection().close();
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
            });
            assertThat(hub.awaitGone(Duration.ofSeconds(20))).isTrue();
            assertThat(hub.current()).isNull();
        }
    }

    @Test
    void anAgentThatSaidItsServerIsStoppingIsNotWaitedFor() throws Exception {
        // #703: with an agent expected (an attached server), a call after the agent left waited the whole 30 s.
        try (AgentHub hub = new AgentHub(0, "t")) {
            hub.agentExpected(() -> true);
            hub.connectWait(Duration.ofSeconds(60));
            AgentClient.Session first = new FakeAgent().connect(hub.address(), hub.token());
            assertThat(hub.require()).isNotNull();
            first.connection().sendEvent(Events.SERVER_STOPPING, new JsonObject());
            first.connection().close();
            long start = System.nanoTime();
            while (hub.current() != null || hub.refusal() == null) {
                assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(20));
                Thread.sleep(10);
            }
            // The answer is the session's own (#711): ServerManager says "stopping" only while its process runs.
            assertThatThrownBy(hub::require).hasMessage(AgentHub.NOT_RUNNING);
            hub.notRunning(() -> AgentHub.STOPPING);
            assertThatThrownBy(hub::require).hasMessage(AgentHub.STOPPING);
            hub.notRunning(() -> AgentHub.NOT_RUNNING);
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(20));

            // A new agent (a new server run) is waited for and used again.
            AgentClient.Session second = new FakeAgent().connect(hub.address(), hub.token());
            try {
                // The client's handshake can end before the hub's: until then the last run's stop still answers.
                while (hub.current() == null) {
                    assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(20));
                    Thread.sleep(10);
                }
                assertThat(hub.require()).isNotNull();
                assertThat(hub.refusal()).isNull();
            } finally {
                second.connection().close();
            }
        }
    }

    @Test
    void anExitBetweenTheCheckAndTheWaitIsNotLost() throws Exception {
        // #710: the process exited (its onExit signalled) after refusal() asked but before require() waited.
        try (AgentHub hub = new AgentHub(0, "t")) {
            AtomicBoolean alive = new AtomicBoolean(true);
            AtomicBoolean first = new AtomicBoolean(true);
            hub.connectWait(Duration.ofSeconds(5));
            hub.agentExpected(() -> {
                boolean answer = alive.get();
                if (first.getAndSet(false)) {
                    alive.set(false);
                    Thread t = Thread.ofPlatform().start(hub::serverChanged);
                    try {
                        t.join();
                    } catch (InterruptedException e) {
                        throw new IllegalStateException(e);
                    }
                }
                return answer;
            });
            long start = System.nanoTime();
            assertThatThrownBy(hub::require).hasMessageContaining("not running");
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(1));
        }
    }

    @Test
    void requireDoesNotHoldTheHubLockWhileAskingWhetherAnAgentIsExpected() throws Exception {
        try (AgentHub hub = new AgentHub(0, "t")) {
            CountDownLatch asking = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            hub.connectWait(Duration.ofMillis(100));
            // Like ServerManager.running() while start() holds its monitor and calls readyCount().
            hub.agentExpected(() -> {
                asking.countDown();
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return false;
            });
            CompletableFuture<Void> require = CompletableFuture.runAsync(() -> {
                try {
                    hub.require();
                } catch (Exception expected) {
                    // No agent: require fails, which is fine here.
                }
            });
            assertThat(asking.await(10, TimeUnit.SECONDS)).isTrue();
            try {
                assertThat(CompletableFuture.supplyAsync(hub::readyCount).get(2, TimeUnit.SECONDS)).isZero();
                assertThat(CompletableFuture.supplyAsync(hub::current).get(2, TimeUnit.SECONDS)).isNull();
            } finally {
                release.countDown();
            }
            require.get(10, TimeUnit.SECONDS);
        }
    }
}
