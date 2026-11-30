package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.bot.Bot;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlaytestTest {
    private static Bot.StepResult ok(String text) {
        return new Bot.StepResult(text, true, null, false);
    }

    @Test
    void savedUntilGetsALimitFromItsWait() {
        Playtest playtest = new Playtest(List.of("Ann: until title Gate", "until chat Hi", "until chat Yo max 500",
                "until chat Late", "wait 5"));
        playtest.result(ok("seen at tick 40 (2.0s)"));
        playtest.result(ok("already shown at step 3 (tick 270)"));
        playtest.result(ok("seen at tick 10 (0.5s)"));
        playtest.result(ok("seen at tick 900 (45.0s)"));
        playtest.result(ok("waited 0.2s"));
        assertThat(playtest.toSave()).containsExactly("Ann: until title Gate max 120 saved", "until chat Hi max 100 saved",
                "until chat Yo max 500", "until chat Late max 1200 saved", "wait 5");
    }

    @Test
    void aSavedLimitNamesTheRouteFileInItsSummary() {
        String text = "not seen in 120 ticks; heard nothing (max from the saved run; raise it in the route file if the game is just slower)";
        assertThat(Playtest.summary(java.nio.file.Path.of("playtests", "gate.txt"), text))
                .contains("raise it in playtests/gate.txt if");
    }
}
