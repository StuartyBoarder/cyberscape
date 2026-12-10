package com.sw.cyberscape

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Where the sun sits for a given hour of the day, on a unit circle in a y-up
 * space. The sun rises in the east at hour 6, passes overhead at noon and sets
 * in the west at hour 18, giving (1,0), (0,1) and (-1,0) respectively. Hours
 * outside 6..18 put the sun below the horizon.
 **/
data class SunPosition(
    val x: Double,
    val y: Double,
) {
    companion object {
        private const val DEGREES_PER_HOUR = 15.0

        fun at(hour: Int): SunPosition {
            val theta = Math.toRadians(DEGREES_PER_HOUR * hour)
            return SunPosition(sin(theta), -cos(theta))
        }

        /**
         * The hour of day the given direction points to, the inverse of {@link #at(int)}.
         * The input need not be a unit vector. Returns a value in 0..23.
         **/
        fun hourAt(
            x: Double,
            y: Double,
        ): Int {
            var theta = Math.toDegrees(atan2(x, -y))
            if (theta < 0.0) theta += 360.0
            return ((theta / DEGREES_PER_HOUR).roundToInt()) % 24
        }
    }
}
