package com.sw.cyberscape.controls

import com.sw.cyberscape.Command
import com.sw.cyberscape.CyberScapeController
import javafx.geometry.Pos
import javafx.scene.layout.GridPane

/**
 * A small overlay for the camera operations: orbit, move and zoom. It mirrors
 * the sun indicator, sitting in the top right of the world panel and invoking
 * the same commands as the ribbon once did.
 **/
internal class CameraControls(
    controller: CyberScapeController,
) : BaseControls(controller) {
    init {
        styleClass.add("overlay-controls")
        alignment = Pos.CENTER
        maxWidth = USE_PREF_SIZE
        maxHeight = USE_PREF_SIZE
        children +=
            GridPane(4.0, 4.0).apply {
                alignment = Pos.CENTER

                add(createButton("⟲", Command.ROTATE_LEFT, "Orbit left"), 0, 0)
                add(createButton("▲", Command.UP, "Move up"), 1, 0)
                add(createButton("⟳", Command.ROTATE_RIGHT, "Orbit right"), 2, 0)

                add(createButton("◀", Command.LEFT, "Move left"), 0, 1)
                add(createButton("▶", Command.RIGHT, "Move right"), 2, 1)

                add(createButton("+", Command.ZOOM_IN, "Zoom in"), 0, 2)
                add(createButton("▼", Command.DOWN, "Move down"), 1, 2)
                add(createButton("−", Command.ZOOM_OUT, "Zoom out"), 2, 2)
            }
    }
}
