package com.sw.cyberscape.controls

import com.sw.cyberscape.Command
import com.sw.cyberscape.CyberScapeController
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.ProgressBar
import javafx.scene.control.Tooltip
import javafx.scene.layout.GridPane

/**
 * A small overlay for stepping through terrain generation: play/pause and a single step.
 * It sits in the top left of the world panel.
 **/
internal class GenerationControls(
    controller: CyberScapeController,
) : BaseControls(controller) {
    private val playPauseTooltip = Tooltip("Start generation")
    private val playPause: Button =
        createButton("▶", Command.GENERATE_PLAY_PAUSE, "Start generation").apply {
            tooltip = playPauseTooltip
        }

    private val progress: ProgressBar =
        ProgressBar(0.0).apply {
            prefWidth = 68.0
            maxWidth = Double.MAX_VALUE
        }

    init {
        styleClass.add("overlay-controls")
        alignment = Pos.CENTER
        maxWidth = USE_PREF_SIZE
        maxHeight = USE_PREF_SIZE

        children +=
            GridPane(4.0, 4.0).apply {
                alignment = Pos.CENTER

                add(playPause, 0, 0)
                add(createButton("⇥", Command.GENERATE_STEP, "Generate next level"), 1, 0)
                add(progress, 0, 1, 2, 1)
            }
    }

    fun setPlaying(playing: Boolean) {
        playPause.text = if (playing) "▮▮" else "▶"
        playPauseTooltip.text = if (playing) "Pause generation" else "Start generation"
    }

    fun setProgress(
        level: Int,
        total: Int,
    ) {
        progress.progress =
            when {
                total <= 0 -> 0.0
                else -> (level.toDouble() / total).coerceIn(0.0, 1.0)
            }
    }
}
