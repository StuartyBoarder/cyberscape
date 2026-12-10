package com.sw.cyberscape.model.types

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

class Point3DTest {
    @Test
    fun `creates a point from finite coordinates`() {
        // expect
        val point = Point3D(1.0, 2.0, 3.0)

        point.x shouldBe 1.0
        point.y shouldBe 2.0
        point.z shouldBe 3.0
    }

    @Test
    fun `creates a point from negative coordinates`() {
        // expect
        val point = Point3D(-1.5, -2.5, -3.5)

        point.x shouldBe -1.5
        point.y shouldBe -2.5
        point.z shouldBe -3.5
    }

    @Test
    fun `creates a point from zero coordinates`() {
        // expect
        val point = Point3D(0.0, 0.0, 0.0)

        point.x shouldBe 0.0
        point.y shouldBe 0.0
        point.z shouldBe 0.0
    }

    @Test
    fun `rejects a non finite x coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(Double.NaN, 1.0, 2.0)
            }

        // then
        ex.message shouldContain "x"
    }

    @Test
    fun `rejects an infinite x coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(Double.POSITIVE_INFINITY, 1.0, 2.0)
            }

        // then
        ex.message shouldContain "x"
    }

    @Test
    fun `rejects a non finite y coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(1.0, Double.NaN, 2.0)
            }

        // then
        ex.message shouldContain "y"
    }

    @Test
    fun `rejects an infinite y coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(1.0, Double.NEGATIVE_INFINITY, 2.0)
            }

        // then
        ex.message shouldContain "y"
    }

    @Test
    fun `rejects a non finite z coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(1.0, 2.0, Double.NaN)
            }

        // then
        ex.message shouldContain "z"
    }

    @Test
    fun `rejects an infinite z coordinate`() {
        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                Point3D(1.0, 2.0, Double.POSITIVE_INFINITY)
            }

        // then
        ex.message shouldContain "z"
    }
}
