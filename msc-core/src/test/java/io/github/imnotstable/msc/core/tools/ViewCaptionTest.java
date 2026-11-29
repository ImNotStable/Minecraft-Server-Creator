package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The view line carries the renderer's marker list, legend left out and cut at an entry (ADR 0152). */
class ViewCaptionTest {
    @Test
    void theMarkerListFollowsTheCaptionCutAtAnEntry() {
        String caption = "Camera view.\nVisible: grass.\nMarkers, numbered (red dot = hostile, green dot = creature): "
                + "1 zombie at 3,64,5; 2 villager \"Shopkeeper\" at 1,64,7. Behind blocks (hollow or faded): 2.";
        assertThat(PlayerTools.markerLine(caption, 2))
                .isEqualTo("\nmarkers: 1 zombie at 3,64,5; 2 villager \"Shopkeeper\" at 1,64,7. Behind blocks "
                        + "(hollow or faded): 2.");
        assertThat(PlayerTools.markerLine("Camera view.\nVisible: grass.", 0)).isEmpty();

        StringBuilder many = new StringBuilder("Markers, numbered (red dot = hostile): ");
        for (int i = 1; i <= 20; i++) {
            many.append(i == 1 ? "" : "; ").append(i).append(" zombie at ").append(i).append(",64,").append(i);
        }
        String cut = PlayerTools.markerLine(many.toString(), 20);
        assertThat(cut).startsWith("\nmarkers: 1 zombie at 1,64,1; ").endsWith("; +12 more").doesNotContain("hostile");
        assertThat(cut.length()).isLessThanOrEqualTo("\nmarkers: ".length() + PlayerTools.MARKER_CHARS + 15);
    }

    @Test
    void viewCaptionMentionsBlocksAndSignsReadAtEnd() {
        assertThat(PlayerTools.VIEW_CAPTION).contains("blocks and signs as at the end of this call");
    }

    @ParameterizedTest
    @CsvSource({"zombie, '', 17", "zombie, .5, 19", "Dr.Zom, '', 17"})
    void cutMarkerListCountsDrawnAndUndrawnMarkers(String label, String fraction, int leftOut) {
        StringBuilder many = new StringBuilder("Markers, numbered (red dot = hostile): ");
        for (int i = 1; i <= 20; i++) {
            many.append(i == 1 ? "" : "; ").append(i).append(' ').append(label).append(" at ")
                    .append(i).append(fraction).append(",64,").append(i).append(fraction);
        }
        many.append(". 5 more not drawn: 5 zombie; world_entities lists entities.");
        String cut = PlayerTools.markerLine(many.toString(), 25);
        assertThat(cut).startsWith("\nmarkers: 1 " + label + " at 1" + fraction + ",64,1" + fraction + "; ")
                .endsWith("; +" + leftOut + " more");
    }
}
