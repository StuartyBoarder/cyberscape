package com.sw.cyberscape.model.types

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class RGBTest {
    @ParameterizedTest(name = "{0} (RGB[{1}, {2}, {3}]) should pack to {4}")
    @CsvSource(
        "Black, 0.0, 0.0, 0.0, 0xff000000",
        "White, 1.0, 1.0, 1.0, 0xffffffff",
        "Red, 1.0, 0.0, 0.0, 0xffff0000",
        "Green, 0.0, 1.0, 0.0, 0xff00ff00",
        "Blue, 0.0, 0.0, 1.0, 0xff0000ff",
        "Grey, 0.5, 0.5, 0.5, 0xff7f7f7f",
    )
    fun `packs known colors correctly`(
        color: String,
        r: Double,
        g: Double,
        b: Double,
        expected: Long,
    ) {
        // given
        val color = RGB(r, g, b)

        // expect
        color.toArgb() shouldBe expected.toInt()
    }

    @ParameterizedTest(name = "value {0} should be clamped")
    @CsvSource(
        "-1.0, 0xff000000", // Underflow to black
        "2.0, 0xffffffff", // Overflow to white
    )
    fun `clamps channels outside unit range`(
        input: Double,
        expectedArgb: Long,
    ) {
        // given
        val color = RGB(input, input, input)

        // expect
        color.toArgb() shouldBe expectedArgb.toInt()
    }

    @Test
    fun `rounds values near boundary`() {
        // 0.5 should pack to a specific, verifiable ARGB value.
        // 0.5 * 255.5 = 127.75 -> 127 (0x7f)
        // given
        val mid = RGB(0.5, 0.0, 0.0)

        // expect
        mid.toArgb() shouldBe 0xff7f0000.toInt()
    }
}
