package com.sw.cyberscape.model

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class DiamondSquareFractalGridTest {
    @ParameterizedTest(name = "LOD {0} generates a heightmap of size {1}")
    @CsvSource("1, 3", "2, 5", "3, 9", "4, 17", "5, 33")
    fun `generates a heightmap of size 2 to the power of lod plus one after full generation`(
        lod: Int,
        expectedSize: Int,
    ) {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(lod))

        // when
        while (!terrain.isComplete) {
            terrain.generateNextLevel()
        }

        // then
        terrain.heightMap.size shouldBe expectedSize
    }

    @Test
    fun `starts with corners only before any generation`() {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(3))

        // expect
        terrain.levelsGenerated shouldBe 0
        terrain.isComplete.shouldBeFalse()
        terrain.totalLevels shouldBe 3
        terrain.heightMap.size shouldBe 2
    }

    @Test
    fun `generates a heightmap incrementally until completion`() {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(3))

        // when
        terrain.generateNextLevel()

        // then
        terrain.heightMap.size shouldBe 3
        terrain.isComplete.shouldBeFalse()

        // when
        terrain.generateNextLevel()

        // then
        terrain.heightMap.size shouldBe 5
        terrain.isComplete.shouldBeFalse()

        // when
        terrain.generateNextLevel()

        // then
        terrain.heightMap.size shouldBe 9
        terrain.isComplete.shouldBeTrue()
    }

    @Test
    fun `tracks levels generated`() {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(3))

        // expect
        terrain.levelsGenerated shouldBe 0

        // when
        terrain.generateNextLevel()

        // then
        terrain.levelsGenerated shouldBe 1

        // when
        terrain.generateNextLevel()

        // then
        terrain.levelsGenerated shouldBe 2

        // when
        terrain.generateNextLevel()

        // then
        terrain.levelsGenerated shouldBe 3
        terrain.isComplete.shouldBeTrue()
    }

    @Test
    fun `does nothing after completion`() {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(2))
        while (!terrain.isComplete) {
            terrain.generateNextLevel()
        }
        val sizeBefore = terrain.heightMap.size
        val levelsGeneratedBefore = terrain.levelsGenerated

        // when
        terrain.generateNextLevel()
        terrain.generateNextLevel()

        // then
        terrain.heightMap.size shouldBe sizeBefore
        terrain.levelsGenerated shouldBe levelsGeneratedBefore
        terrain.isComplete.shouldBeTrue()
    }

    @Test
    fun `preserves seeded corner values throughout generation`() {
        // given
        val terrain = DiamondSquareFractalGrid(aLandscapeData(3))
        val corners =
            listOf(
                terrain.grid[0, 0],
                terrain.grid[0, 8],
                terrain.grid[8, 8],
                terrain.grid[8, 0],
            )

        // when
        while (!terrain.isComplete) {
            terrain.generateNextLevel()
        }

        // then
        terrain.grid[0, 0] shouldBe corners[0]
        terrain.grid[0, 8] shouldBe corners[1]
        terrain.grid[8, 8] shouldBe corners[2]
        terrain.grid[8, 0] shouldBe corners[3]
    }

    @Test
    fun `total levels equals lod for a power of two grid`() {
        // expect
        DiamondSquareFractalGrid(aLandscapeData(1)).totalLevels shouldBe 1
        DiamondSquareFractalGrid(aLandscapeData(2)).totalLevels shouldBe 2
        DiamondSquareFractalGrid(aLandscapeData(5)).totalLevels shouldBe 5
    }

    private fun aLandscapeData(lod: Int) = LandscapeData(lod, 0.5, 0.2, 0.8, 1L, 0.7)
}
