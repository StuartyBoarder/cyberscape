package com.sw.cyberscape.model.grid

import com.sw.cyberscape.model.types.Point3D

class Point3DGrid(
    val size: Int,
    init: (x: Int, y: Int) -> Point3D,
) {
    private val data: Array<Point3D> =
        Array(size * size) { index ->
            val x = index % size
            val y = index / size
            init(x, y)
        }

    operator fun get(
        x: Int,
        y: Int,
    ): Point3D {
        requireCoordinatesInBounds(x, y)
        return data[y * size + x]
    }

    operator fun set(
        x: Int,
        y: Int,
        value: Point3D,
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
