package com.sw.cyberscape.controls

import com.sw.cyberscape.Command
import com.sw.cyberscape.CyberScapeController
import javafx.scene.control.Button
import javafx.scene.control.Tooltip
import javafx.scene.layout.StackPane

internal open class BaseControls(
    private val controller: CyberScapeController,
) : StackPane() {
    protected fun createButton(
        text: String,
        command: Command,
        tooltipText: String,
    ): Button =
        Button(text).apply {
            styleClass.add("arrow-button")
            tooltip = Tooltip(tooltipText)
            prefWidth = 32.0
            prefHeight = 28.0
            minWidth = 32.0
            minHeight = 28.0
            setOnAction { controller.handle(command) }
        }
}
