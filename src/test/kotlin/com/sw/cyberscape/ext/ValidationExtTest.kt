package com.sw.cyberscape.ext

import com.sw.cyberscape.model.LandscapeDataField
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ValidationExtTest {
    @ParameterizedTest(name = "does not throw for valid {1} value {0}")
    @CsvSource(
        "1.0, LOD",
        "5.0, LOD",
        "10.0, LOD",
        "0.0, ROUGHNESS",
        "0.5, ROUGHNESS",
        "1.0, ROUGHNESS",
        "0.0, SEA_LEVEL",
        "0.2, SEA_LEVEL",
        "1.0, SEA_LEVEL",
        "0.0, SNOW_LEVEL",
        "0.8, SNOW_LEVEL",
        "1.0, SNOW_LEVEL",
        "0.0, EXAGGERATION",
        "1.0, EXAGGERATION",
    )
    fun `does not throw for valid values`(
        value: Double,
        fieldName: String,
    ) {
        // given
        val field = LandscapeDataField.valueOf(fieldName)

        // expect
        shouldNotThrowAny { value validate field }
    }

    @ParameterizedTest(name = "throws for invalid {1} value {0}")
    @CsvSource(
        "0.0, LOD",
        "11.0, LOD",
        "-0.1, ROUGHNESS",
        "1.1, ROUGHNESS",
        "-0.1, SEA_LEVEL",
        "1.1, SEA_LEVEL",
        "-0.1, SNOW_LEVEL",
        "1.1, SNOW_LEVEL",
    )
    fun `throws IllegalArgumentException for values outside the range`(
        value: Double,
        fieldName: String,
    ) {
        // given
        val field = LandscapeDataField.valueOf(fieldName)

        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                value validate field
            }

        // then
        ex.message shouldContain field.fieldName
    }

    @ParameterizedTest(name = "does not throw for valid integer {1} value {0}")
    @CsvSource(
        "1, LOD",
        "5, LOD",
        "10, LOD",
        "0, HOUR",
        "23, HOUR",
        "50, STEP_MILLIS",
        "1500, STEP_MILLIS",
    )
    fun `does not throw for valid integer values`(
        value: Int,
        fieldName: String,
    ) {
        // given
        val field = LandscapeDataField.valueOf(fieldName)

        // expect
        shouldNotThrowAny { value validate field }
    }

    @ParameterizedTest(name = "throws for invalid integer {1} value {0}")
    @CsvSource(
        "0, LOD",
        "11, LOD",
        "24, HOUR",
        "-1, HOUR",
        "49, STEP_MILLIS",
        "1501, STEP_MILLIS",
    )
    fun `throws IllegalArgumentException for integer values outside the range`(
        value: Int,
        fieldName: String,
    ) {
        // given
        val field = LandscapeDataField.valueOf(fieldName)

        // when
        val ex =
            shouldThrow<IllegalArgumentException> {
                value validate field
            }

        // then
        ex.message shouldContain field.fieldName
    }
}
