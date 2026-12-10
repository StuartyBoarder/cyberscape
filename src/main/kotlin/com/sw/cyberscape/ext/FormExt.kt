package com.sw.cyberscape.ext

import javafx.geometry.Insets
import javafx.scene.control.Dialog
import javafx.scene.control.Label
import javafx.scene.layout.GridPane

fun String.label() =
    Label(this).apply {
        styleClass.add("field-label")
    }

fun createGridPane(): GridPane =
    GridPane(10.0, 10.0).apply {
        padding = Insets(16.0)
    }

fun Dialog<*>.configureDialog(
    title: String,
    headerText: String,
) {
    this.title = title
    this.headerText = headerText
}
