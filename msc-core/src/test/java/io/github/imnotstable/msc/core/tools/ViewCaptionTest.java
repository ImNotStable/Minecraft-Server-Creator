package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The view line carries the renderer's marker list, legend left out and cut at an entry (ADR 0152). */
class ViewCaptionTest {
    @Test
    void theMarkerListFollowsTheCaptionCutAtAnEntry() {
        String caption = "Camera view.\nVisible: grass.\nMarkers, numbered (red dot = hostile, green dot = creature): "
                + "1 zombie at 3,64,5; 2 villager \"Shopkeeper\" at 1,64,7. Behind blocks (hollow or faded): 2.";
        assertThat(PlayerTools.markerLine(caption))
                .isEqualTo("\nmarkers: 1 zombie at 3,64,5; 2 villager \"Shopkeeper\" at 1,64,7. Behind blocks "
                        + "(hollow or faded): 2.");
        assertThat(PlayerTools.markerLine("Camera view.\nVisible: grass.")).isEmpty();

        StringBuilder many = new StringBuilder("Markers, numbered (red dot = hostile): ");
        for (int i = 1; i <= 20; i++) {
            many.append(i == 1 ? "" : "; ").append(i).append(" zombie at ").append(i).append(",64,").append(i);
        }
        String cut = PlayerTools.markerLine(many.toString());
        assertThat(cut).startsWith("\nmarkers: 1 zombie at 1,64,1; ").endsWith("; ...").doesNotContain("hostile");
        assertThat(cut.length()).isLessThanOrEqualTo("\nmarkers: ".length() + PlayerTools.MARKER_CHARS + 5);
    }
}
