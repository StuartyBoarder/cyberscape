package com.sw.cyberscape

import com.sw.cyberscape.model.World
import com.sw.cyberscape.model.aLandscapeData
import com.sw.cyberscape.model.grid.Point3DGrid
import com.sw.cyberscape.model.grid.RGBGrid
import com.sw.cyberscape.model.types.Point3D
import com.sw.cyberscape.model.types.RGB
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File

class WorldTest {
    @Test
    fun `a begun landscape is still generating`() {
        // when
        val world = aBegunWorld()

        // then
        world.isComplete.shouldBeFalse()
        world.levelsGenerated shouldBe 0
        world.levelsGenerated shouldBeLessThan world.totalLevels
    }

    @Test
    fun `a begun landscape starts at the coarsest resolution`() {
        // when
        val world = aBegunWorld()

        // then
        world.steps shouldBe 2
        world.map.size shouldBe 2
        world.colors.size shouldBe 2
    }

    @Test
    @Timeout(5)
    fun `stepping to completion matches generating in one pass`() {
        // given
        val landscapeData = aLandscapeData()

        // when
        val stepped = World.begun(landscapeData)
        while (!stepped.isComplete) {
            stepped.generateNextLevel()
        }
        val oneShot = World.complete(landscapeData)

        // then
        stepped.map.size shouldBe oneShot.map.size
        stepped.map.points() shouldContainExactly oneShot.map.points()
        stepped.colors.points() shouldContainExactly oneShot.colors.points()
    }

    @Test
    fun `a step increases the map size`() {
        // given
        val world = aBegunWorld()
        val initialSize = world.map.size

        // when
        world.generateNextLevel()

        // then
        world.map.size shouldBeGreaterThan initialSize
    }

    @Test
    @Timeout(5)
    fun `counts one generated level per step`() {
        // given
        val world = aBegunWorld()
        world.levelsGenerated shouldBe 0

        // when
        val levelsAfterEachStep = mutableListOf<Int>()
        while (!world.isComplete) {
            world.generateNextLevel()
            levelsAfterEachStep += world.levelsGenerated
        }

        // then
        levelsAfterEachStep shouldContainExactly (1..world.totalLevels).toList()
        world.levelsGenerated shouldBe world.totalLevels
    }

    @Test
    fun `a complete landscape is fully generated`() {
        // when
        val world = aCompletedWorld()

        // then
        world.isComplete.shouldBeTrue()
        world.levelsGenerated shouldBe world.totalLevels
    }

    @Test
    fun `a complete landscape fills colors`() {
        // when
        val world = aCompletedWorld()

        // then
        world.colors.size shouldBe world.map.size
    }

    @Test
    @Timeout(5)
    fun `stepping to completion fills colors`() {
        // given
        val world = aBegunWorld()

        // when
        while (!world.isComplete) {
            world.generateNextLevel()
        }

        // then
        world.colors.size shouldBe world.map.size
    }

    @Test
    fun `ignores steps after completion`() {
        // given
        val world = aCompletedWorld()
        val points = world.map.points()
        val colors = world.colors.points()
        val levelsGenerated = world.levelsGenerated

        // when
        world.generateNextLevel()

        // then
        world.isComplete.shouldBeTrue()
        world.levelsGenerated shouldBe levelsGenerated
        world.map.points() shouldContainExactly points
        world.colors.points() shouldContainExactly colors
    }

    @Test
    fun `a saved landscape reloads identically`(
        @TempDir tempDir: File,
    ) {
        // given
        val world = aCompletedWorld()
        val file = File(tempDir, "landscape.json")
        world.saveTo(file)

        // when
        val reloaded = World.fromFile(file)

        // then
        reloaded.isComplete.shouldBeTrue()
        reloaded.totalLevels shouldBe world.totalLevels
        reloaded.map.points() shouldContainExactly world.map.points()
        reloaded.colors.points() shouldContainExactly world.colors.points()
    }

    @Test
    @Timeout(5)
    fun `steps tracks the grid size`() {
        // given
        val world = aBegunWorld()

        // expect
        world.steps shouldBe 2

        // when
        world.generateNextLevel()

        // then
        world.steps shouldBe 3

        // when
        while (!world.isComplete) {
            world.generateNextLevel()
        }

        // then
        world.steps shouldBe 33
    }

    private fun aBegunWorld(): World = World.begun(aLandscapeData())

    private fun aCompletedWorld(): World = World.complete(aLandscapeData())

    private fun Point3DGrid.points(): List<Point3D> =
        (0 until size).flatMap { y ->
            (0 until size).map { x -> this@points[x, y] }
        }

    private fun RGBGrid.points(): List<RGB> =
        (0 until size).flatMap { y ->
            (0 until size).map { x -> this@points[x, y] }
        }
}
