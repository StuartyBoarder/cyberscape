package com.sw.cyberscape.model

import com.sw.cyberscape.model.ColorSampler.Companion.BLEND_PAD
import com.sw.cyberscape.model.ColorSampler.Companion.BLUE
import com.sw.cyberscape.model.ColorSampler.Companion.GREEN
import com.sw.cyberscape.model.ColorSampler.Companion.ROCK
import com.sw.cyberscape.model.ColorSampler.Companion.ROCK_BAND
import com.sw.cyberscape.model.ColorSampler.Companion.SAND
import com.sw.cyberscape.model.ColorSampler.Companion.SAND_BAND
import com.sw.cyberscape.model.ColorSampler.Companion.WHITE
import com.sw.cyberscape.model.types.RGB
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeBetween
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ColorSamplerTest {
    @ParameterizedTest
    @CsvSource("0.0", "0.1", "0.15")
    fun `uses blue for altitudes below sea level`(altitude: Double) {
        // given
        val landscapeData = aLandscapeData(sea = 0.2)

        // when
        val color = `color is sampled`(landscapeData, altitude)

        // then
        color shouldBe BLUE
    }

    @Test
    fun `blends blue and sand at the water edge`() {
        // given
        val landscapeData = aLandscapeData(sea = 0.3)

        // when
        val color = `color is sampled`(landscapeData, 0.3 + BLEND_PAD / 2)

        // then
        color.shouldBeBlendOf(BLUE, SAND)
    }

    @Test
    fun `uses sand for beaches above the water edge blend`() {
        // given
        val landscapeData = aLandscapeData(sea = 0.3)

        // when
        val color = `color is sampled`(landscapeData, 0.3 + BLEND_PAD)

        // then
        color shouldBe SAND
    }

    @Test
    fun `blends sand and green at the beach grass edge`() {
        // given
        val landscapeData = aLandscapeData(sea = 0.4)

        // when
        val color = `color is sampled`(landscapeData, 0.4 + SAND_BAND + BLEND_PAD / 2)

        // then
        color.shouldBeBlendOf(SAND, GREEN)
    }

    @Test
    fun `uses green for grass above the sand band`() {
        // given
        val landscapeData = aLandscapeData(sea = 0.3)

        // when
        val color = `color is sampled`(landscapeData, 0.3 + SAND_BAND + BLEND_PAD)

        // then
        color shouldBe GREEN
    }

    @Test
    fun `uses green for grass below the rock band`() {
        // given
        val landscapeData = aLandscapeData(snow = 0.8)

        // when
        val color = `color is sampled`(landscapeData, 0.8 - ROCK_BAND - BLEND_PAD)

        // then
        color shouldBe GREEN
    }

    @Test
    fun `blends green and rock at the grass rock edge`() {
        // given
        val landscapeData = aLandscapeData(snow = 0.8)

        // when
        val color = `color is sampled`(landscapeData, 0.8 - ROCK_BAND - BLEND_PAD / 2)

        // then
        color.shouldBeBlendOf(GREEN, ROCK)
    }

    @Test
    fun `uses rock in the band below the snow line`() {
        // given
        val landscapeData = aLandscapeData(snow = 0.7)

        // when
        val color = `color is sampled`(landscapeData, 0.7 - BLEND_PAD)

        // then
        color shouldBe ROCK
    }

    @Test
    fun `blends rock and white at the rock snow edge`() {
        // given
        val landscapeData = aLandscapeData(snow = 0.7)

        // when
        val color = `color is sampled`(landscapeData, 0.7)

        // then
        color.shouldBeBlendOf(ROCK, WHITE)
    }

    @Test
    fun `uses white for altitudes above the snow line blend`() {
        // given
        val landscapeData = aLandscapeData(snow = 0.5)

        // when
        val color = `color is sampled`(landscapeData, 0.5 + BLEND_PAD)

        // then
        color shouldBe WHITE
    }

    private fun `color is sampled`(
        data: LandscapeData,
        altitude: Double,
    ): RGB = ColorSampler(data).colorAt(altitude)

    private infix fun RGB.shouldBe(color: RGB) {
        this.r shouldBe (color.r plusOrMinus 0.001)
        this.g shouldBe (color.g plusOrMinus 0.001)
        this.b shouldBe (color.b plusOrMinus 0.001)
    }

    private fun RGB.shouldBeBlendOf(
        color1: RGB,
        color2: RGB,
    ) {
        this.r.shouldBeBetween(minOf(color1.r, color2.r), maxOf(color1.r, color2.r), 0.001)
        this.g.shouldBeBetween(minOf(color1.g, color2.g), maxOf(color1.g, color2.g), 0.001)
        this.b.shouldBeBetween(minOf(color1.b, color2.b), maxOf(color1.b, color2.b), 0.001)
    }
}
