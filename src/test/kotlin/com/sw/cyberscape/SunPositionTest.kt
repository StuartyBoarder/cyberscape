package com.sw.cyberscape

import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SunPositionTest {
    @Test
    fun sunRisesEastPassesOverheadAndSetsWest() {
        val sunrise = SunPosition.at(6)
        sunrise.x shouldBe (1.0 plusOrMinus 0.001)
        sunrise.y shouldBe (0.0 plusOrMinus 0.001)

        val noon = SunPosition.at(12)
        noon.x shouldBe (0.0 plusOrMinus 0.001)
        noon.y shouldBe (1.0 plusOrMinus 0.001)

        val sunset = SunPosition.at(18)
        sunset.x shouldBe (-1.0 plusOrMinus 0.001)
        sunset.y shouldBe (0.0 plusOrMinus 0.001)

        val midnight = SunPosition.at(0)
        midnight.x shouldBe (0.0 plusOrMinus 0.001)
        midnight.y shouldBe (-1.0 plusOrMinus 0.001)
    }

    @Test
    fun hourAtInvertsAt() {
        for (hour in 0 until 24) {
            val position = SunPosition.at(hour)
            SunPosition.hourAt(position.x, position.y) shouldBe hour
        }
    }
}
