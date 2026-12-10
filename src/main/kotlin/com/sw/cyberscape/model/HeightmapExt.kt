package com.sw.cyberscape.model

import com.sw.cyberscape.model.grid.DoubleGrid

/**
 * Samples heights from a raw heightmap grid, normalizing raw values against the
 * grid's minimum and maximum and clamping them to sea level.
 */
fun DoubleGrid.sampleAltitude(
    x: Int,
    y: Int,
    sea: Double,
): Double {
    val alt = this[x, y]
    val range = max - min
    val normalized = if (range > 0.0) (alt - min) / range else 0.0
    return normalized.coerceAtLeast(sea)
}
