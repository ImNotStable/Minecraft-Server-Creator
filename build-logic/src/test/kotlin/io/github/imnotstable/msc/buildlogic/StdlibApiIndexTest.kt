package io.github.imnotstable.msc.buildlogic

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class StdlibApiIndexTest {
    private fun line(javadoc: String): String {
        val src = "package io.github.imnotstable.msc.stdlib.x;\npublic final class A {\n    /**\n$javadoc\n     */\n    public void run() {}\n}\n"
        return StdlibApiIndex.index(src).lines().first { it.contains("run()") }
    }

    @Test
    fun `a first sentence with no marker is unchanged`() {
        assertThat(line("     * Runs it. A second sentence stays out.")).endsWith("run()  // Runs it")
    }

    @Test
    fun `a Platform sentence in third place is appended`() {
        assertThat(line("     * Runs it. Other detail.\n     * Platform: Minestom differs here. Last."))
            .endsWith("// Runs it. Platform: Minestom differs here")
    }

    @Test
    fun `a long note is cut at 200 characters with an ellipsis`() {
        val out = line("     * Runs it. Platform: ${"word ".repeat(60)}end.")
        val note = out.substringAfter("Platform: ")
        assertThat(note).hasSize(StdlibApiIndex.PLATFORM_CAP).endsWith("…")
    }

    @Test
    fun `Platform inside code or a string is not a marker`() {
        assertThat(line("     * Runs it. See {@code Platform: x} and \"Platform: y\".")).endsWith("// Runs it")
    }
}
