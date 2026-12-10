package com.sw.cyberscape.model.types

import java.lang.IllegalArgumentException

/** A point in three-dimensional space. */
data class Point3D(
    val x: Double,
    val y: Double,
    val z: Double,
) {
    init {
        require(x.isFinite()) { "x must be finite" }
        require(y.isFinite()) { "y must be finite" }
        require(z.isFinite()) { "z must be finite" }
    }
}
