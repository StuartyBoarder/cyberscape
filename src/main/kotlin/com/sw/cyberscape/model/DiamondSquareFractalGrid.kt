package com.sw.cyberscape.model

import com.sw.cyberscape.model.grid.DoubleGrid
import java.util.Random

/**
 * Heightmap generator using the diamond square algorithm.
 *
 * @version 1.0
 * @author Stuart Williamson
 **/
class DiamondSquareFractalGrid(
    override val data: LandscapeData,
) : Terrain {
    /**
     * The number of grid steps across the terrain. The terrain is square, so
     * this is both its width and its depth.
     **/
    private val steps: Int = 1 shl data.lod

    /**
     * The height values of the terrain.
     **/
    internal val grid: DoubleGrid = DoubleGrid(steps + 1)

    /**
     * Used to generate the random perbutatuion in the diamond square algorithm
     **/
    private val random: Random = Random(data.seed)

    override var levelsGenerated: Int = 0
        private set

    override val totalLevels: Int = Integer.numberOfTrailingZeros(steps)

    private var halfSide: Int = steps

    private var rough: Double = data.roughness

    init {
        // Anchor the 4 structural corner heights
        grid[0, 0] = nextRandom()
        grid[0, steps] = nextRandom()
        grid[steps, steps] = nextRandom()
        grid[steps, 0] = nextRandom()
    }

    override fun generateNextLevel() {
        if (isComplete) return

        // The diamond and square steps for the next level of detail.
        val stride = halfSide
        halfSide /= 2

        // 1. Diamond step
        for (centerY in halfSide until steps step stride) {
            for (centerX in halfSide until steps step stride) {
                diamond(centerX, centerY, halfSide, rough)
            }
        }

        // 2. Square step
        for (y in 0..steps step halfSide) {
            // If the row lands on a stride boundary, start on a half-step column to create the checkerboard offset
            val isStrideRow = (y % stride == 0)
            val startX = if (isStrideRow) halfSide else 0
            for (x in startX..steps step stride) {
                square(x, y, halfSide, rough)
            }
        }

        // 3. Update state variables
        rough *= data.roughness
        levelsGenerated++
    }

    override val isComplete: Boolean
        get() = levelsGenerated == totalLevels

    /**
     * Performs the diamond step of the diamond square algorithm, calculates a random
     * new height for the centre of the square (the point (x,y)).
     * Example: In a 3 x 3 terrain grid X _ X (The points X are known)
     *                                  _ ? _ (The points _ are not known)
     *                                  X _ X (The point ? is the point (x,y))
     * The point marked ? is calculated.
     * @param x an <CODE>int</CODE> which is the x co-ordinate of the square centre
     * in the terrain grid.
     * @param y an <CODE>int</CODE> which is the y co-ordinate of the square centre
     * in the terrain grid.
     * @param halfSide an <CODE>int</CODE> which is half the length of the side of the square.
     * @param scale a <CODE>double</CODE> which is the scaled down roughness coefficient.
     **/
    private fun diamond(
        x: Int,
        y: Int,
        halfSide: Int,
        scale: Double,
    ) {
        val avg =
            (
                grid[x + halfSide, y + halfSide] +
                    grid[x + halfSide, y - halfSide] +
                    grid[x - halfSide, y + halfSide] +
                    grid[x - halfSide, y - halfSide]
            ) * 0.25
        grid[x, y] = avg + nextRandom() * scale
    }

    /**
     * Performs the square step of the diamond square algorithm, calculates a random
     * new height for the centre of the diamond (the point (x,y)).
     * Example: In a 3 x 3 section of the terrain grid
     *                                  _ X _ (The points X are known)
     *                                  X ? X (The points _ are not known)
     *                                  _ X _ (The point ? is the point (x,y))
     * The point marked ? is calculated.
     * @param x an <CODE>int</CODE> which is the x co-ordinate of the diamond centre
     * in the terrain grid.
     * @param y an <CODE>int</CODE> which is the y co-ordinate of the diamond centre
     * in the terrain grid.
     * @param halfSide an <CODE>int</CODE> which is half the length of the side of the diamond.
     * @param scale a <CODE>double</CODE> which is the scaled down roughness coefficient.
     **/
    private fun square(
        x: Int,
        y: Int,
        halfSide: Int,
        scale: Double,
    ) {
        var sum = 0.0
        var count = 0

        // Look at the 4 cardinal directions (Left, Right, Up, Down)
        if (x - halfSide >= 0) {
            sum += grid[x - halfSide, y]
            count++
        }
        if (x + halfSide <= steps) {
            sum += grid[x + halfSide, y]
            count++
        }
        if (y - halfSide >= 0) {
            sum += grid[x, y - halfSide]
            count++
        }
        if (y + halfSide <= steps) {
            sum += grid[x, y + halfSide]
            count++
        }

        val avg = sum / count
        grid[x, y] = avg + nextRandom() * scale
    }

    private fun nextRandom(): Double = random.nextDouble(-1.0, 1.0)

    override val heightMap: DoubleGrid
        get() {
            val subdivision = 1 shl levelsGenerated
            val stride = steps / subdivision
            val outSize = (steps / stride) + 1
            val coarse = DoubleGrid(outSize)

            for (y in 0 until outSize) {
                for (x in 0 until outSize) {
                    coarse[x, y] = grid[x * stride, y * stride]
                }
            }

            return coarse
        }
}
