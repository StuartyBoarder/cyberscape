package com.sw.cyberscape.dialog

import com.sw.cyberscape.LightingData
import com.sw.cyberscape.ext.configureDialog
import com.sw.cyberscape.ext.createGridPane
import com.sw.cyberscape.model.LandscapeDataField
import javafx.scene.control.ButtonBar
import javafx.scene.control.ButtonType
import javafx.scene.control.Dialog
import javafx.stage.Window

/**
 * Modal dialog that collects the lighting parameters used to color a landscape.
 **/
internal class LightingDialog(
    owner: Window,
    defaults: LightingData,
) : Dialog<LightingData>() {
    private val colorButtonType = ButtonType("Color", ButtonBar.ButtonData.OK_DONE)

    private val ambient = LandscapeDataField.AMBIENT_LIGHT.createLabeledSlider(defaults.ambient)
    private val diffuse = LandscapeDataField.DIFFUSE_REFLECTION.createLabeledSlider(defaults.diffuse)
    private val strength = LandscapeDataField.LIGHT_STRENGTH.createLabeledSlider(defaults.strength)
    private val hour = LandscapeDataField.HOUR.createLabeledSlider(defaults.hour.toDouble())

    init {
        initOwner(owner)
        configureDialog("Color Terrain", "Set the lighting for the landscape.")
        configureContent()
        configureButtons()
        configureResultConverter()
    }

    private fun configureContent() {
        val grid =
            createGridPane().apply {
                var row = 0
                addRow(row++, ambient.row)
                addRow(row++, diffuse.row)
                addRow(row++, strength.row)
                addRow(row++, hour.row)
            }
        dialogPane.content = grid
    }

    private fun configureButtons() {
        dialogPane.buttonTypes.addAll(colorButtonType, ButtonType.CANCEL)
    }

    private fun configureResultConverter() {
        setResultConverter { button ->
            if (button == colorButtonType) {
                LightingData(
                    ambient.slider.value,
                    diffuse.slider.value,
                    strength.slider.value,
                    hour.slider.value.toInt(),
                )
            } else {
                null
            }
        }
    }
}
