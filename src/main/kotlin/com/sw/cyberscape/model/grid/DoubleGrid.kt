package com.sw.cyberscape.model.grid

class DoubleGrid(
    val size: Int,
) {
    var min = Double.POSITIVE_INFINITY
    var max = Double.NEGATIVE_INFINITY

    private val data = DoubleArray(size * size)

    operator fun get(
        x: Int,
        y: Int,
    ): Double {
        if (x !in 0 until size || y !in 0 until size) {
            throw IndexOutOfBoundsException("Coordinates ($x, $y) out of bounds for grid of size ${size}x$size")
        }
        return data[y * size + x]
    }

    operator fun set(
        x: Int,
        y: Int,
        value: Double,
    ) {
        if (x !in 0 until size || y !in 0 until size) {
            throw IndexOutOfBoundsException("Coordinates ($x, $y) out of bounds for grid of size ${size}x$size")
        }
        data[y * size + x] = value
        if (value < min) min = value
        if (value > max) max = value
    }
}
