package io.github.imnotstable.msc.bot;

import static io.github.imnotstable.msc.bot.Players.at;
import static io.github.imnotstable.msc.bot.Players.drive;
import static org.assertj.core.api.Assertions.assertThat;

import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitleTextPacket;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.GlobalPos;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSetDefaultSpawnPositionPacket;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatFilterType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerChatPacket;
import org.junit.jupiter.api.Test;

/** until ends on the first tick its condition holds, else reports what the screen showed instead. */
class UntilTest {
    private static String run(TestPlayer p, String line, int titleAt, int ticks) {
        Script.Step step = Script.parse(line);
        p.begin(step);
        for (int i = 1; i <= ticks && step.resultNow() == null; i++) {
            if (i == titleAt) {
                p.receive(new ClientboundSetTitleTextPacket(Component.text("Round 1")));
            }
            p.tick();
        }
        return step.resultNow();
    }

    @Test
    void endsOnTheTickTheTitleShows() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(run(p, "until title round 1", 40, 1200)).isEqualTo("seen at tick 40 (2.0s)");
    }

    @Test
    void aMissReportsTheLastTitleAndChat() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Waiting for players 1/2")));
        p.receive(new ClientboundSystemChatPacket(Component.text("Need 2 players"), false));
        assertThat(run(p, "until title Round 2 max 30", -1, 100)).isEqualTo(
                "not seen in 30 ticks; last title \"Waiting for players 1/2\", last chat \"Need 2 players\"");
    }

    @Test
    void aSavedLimitSaysSoWhenItMissesAndAHandWrittenOneDoesNot() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(run(p, "until title Round 2 max 30 saved", -1, 100))
                .startsWith("not seen in 30 ticks;").endsWith("if the game is just slower)");
        TestPlayer q = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(run(q, "until title Round 2 max 30", -1, 100)).doesNotContain("saved run");
        TestPlayer r = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(run(r, "until title Round 1 max 120 saved", 40, 200)).isEqualTo("seen at tick 40 (2.0s)");
    }

    @Test
    void titleTwoStepsBackFinishesImmediatelyEvenInALaterTurn() throws InterruptedException {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.startScript(new java.util.concurrent.atomic.AtomicInteger(), false);
        p.begin(Script.parse("wait 2"));
        p.tick();
        long tick = p.ticks();
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Wave 1 cleared")));
        p.tick();
        for (int i = 0; i < 101; i++) {
            p.receive(new ClientboundSystemChatPacket(Component.text("Unrelated chat " + i), false));
        }
        drive(p, Script.parse("wait 2"), 20);
        assertThat(p.runTurn(java.util.List.of("until title Wave 1 cleared"), "world", ignored -> {}, () -> -1, 4).text())
                .contains("already shown at step 1 (tick " + tick + ")");
        assertThat(drive(p, Script.parse("until title Wave 1 cleared max 5"), 20)).startsWith("not seen in 5 ticks");
        p.endScript();
    }

    @Test
    void anUntilThatMatchesHistoryKeepsLaterCuesForTheNextUntil() throws InterruptedException {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.startScript(new java.util.concurrent.atomic.AtomicInteger(), false);
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Wave 1 cleared")));
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Wave 2")));
        assertThat(p.runTurn(java.util.List.of("until title Wave 1 cleared"), "world", ignored -> {}, () -> -1, 1).text())
                .contains("already shown");
        assertThat(p.runTurn(java.util.List.of("until title Wave 2"), "world", ignored -> {}, () -> -1, 2).text())
                .contains("already shown");
        p.endScript();
    }

    @Test
    void cueDuringAnotherBotsTurnReportsThatScriptsStep() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        TestPlayer other = at(new FlatWorld(), null, 0.5, 1, 0.5);
        var number = new java.util.concurrent.atomic.AtomicInteger();
        p.startScript(number, false);
        other.startScript(number, false);
        drive(p, Script.parse("wait 1"), 5);
        other.begin(Script.parse("wait 1"));
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Wave 2 cleared")));
        other.tick();
        assertThat(drive(p, Script.parse("until title Wave 2 cleared"), 5)).startsWith("already shown at step 2");
    }

    @Test
    void chatWaitUsesThePreviousUntilEvenWhenItCheckedState() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.startScript(new java.util.concurrent.atomic.AtomicInteger(), false);
        p.receive(new ClientboundSystemChatPacket(Component.text("Old cue"), false));
        drive(p, Script.parse("until health<=20"), 5);
        assertThat(drive(p, Script.parse("until chat Old cue max 3"), 5)).startsWith("not seen in 3 ticks");
        drive(p, Script.parse("say go"), 20);
        p.receive(new ClientboundSystemChatPacket(Component.text("Game started!"), false));
        drive(p, Script.parse("wait 2"), 20);
        assertThat(drive(p, Script.parse("until chat started max 5"), 20)).startsWith("already shown at step 3");
    }

    @Test
    void aTitleFromBeforeTheCallIsIgnored() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(new ClientboundSetTitleTextPacket(Component.text("Round 1")));
        p.startScript(new java.util.concurrent.atomic.AtomicInteger(), false);
        assertThat(run(p, "until title Round 1 max 3", -1, 5)).startsWith("not seen in 3 ticks");
    }

    @Test
    void healthAndNearHold() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(drive(p, Script.parse("until near 0.5,1,0.5"), 5)).isEqualTo("seen at tick 1 (0.1s)");
        p.receive(new ClientboundSetHealthPacket(8, 20, 5));
        assertThat(drive(p, Script.parse("until health<=10"), 5)).startsWith("seen at tick 1");
        assertThat(drive(p, Script.parse("until health<=4 max 3"), 5)).startsWith("not seen in 3 ticks; health 8.0");
    }

    @Test
    void waitSaysWhenItWasCut() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(drive(p, Script.parse("wait 5000"), 1300)).isEqualTo(
                "waited 60.0s, cut from 5000 ticks: wait is at most 1200; for a timer use until");
    }

    /** For player_test fresh=true: where the world spawn is, as the server told the client. */
    @Test
    void keepsTheWorldSpawnTheServerSends() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(p.worldSpawn()).isNull();
        p.receive(new ClientboundSetDefaultSpawnPositionPacket(new GlobalPos(net.kyori.adventure.key.Key.key("minecraft:overworld"),
                Vector3i.from(3, -60, -4)), 0, 0));
        assertThat(p.worldSpawn()).isEqualTo("3,-60,-4 minecraft:overworld");
    }

    private static ClientboundPlayerChatPacket said(String who, String text) {
        return new ClientboundPlayerChatPacket(0, java.util.UUID.randomUUID(), 0, null, text, 0, 0, java.util.List.of(),
                null, ChatFilterType.PASS_THROUGH, Holder.ofId(0), Component.text(who), null);
    }

    @Test
    void theBotsOwnChatIsNoAnswer() {
        TestPlayer p = at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(said("MscTester", "ready"));
        assertThat(drive(p, Script.parse("until chat ready max 3"), 10)).startsWith("not seen in 3 ticks");
        p.receive(said("Host", "ready"));
        assertThat(drive(p, Script.parse("until chat ready max 3"), 10)).startsWith("already shown at step 1");
    }
}
