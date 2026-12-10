package com.sw.cyberscape.model.grid

import com.sw.cyberscape.model.types.RGB

class RGBGrid(
    val size: Int,
    init: (x: Int, y: Int) -> RGB,
) {
    // Allocates a non-nullable array and fills it instantly using the lambda
    private val data: Array<RGB> =
        Array(size * size) { index ->
            val x = index % size
            val y = index / size
            init(x, y)
        }

    operator fun get(
        x: Int,
        y: Int,
    ): RGB {
        requireCoordinatesInBounds(x, y)
        return data[y * size + x]
    }

    operator fun set(
        x: Int,
        y: Int,
        value: RGB,
    ) {
        requireCoordinatesInBounds(x, y)
        data[y * size + x] = value
    }

    private fun requireCoordinatesInBounds(
        x: Int,
        y: Int,
    ) {
        if (x !in 0 until size || y !in 0 until size) {
            throw IndexOutOfBoundsException("Coordinates ($x, $y) out of bounds for grid of size ${size}x$size")
        }
    }
}
