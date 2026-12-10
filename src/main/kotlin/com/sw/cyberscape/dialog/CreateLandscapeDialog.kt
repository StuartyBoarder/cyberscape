package com.sw.cyberscape.dialog

import com.sw.cyberscape.ext.configureDialog
import com.sw.cyberscape.ext.createGridPane
import com.sw.cyberscape.ext.label
import com.sw.cyberscape.ext.seed
import com.sw.cyberscape.model.LandscapeData
import com.sw.cyberscape.model.LandscapeDataField
import javafx.scene.control.Button
import javafx.scene.control.ButtonBar
import javafx.scene.control.ButtonType
import javafx.scene.control.Dialog
import javafx.scene.control.TextField
import javafx.scene.control.TextFormatter
import javafx.scene.layout.HBox
import javafx.stage.Window
import kotlin.random.Random

/**
 * Modal dialog that collects the parameters used to generate a new landscape.
 **/
internal class CreateLandscapeDialog(
    owner: Window,
    defaults: LandscapeData,
) : Dialog<LandscapeData>() {
    private val seed =
        TextField().apply {
            maxWidth = Double.MAX_VALUE
            text = defaults.seed.toString()
            textFormatter =
                TextFormatter<String> { change ->
                    if (change.controlNewText.matches("\\d*".toRegex())) change else null
                }
        }

    private val createButtonType = ButtonType("Create", ButtonBar.ButtonData.OK_DONE)

    private val lod = LandscapeDataField.LOD.createLabeledSlider(defaults.lod.toDouble())
    private val roughness = LandscapeDataField.ROUGHNESS.createLabeledSlider(defaults.roughness)
    private val seaLevel = LandscapeDataField.SEA_LEVEL.createLabeledSlider(defaults.sea)
    private val snowLevel = LandscapeDataField.SNOW_LEVEL.createLabeledSlider(defaults.snow)
    private val exaggeration = LandscapeDataField.EXAGGERATION.createLabeledSlider(defaults.exaggeration)

    init {
        initOwner(owner)
        configureDialog("Create Landscape", "Choose the terrain and its parameters.")
        configureContent()
        configureButtons()
        configureResultConverter()
    }

    private fun configureContent() {
        val seedRow =
            HBox(
                8.0,
                "Seed".label(),
                seed,
                Button("Random").apply {
                    setOnAction { seed.text = Random.seed().toString() }
                },
            )

        val grid =
            createGridPane().apply {
                var row = 0
                addRow(row++, lod.row)
                addRow(row++, roughness.row)
                addRow(row++, seaLevel.row)
                addRow(row++, snowLevel.row)
                addRow(row++, exaggeration.row)
                addRow(row++, seedRow)
            }
        dialogPane.content = grid
    }

    private fun configureButtons() {
        dialogPane.buttonTypes.addAll(createButtonType, ButtonType.CANCEL)
    }

    private fun configureResultConverter() {
        setResultConverter { button ->
            if (button == createButtonType) {
                LandscapeData(
                    lod.slider.value.toInt(),
                    roughness.slider.value,
                    seaLevel.slider.value,
                    snowLevel.slider.value,
                    seedValue(),
                    exaggeration.slider.value,
                )
            } else {
                null
            }
        }
    }

    private fun seedValue(): Long = seed.text.toLongOrNull() ?: Random.seed()
}
