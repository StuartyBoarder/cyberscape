package com.sw.cyberscape.model.grid

import com.sw.cyberscape.model.types.Point3D
import com.sw.cyberscape.model.types.RGB
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class Point3DGridTest {
    @Test
    fun `initialises with provided init function`() {
        // given
        val grid =
            Point3DGrid(2) { x, y ->
                Point3D(x.toDouble(), y.toDouble(), 0.0)
            }

        // then
        grid[0, 0] shouldBe Point3D(0.0, 0.0, 0.0)
        grid[1, 0] shouldBe Point3D(1.0, 0.0, 0.0)
        grid[0, 1] shouldBe Point3D(0.0, 1.0, 0.0)
        grid[1, 1] shouldBe Point3D(1.0, 1.0, 0.0)
    }

    @Test
    fun `stores and retrieves points`() {
        // given
        val grid = `a Point3D grid`(10)
        val p1 = Point3D(1.0, 2.0, 3.0)
        val p2 = Point3D(4.0, 5.0, 6.0)

        // when
        grid[2, 3] = p1
        grid[7, 1] = p2

        // then
        grid[2, 3] shouldBe p1
        grid[7, 1] shouldBe p2
    }

    @ParameterizedTest(name = "getting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when getting point outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = `a Point3D grid`(10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] }
    }

    @ParameterizedTest(name = "setting at ({0}, {1}) should throw")
    @CsvSource("10, 0", "0, 10", "-1, 0", "0, -1")
    fun `throws exception when setting point outside bounds`(
        x: Int,
        y: Int,
    ) {
        // given
        val grid = `a Point3D grid`(10)

        // expect
        shouldThrow<IndexOutOfBoundsException> { grid[x, y] = Point3D(0.0, 0.0, 0.0) }
    }

    private fun `a Point3D grid`(size: Int) = Point3DGrid(size) { _, _ -> Point3D(0.0, 0.0, 0.0) }
}
