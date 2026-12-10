package com.sw.cyberscape.model

import com.sw.cyberscape.model.grid.DoubleGrid
import com.sw.cyberscape.model.grid.Point3DGrid
import com.sw.cyberscape.model.grid.RGBGrid
import com.sw.cyberscape.model.types.Point3D
import io.github.oshai.kotlinlogging.KotlinLogging
import java.io.File

private val logger = KotlinLogging.logger {}

/**
 * The landscape model: it generates the terrain geometry and its base colors.
 * Rendering, lighting and camera movement are handled by the view.
 **/
class World private constructor(
    private val terrain: Terrain,
) {
    var map: Point3DGrid = buildVertices(terrain.heightMap)
        private set

    var colors: RGBGrid = buildColors(terrain.heightMap)
        private set

    /**
     * Generates the next level of detail and refreshes the geometry and colors.
     **/
    fun generateNextLevel() {
        if (terrain.isComplete) return
        terrain.generateNextLevel()
        refresh()
    }

    fun saveTo(file: File) = terrain.data.writeToFile(file)

    val isComplete: Boolean get() = terrain.isComplete

    val levelsGenerated: Int get() = terrain.levelsGenerated

    val totalLevels: Int get() = terrain.totalLevels

    val steps: Int get() = terrain.heightMap.size

    private fun refresh() {
        val heightMap = terrain.heightMap
        map = buildVertices(heightMap)
        colors = buildColors(heightMap)
    }

    /**
     * Fills the world map with com.sw.cyberscape.model.types.Point3D instances at the
     * resolution of the currently generated level.
     **/
    private fun buildVertices(heightMap: DoubleGrid): Point3DGrid {
        logger.info { "Filling in vertices" }
        return Point3DGrid(heightMap.size) { a, b ->
            val x = a.toDouble() / (heightMap.size - 1)
            val z = b.toDouble() / (heightMap.size - 1)
            val altitude = terrain.data.exaggeration * heightMap.sampleAltitude(a, b, terrain.data.sea)

            Point3D(x, altitude, z)
        }
    }

    private fun buildColors(heightMap: DoubleGrid): RGBGrid {
        logger.info { "Filling in colors" }
        val colorSampler = ColorSampler(terrain.data)
        return RGBGrid(heightMap.size) { i, j ->
            val altitude = heightMap.sampleAltitude(i, j, terrain.data.sea)
            colorSampler.colorAt(altitude)
        }
    }

    companion object {
        /**
         * Creates a landscape with only its corners seeded, so a caller can drive the
         * remaining levels itself with [generateNextLevel].
         **/
        fun begun(data: LandscapeData): World = World(DiamondSquareFractalGrid(data))

        /**
         * Creates a complete landscape by generating every level in one pass.
         **/
        fun complete(data: LandscapeData): World =
            begun(data).apply {
                while (!isComplete) generateNextLevel()
            }

        /**
         * Creates a complete landscape from a saved file.
         **/
        fun fromFile(file: File): World = complete(file.readLandscapeData())
    }
}
