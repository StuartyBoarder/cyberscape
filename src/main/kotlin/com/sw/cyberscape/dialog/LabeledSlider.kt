package com.sw.cyberscape.dialog

import com.sw.cyberscape.ext.label
import com.sw.cyberscape.model.LandscapeDataField
import javafx.geometry.Pos
import javafx.scene.control.Label
import javafx.scene.control.Slider
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority

data class LabeledSlider(
    val slider: Slider,
    val row: HBox,
)

private fun LandscapeDataField.slider(defaultValue: Double): Slider =
    Slider(min, max, defaultValue).apply {
        maxWidth = Double.MAX_VALUE
    }

private fun LandscapeDataField.displayValueFor(slider: Slider) = String.format(this.type.format, slider.value)

internal fun LandscapeDataField.createLabeledSlider(defaultValue: Double): LabeledSlider {
    val slider = slider(defaultValue)

    val valueLabel =
        Label(displayValueFor(slider)).apply {
            styleClass.add("value-label")
            minWidth = 38.0
            alignment = Pos.CENTER_RIGHT
        }

    slider.valueProperty().addListener { _ ->
        valueLabel.text = displayValueFor(slider)
    }

    val row = HBox(8.0, fieldName.label(), slider, valueLabel)
    HBox.setHgrow(slider, Priority.ALWAYS)

    return LabeledSlider(slider, row)
}
