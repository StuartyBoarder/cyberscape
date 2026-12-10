package com.sw.cyberscape.model.grid

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class DoubleGridTest {
    @Test
    fun `stores and retrieves values`() {
        // given
        val grid = DoubleGrid(size = 10)

        // when
        grid[2, 3] = 42.0
        grid[7, 1] = 123.456

        // then
        grid[2, 3] shouldBe 42.0
        grid[7, 1] shouldBe 123.456
    }

    @Test
    fun `tracks the minimum value`() {
        // given
        val grid = DoubleGrid(size = 2)

        // when
        grid[0, 0] = 10.0
        grid[1, 0] = 5.0
        grid[0, 1] = 15.0
        grid[1, 1] = 2.0

        // then
        grid.min shouldBe 2.0
    }

    @Test
    fun `tracks the maximum value`() {
        // given
        val grid = DoubleGrid(size = 2)

        // when
        grid[0, 0] = 10.0
        grid[1, 0] = 5.0
        grid[0, 1] = 15.0
        grid[1, 1] = 2.0

        // then
        grid.max shouldBe 15.0
    }

    @Test
    fun `starts with infinite min and max`() {
        // given
        val grid = DoubleGrid(size = 5)

        // then
        grid.min shouldBe Double.POSITIVE_INFINITY
        grid.max shouldBe Double.NEGATIVE_INFINITY
    }

    @ParameterizedTest(name = "getting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when getting value outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = DoubleGrid(size = 10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] }
    }

    @ParameterizedTest(name = "setting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when setting value outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = DoubleGrid(size = 10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] = 1.0 }
    }
}
