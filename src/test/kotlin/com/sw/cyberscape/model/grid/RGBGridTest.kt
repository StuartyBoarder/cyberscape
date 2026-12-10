package com.sw.cyberscape.model.grid

import com.sw.cyberscape.model.types.RGB
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class RGBGridTest {
    @Test
    fun `initialises with provided init function`() {
        // given
        val grid =
            RGBGrid(2) { x, y ->
                RGB(x.toDouble(), y.toDouble(), 0.0)
            }

        // then
        grid[0, 0] shouldBe RGB(0.0, 0.0, 0.0)
        grid[1, 0] shouldBe RGB(1.0, 0.0, 0.0)
        grid[0, 1] shouldBe RGB(0.0, 1.0, 0.0)
        grid[1, 1] shouldBe RGB(1.0, 1.0, 0.0)
    }

    @Test
    fun `stores and retrieves colors`() {
        // given
        val grid = `an RGB grid`(10)
        val c1 = RGB(1.0, 0.0, 0.0)
        val c2 = RGB(0.0, 1.0, 0.0)

        // when
        grid[2, 3] = c1
        grid[7, 1] = c2

        // then
        grid[2, 3] shouldBe c1
        grid[7, 1] shouldBe c2
    }

    @ParameterizedTest(name = "getting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when getting color outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = `an RGB grid`(10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] }
    }

    @ParameterizedTest(name = "setting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when setting color outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = `an RGB grid`(10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] = RGB(1.0, 1.0, 1.0) }
    }

    private fun `an RGB grid`(size: Int) = RGBGrid(size) { _, _ -> RGB(0.0, 0.0, 0.0) }
}
