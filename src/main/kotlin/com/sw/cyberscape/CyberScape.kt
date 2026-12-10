package com.sw.cyberscape

import com.sw.cyberscape.controls.CameraControls
import com.sw.cyberscape.controls.GenerationControls
import com.sw.cyberscape.ext.seed
import com.sw.cyberscape.model.World
import javafx.animation.AnimationTimer
import javafx.application.Application
import javafx.application.Platform
import javafx.geometry.Insets
import javafx.geometry.Orientation
import javafx.geometry.Pos
import javafx.scene.Node
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.Menu
import javafx.scene.control.MenuBar
import javafx.scene.control.MenuItem
import javafx.scene.control.Separator
import javafx.scene.control.SeparatorMenuItem
import javafx.scene.control.SplitMenuButton
import javafx.scene.control.TextField
import javafx.scene.control.TextFormatter
import javafx.scene.control.Tooltip
import javafx.scene.image.ImageView
import javafx.scene.input.KeyCombination
import javafx.scene.layout.BorderPane
import javafx.scene.layout.HBox
import javafx.scene.layout.Region
import javafx.scene.layout.StackPane
import javafx.scene.layout.VBox
import javafx.stage.Stage
import javafx.stage.Window
import kotlin.math.floor
import kotlin.random.Random

/**
 * The main JavaFX view: it builds the window, top ribbon and scene area, and
 * exposes operations that the [CyberScapeController] uses to keep the
 * display in sync with the model.
 **/
class CyberScape : Application() {
    // TODO can this be a val
    private lateinit var stage: Stage
    private val controller = CyberScapeController(this)

    private val menuBar =
        MenuBar(
            Menu("File").apply {
                items.addAll(
                    menuItem("Open Landscape...", Command.OPEN, "Shortcut+O"),
                    menuItem("Save Landscape...", Command.SAVE, "Shortcut+S"),
                    SeparatorMenuItem(),
                    menuItem("Settings...", Command.SETTINGS),
                    SeparatorMenuItem(),
                    menuItem("Exit", Command.EXIT, "Shortcut+Q"),
                )
            },
        )

    private val animateButton =
        imageButton("Animate Sun", "animate.png") {
            controller.handle(Command.ANIMATE_SUN)
        }

    private val seedField =
        TextField(Random.seed().toString()).apply {
            prefWidth = 120.0
            textFormatter =
                TextFormatter<String> { change ->
                    if (change.controlNewText.matches("\\d*".toRegex())) change else null
                }
        }

    private val ribbon =
        HBox(8.0).apply {
            styleClass.add("ribbon")
            alignment = Pos.CENTER_LEFT
            children.addAll(
                Label("Seed"),
                seedField,
                imageButton("Random", "shuffle.png") { seedField.text = Random.seed().toString() },
                Separator(Orientation.VERTICAL),
                splitButton(
                    "Create Landscape",
                    "create-landscape.png",
                    Command.CREATE,
                    "Create Custom...",
                    Command.CREATE_CUSTOM,
                ),
                splitButton(
                    "Color Terrain",
                    "color-landscape.png",
                    Command.COLOR,
                    "Color Custom...",
                    Command.COLOR_CUSTOM,
                ),
                animateButton,
                imageButton("Clear", "trash.png") { controller.handle(Command.CLEAR) },
            )
        }

    private val sceneArea =
        StackPane().apply {
            styleClass.add("scene-area")
        }

    val sceneView = SceneView()

    private val sunIndicator =
        SunIndicator().apply {
            isVisible = false
            setOnHourChanged { hour ->
                stopSunAnimation()
                sceneView.setSunHour(hour.toDouble())
            }
        }

    private val cameraControls =
        CameraControls(controller).apply {
            isVisible = false
        }

    private val generationControls =
        GenerationControls(controller).apply {
            isVisible = false
        }

    private var sunTimer: AnimationTimer? = null
    private var animationStartNanos = 0L

    override fun start(primaryStage: Stage) {
        stage = primaryStage

        val root =
            BorderPane().apply {
                top = VBox(menuBar, ribbon)
                center = buildView()
            }

        val scene = Scene(root, 1280.0, 900.0)
        scene.stylesheets.add(javaClass.getResource("app.css").toExternalForm())

        primaryStage.title = "CyberScape"
        primaryStage.minWidth = 1180.0
        primaryStage.minHeight = 860.0
        primaryStage.scene = scene
        primaryStage.setOnCloseRequest { controller.exit() }
        primaryStage.show()
    }

    private fun menuItem(
        text: String,
        command: Command,
        accelerator: String? = null,
    ) = MenuItem(text).apply {
        setOnAction { controller.handle(command) }
        accelerator?.let { this.accelerator = KeyCombination.keyCombination(it) }
    }

    private fun buildView(): Node {
        StackPane.setAlignment(sunIndicator, Pos.BOTTOM_RIGHT)
        StackPane.setMargin(sunIndicator, Insets(0.0, 16.0, 16.0, 0.0))
        StackPane.setAlignment(cameraControls, Pos.TOP_RIGHT)
        StackPane.setMargin(cameraControls, Insets(16.0, 16.0, 0.0, 0.0))
        StackPane.setAlignment(generationControls, Pos.TOP_LEFT)
        StackPane.setMargin(generationControls, Insets(16.0, 0.0, 0.0, 16.0))
        sceneArea.children.addAll(Region(), sunIndicator, cameraControls, generationControls)
        return sceneArea
    }

    private fun imageButton(
        tooltip: String,
        resource: String,
        action: Runnable,
    ): Button =
        Button().apply {
            graphic = icon(resource)
            styleClass.add("secondary-button")
            styleClass.add("icon-button")
            setOnAction { action.run() }
            this.tooltip = Tooltip(tooltip)
        }

    private fun splitButton(
        tooltip: String,
        resource: String,
        main: Command,
        menuText: String,
        menuAction: Command,
    ): SplitMenuButton =
        SplitMenuButton().apply {
            graphic = icon(resource)
            styleClass.add("primary-split-button")
            setOnAction { controller.handle(main) }
            items.add(menuItem(menuText, menuAction))
            this.tooltip = Tooltip(tooltip)
        }

    /**
     * Replaces whatever is currently shown in the scene area, keeping the
     * overlays on top.
     **/
    private fun replaceScene(node: Node) {
        sceneArea.children.setAll(node, sunIndicator, cameraControls, generationControls)
    }

    fun showScene(world: World) {
        stopSunAnimation()
        sceneView.updateTerrain(world)
        sunIndicator.isVisible = false
        cameraControls.isVisible = true
        generationControls.isVisible = !world.isComplete
        generationControls.setProgress(world.levelsGenerated, world.totalLevels)
        replaceScene(sceneView)
    }

    fun showWelcome() {
        stopSunAnimation()
        sunIndicator.isVisible = false
        cameraControls.isVisible = false
        generationControls.isVisible = false
        replaceScene(Region())
    }

    fun updateTerrain(world: World) {
        sceneView.updateTerrain(world)
        generationControls.setProgress(world.levelsGenerated, world.totalLevels)
        generationControls.isVisible = !world.isComplete
    }

    fun setPlayingGeneration(playing: Boolean) {
        generationControls.setPlaying(playing)
    }

    fun color(data: LightingData) {
        stopSunAnimation()
        sceneView.color(data)
        sunIndicator.setHour(data.hour)
        sunIndicator.isVisible = true
    }

    fun isColored(): Boolean = sceneView.colored

    /**
     * Starts or stops the animated advance of the sun across the sky.
     *
     * @param hoursPerSecond how many hours of the day pass each real second.
     **/
    fun toggleSunAnimation(hoursPerSecond: Double) {
        if (sunTimer != null) {
            stopSunAnimation()
            return
        }
        val animationStartHour = sunIndicator.getHour().toDouble()
        animationStartNanos = 0
        sunTimer =
            object : AnimationTimer() {
                override fun handle(now: Long) {
                    if (animationStartNanos == 0L) {
                        animationStartNanos = now
                        return
                    }
                    val seconds = (now - animationStartNanos) / 1_000_000_000.0
                    val hour = (animationStartHour + seconds * hoursPerSecond) % 24.0
                    sceneView.setSunHour(hour)
                    sunIndicator.setHour(floor(hour).toInt())
                }
            }.also { it.start() }
        setAnimateButtonRunning(true)
    }

    private fun stopSunAnimation() {
        val timer = sunTimer ?: return
        timer.stop()
        sunTimer = null
        setAnimateButtonRunning(false)
    }

    private fun setAnimateButtonRunning(running: Boolean) {
        animateButton.styleClass.setAll(
            if (running) "primary-button" else "secondary-button",
            "icon-button",
        )
        if (running) animateButton.styleClass.add("active")
        animateButton.tooltip.text = if (running) "Stop Sun" else "Animate Sun"
    }

    fun close() {
        stage.close()
        Platform.exit()
    }

    fun window(): Window = stage

    fun getCurrentSeed() =
        seedField.text.toLongOrNull() ?: run {
            val value = Random.seed()
            seedField.text = value.toString()
            value
        }

    fun icon(resource: String) =
        ImageView("/com/sw/cyberscape/$resource").apply {
            fitWidth = 24.0
            fitHeight = 24.0
            isPreserveRatio = true
        }
}
