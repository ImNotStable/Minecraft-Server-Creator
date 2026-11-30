package io.github.imnotstable.msc.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ScriptTest {
    @Test
    void parsesActionsWithCommasOrSpaces() {
        assertThat(Script.parse("goto 1.5,-60,2.5 sprint jump")).isInstanceOf(Script.Goto.class);
        assertThat(Script.parse("goto 1.5 -60 2.5")).isInstanceOf(Script.Goto.class);
        assertThat(Script.parse("goto 1.5, 2.5")).isInstanceOf(Script.Goto.class);
        assertThat(Script.parse("forward 20 sprint")).isInstanceOf(Script.Forward.class);
        assertThat(Script.parse("wait 5")).isInstanceOf(Script.Wait.class);
        assertThat(Script.parse("jump")).isInstanceOf(Script.Jump.class);
        assertThat(Script.parse("walk 3,-60,4 sprint")).isInstanceOf(Script.Route.class);
        for (String ok : new String[] {"tp 0.5 -60 0.5", "look 90 -10", "lookat 1,2,3", "use", "use 1 2 3", "attack",
                "slot 3", "say hi there", "/time set day", "entities", "attack zombie", "interact", "interact villager",
                "inventory", "hud", "close"}) {
            assertThat(Script.parse(ok).text()).isEqualTo(ok);
        }
    }

    @Test
    void onlyMovementEndsOnAServerTeleport() {
        for (String move : new String[] {"walk 1,2,3", "goto 1,2,3", "forward 20", "jump"}) {
            assertThat(Script.parse(move).endsOnTeleport()).as(move).isTrue();
        }
        for (String other : new String[] {"wait 20", "say hi", "inventory", "attack", "/game status"}) {
            assertThat(Script.parse(other).endsOnTeleport()).as(other).isFalse();
        }
    }

    @Test
    void badLinesSayWhatIsWrong() {
        assertThatThrownBy(() -> Script.parse("fly 1,2,3")).hasMessageStartingWith("unknown action \"fly\". Actions: goto");
        assertThatThrownBy(() -> Script.parse("tp 1,2")).hasMessage("expected 3 numbers in \"1,2\": tp 1,2");
        assertThatThrownBy(() -> Script.parse("slot 12")).hasMessage("slot is 1 to 9: slot 12");
        assertThatThrownBy(() -> Script.parse("wait")).hasMessage("missing value: wait");
        // #717: the whole list is read without a server, so a caller refuses it before joining.
        Bots.check(java.util.List.of("say hi", "goto 1,2,3", "/game start"));
        assertThatThrownBy(() -> Bots.check(java.util.List.of("say hi", "jmup", "wait")))
                .hasMessageStartingWith("unknown action \"jmup\"");
    }

    @Test
    void useSaysWhenTheBlockIsBeyondReach() {
        assertThat(Script.clicked(3.0)).isEqualTo("clicked the block");
        assertThat(Script.clicked(12.34)).isEqualTo("clicked the block from 12.3 blocks: beyond a player's reach (4.5), goto closer");
    }

    @Test
    void untilParsesItsFormsAndRefusesAMaxOverTheCap() {
        for (String ok : new String[] {"until chat Round 1", "until title Round 1 max 600", "until actionbar 3s",
                "until sidebar Wave 2", "until bossbar Boss", "until health<=10", "until health <= 4.5 max 100",
                "until near 1,-60,2", "until near 1 -60 2 3", "until dead", "UNTIL dead max 1200", "until dead max 90 saved"}) {
            assertThat(Script.parse(ok)).as(ok).isInstanceOf(Script.Until.class);
            assertThat(Script.parse(ok).endsOnTeleport()).as(ok).isFalse();
        }
        assertThatThrownBy(() -> Script.parse("until title Round 1 max 1201"))
                .hasMessageStartingWith("until waits at most 1200 ticks (60 s), not 1201");
        assertThatThrownBy(() -> Script.parse("until dead max 0")).hasMessageContaining("at most 1200 ticks");
        assertThatThrownBy(() -> Script.parse("until chat")).hasMessage("missing text: until chat");
        assertThatThrownBy(() -> Script.parse("until")).hasMessageStartingWith("not an until: until. Forms:");
        assertThatThrownBy(() -> Script.parse("until near 1,2")).hasMessageStartingWith("expected 3 or 4 numbers");
        // A bot may not be called until (multi-bot, ADR 0142): it is an action.
        assertThatThrownBy(() -> Bots.check(java.util.List.of("until"))).hasMessageNotContaining("unknown action");
    }
}
