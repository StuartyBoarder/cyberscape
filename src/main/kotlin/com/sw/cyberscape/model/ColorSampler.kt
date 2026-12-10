package com.sw.cyberscape.model

import com.sw.cyberscape.model.types.RGB

class ColorSampler(
    var landscapeData: LandscapeData,
) {
    /**
     * The color of the terrain at a single point, from its altitude and the landscape's
     * sea and snow lines.
     **/
    fun colorAt(altitude: Double): RGB {
        val sandLine = landscapeData.sea + SAND_BAND
        val rockLine = landscapeData.snow - ROCK_BAND

        return when {
            // --- 1. PURE WATER ZONE ---
            // The sea stays perfectly solid blue right up to the tide line
            altitude <= landscapeData.sea -> {
                BLUE
            }

            // --- 2. TIDE LINE TO SOLID BEACH BORDER ---
            // A tiny, sharp transition from water to sand to prevent jagged grid steps
            altitude < landscapeData.sea + BLEND_PAD -> {
                val fraction = (altitude - landscapeData.sea) / BLEND_PAD
                BLUE.mix(SAND, fraction)
            }

            // --- 3. SOLID BEACH ZONE ---
            altitude < sandLine - BLEND_PAD -> {
                SAND
            }

            // --- 4. BEACH TO GRASS BORDER ---
            altitude < sandLine + BLEND_PAD -> {
                val fraction = (altitude - (sandLine - BLEND_PAD)) / (BLEND_PAD * 2)
                SAND.mix(GREEN, fraction)
            }

            // --- 5. SOLID GRASS VALLEY ---
            altitude < rockLine - BLEND_PAD -> {
                GREEN
            }

            // --- 6. GRASS TO ROCK BORDER ---
            altitude < rockLine + BLEND_PAD -> {
                val fraction = (altitude - (rockLine - BLEND_PAD)) / (BLEND_PAD * 2)
                GREEN.mix(ROCK, fraction)
            }

            // --- 7. SOLID ROCK BELT ---
            altitude < landscapeData.snow - BLEND_PAD -> {
                ROCK
            }

            // --- 8. ROCK TO SNOW BORDER ---
            altitude < landscapeData.snow + BLEND_PAD -> {
                val fraction = (altitude - (landscapeData.snow - BLEND_PAD)) / (BLEND_PAD * 2)
                ROCK.mix(WHITE, fraction)
            }

            // --- 9. SOLID SNOW CAP ---
            else -> {
                WHITE
            }
        }
    }

    companion object {
        internal const val SAND_BAND = 0.03
        internal const val ROCK_BAND = 0.1

        // The narrow window width where colors actually feather together
        internal const val BLEND_PAD = 0.01

        internal val BLUE = RGB(0.15, 0.35, 0.50)
        internal val GREEN = RGB(0.32, 0.52, 0.26)
        internal val ROCK = RGB(0.45, 0.43, 0.40)
        internal val WHITE = RGB(1.0, 1.0, 1.0)
        internal val SAND = RGB(0.76, 0.70, 0.50)
    }
}
