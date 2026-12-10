package com.sw.cyberscape.model

import com.sw.cyberscape.model.grid.DoubleGrid
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class HeightmapExtTest {
    @Test
    fun `normalizes the minimum value to zero`() {
        // expect
        heightmap.sample(x = 0, y = 0, sea = 0.0) shouldBe 0.0
    }

    @Test
    fun `normalizes the maximum value to one`() {
        // expect
        heightmap.sample(x = 0, y = 1, sea = 0.0) shouldBe 1.0
    }

    @Test
    fun `normalizes an intermediate value proportionally`() {
        // expect
        heightmap.sample(x = 1, y = 0, sea = 0.0) shouldBe 0.5
    }

    @Test
    fun `clamps a height below sea level to sea level`() {
        // expect
        heightmap.sample(x = 0, y = 0, sea = 0.3) shouldBe 0.3
    }

    @Test
    fun `leaves a height at exactly sea level unchanged`() {
        // expect
        heightmap.sample(x = 1, y = 0, sea = 0.5) shouldBe 0.5
    }

    @Test
    fun `leaves a height above sea level unchanged`() {
        // expect
        heightmap.sample(x = 0, y = 1, sea = 0.5) shouldBe 1.0
    }

    @Test
    fun `clamps a flat heightmap to sea level`() {
        // expect
        flatHeightmap.sample(x = 0, y = 0, sea = 0.4) shouldBe 0.4
    }

    @Test
    fun `returns zero for a flat heightmap at zero sea level`() {
        // expect
        flatHeightmap.sample(x = 0, y = 0, sea = 0.0) shouldBe 0.0
    }

    private fun DoubleGrid.sample(
        x: Int,
        y: Int,
        sea: Double,
    ): Double = sampleAltitude(x, y, sea)

    // Values run from 10 at (0, 0) to 20 at (0, 1), with 15 at (1, 0) and 12 at (1, 1).
    private val heightmap: DoubleGrid =
        DoubleGrid(size = 2).apply {
            this[0, 0] = 10.0
            this[1, 0] = 15.0
            this[0, 1] = 20.0
            this[1, 1] = 12.0
        }

    private val flatHeightmap: DoubleGrid =
        DoubleGrid(size = 2).apply {
            this[0, 0] = 5.0
            this[1, 0] = 5.0
            this[0, 1] = 5.0
            this[1, 1] = 5.0
        }
}
