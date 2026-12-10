package com.sw.cyberscape

import com.sw.cyberscape.Settings.Companion.writeToFile
import com.sw.cyberscape.dialog.CreateLandscapeDialog
import com.sw.cyberscape.dialog.LightingDialog
import com.sw.cyberscape.dialog.SettingsDialog
import com.sw.cyberscape.model.LandscapeData
import com.sw.cyberscape.model.World
import io.github.oshai.kotlinlogging.KotlinLogging
import javafx.animation.AnimationTimer
import javafx.scene.control.Alert
import javafx.scene.control.ButtonType
import javafx.stage.FileChooser

private val logger = KotlinLogging.logger {}

/**
 * Mediates between the [World] model and the [CyberScape] view. It
 * handles user actions, runs the generation pipeline off the JavaFX
 * application thread and keeps the view's scene in sync.
 **/
class CyberScapeController(
    private val view: CyberScape,
) {
    private var world: World? = null
    private var settings: Settings = Settings.readSettings()
    private var playing = false
    private var buildTimer: AnimationTimer? = null
    private val fileChooser =
        FileChooser().also {
            it.extensionFilters.add(
                FileChooser.ExtensionFilter("Fractal landscape file", "*.landscape"),
            )
        }

    fun handle(command: Command) {
        when (command) {
            Command.OPEN -> open()
            Command.SAVE -> save()
            Command.SETTINGS -> showSettings()
            Command.EXIT -> exit()
            Command.CREATE -> createDefaults()
            Command.CREATE_CUSTOM -> createCustom()
            Command.COLOR -> colorDefaults()
            Command.COLOR_CUSTOM -> colorCustom()
            Command.CLEAR -> clear()
            Command.UP -> translate(Direction.UP)
            Command.DOWN -> translate(Direction.DOWN)
            Command.LEFT -> translate(Direction.LEFT)
            Command.RIGHT -> translate(Direction.RIGHT)
            Command.ZOOM_IN -> zoom(true)
            Command.ZOOM_OUT -> zoom(false)
            Command.ROTATE_LEFT -> rotate(Direction.LEFT)
            Command.ROTATE_RIGHT -> rotate(Direction.RIGHT)
            Command.ANIMATE_SUN -> animateSun()
            Command.GENERATE_PLAY_PAUSE -> toggleGeneration()
            Command.GENERATE_STEP -> stepGeneration()
        }
    }

    fun exit() {
        view.close()
    }

    private fun open() {
        val file = fileChooser.showOpenDialog(view.window()) ?: return
        stopBuild()

        logger.info { "Opening $file" }
        runCatching {
            val loaded = World.fromFile(file)
            world = loaded
            view.showScene(loaded)
        }.onFailure {
            logger.error(it) { "Error while loading landscape" }
            error("Could not open the landscape:\n" + it.message)
        }
    }

    private fun save() {
        val current = world
        if (current == null) {
            warn("There is nothing there to save!")
            return
        }
        val file = fileChooser.showSaveDialog(view.window()) ?: return
        logger.info { "Saving $file" }
        runCatching {
            current.saveTo(file)
        }.onFailure {
            logger.error(it) { "Error while saving landscape" }
            error("Could not save the landscape:\n" + it.message)
        }
    }

    private fun clear() {
        stopBuild()
        world = null
        playing = false
        view.setPlayingGeneration(false)
        view.showWelcome()
    }

    private fun createDefaults() {
        generate(defaultLandscape(view.getCurrentSeed()))
    }

    private fun createCustom() {
        CreateLandscapeDialog(
            view.window(),
            defaultLandscape(view.getCurrentSeed()),
        ).showAndWait().ifPresent { generate(it) }
    }

    private fun defaultLandscape(seed: Long): LandscapeData = settings.landscapeDefaults.toLandscapeData(seed)

    private fun warn(message: String) = alert(Alert.AlertType.WARNING, message)

    private fun error(message: String) = alert(Alert.AlertType.ERROR, message)

    private fun alert(
        alertType: Alert.AlertType,
        message: String,
    ) = Alert(alertType, message, ButtonType.OK).apply {
        initOwner(view.window())
        showAndWait()
    }

    private fun showSettings() {
        SettingsDialog(view.window(), settings).showAndWait().ifPresent {
            settings = it
            settings.writeToFile()
        }
    }

    private fun generate(data: LandscapeData) {
        stopBuild()
        logger.info { "Creating new landscape: data=$data" }
        view.sceneView.colored = false
        val animation = settings.generationAnimation
        val generated =
            if (animation == Generation.INSTANT) {
                World.complete(data)
            } else {
                World.begun(data).also { it.generateNextLevel() }
            }
        world = generated
        playing = animation == Generation.ANIMATED && !generated.isComplete
        view.showScene(generated)
        view.setPlayingGeneration(playing)
        if (playing) startBuildTimer(generated)
    }

    private fun startBuildTimer(world: World) {
        stopBuild()
        var lastStepNanos = 0L
        buildTimer =
            object : AnimationTimer() {
                override fun handle(now: Long) {
                    if (!playing) return
                    if (world.isComplete) {
                        stopBuild()
                        playing = false
                        view.setPlayingGeneration(false)
                        return
                    }
                    if (lastStepNanos == 0L) {
                        lastStepNanos = now
                        return
                    }
                    if ((now - lastStepNanos) / 1_000_000.0 < settings.generationStepMillis) return
                    lastStepNanos = now
                    world.generateNextLevel()
                    view.updateTerrain(world)
                }
            }.also { it.start() }
    }

    private fun toggleGeneration() {
        val world = world ?: return
        if (world.isComplete) return
        playing = !playing
        view.setPlayingGeneration(playing)
        if (playing) {
            startBuildTimer(world)
        } else {
            stopBuild()
        }
    }

    private fun stepGeneration() {
        val world = world ?: return
        if (world.isComplete) return
        stopBuild()
        playing = false
        view.setPlayingGeneration(false)
        world.generateNextLevel()
        view.updateTerrain(world)
    }

    private fun stopBuild() {
        val timer = buildTimer ?: return
        timer.stop()
        buildTimer = null
    }

    private fun colorDefaults() {
        if (world?.isComplete != true) {
            warn("There is nothing there to color!")
            return
        }
        view.color(settings.lightingDefaults.toLightingData())
    }

    private fun colorCustom() {
        if (world?.isComplete != true) {
            warn("There is nothing there to color!")
            return
        }
        LightingDialog(
            view.window(),
            settings.lightingDefaults.toLightingData(),
        ).showAndWait().ifPresent { view.color(it) }
    }

    private fun translate(direction: Direction) {
        if (world == null) {
            warn("There is nothing there to move about!")
            return
        }
        view.sceneView.pan(direction)
    }

    private fun zoom(zoomIn: Boolean) {
        if (world == null) {
            warn("There is nothing there to zoom on!")
            return
        }
        view.sceneView.zoom(zoomIn)
    }

    private fun rotate(direction: Direction) {
        if (world == null) {
            warn("There is nothing to rotate!")
            return
        }
        view.sceneView.orbit(direction)
    }

    private fun animateSun() {
        if (world?.isComplete != true || !view.isColored()) {
            warn("Color the terrain before animating the sun!")
            return
        }
        view.toggleSunAnimation(settings.sunHoursPerSecond)
    }
}
