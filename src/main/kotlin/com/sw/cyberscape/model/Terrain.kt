package com.sw.cyberscape.model

import com.sw.cyberscape.model.grid.DoubleGrid

/**
 * Interface that must be implemented by all classes describing a landscape.
 * Provides a standard blueprint for all Cyberscape terrain generation.
 *
 * @version 1.0
 * @author Stuart Williamson
 **/
interface Terrain {
    /** `true` once every level of detail has been generated. */
    val isComplete: Boolean

    /** The number of levels generated so far. */
    val levelsGenerated: Int

    /** The total number of levels in the generation sequence. */
    val totalLevels: Int

    /** The underlying architectural landscape payload dataset. */
    val data: LandscapeData

    /**
     * Generates the next level of detail. A freshly constructed terrain has only its
     * corners and must be stepped iteratively until [isComplete] is true.
     **/
    fun generateNextLevel()

    /**
     * Returns a heightmap at the resolution of the currently generated level.
     * For intermediate levels this contains only the points that have been generated
     * so far, sampled at the appropriate stride.
     */
    val heightMap: DoubleGrid
}
