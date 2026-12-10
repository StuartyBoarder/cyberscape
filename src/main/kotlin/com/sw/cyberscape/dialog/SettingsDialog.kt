package com.sw.cyberscape.dialog

import com.sw.cyberscape.Generation
import com.sw.cyberscape.Settings
import com.sw.cyberscape.ext.configureDialog
import com.sw.cyberscape.ext.createGridPane
import com.sw.cyberscape.ext.label
import com.sw.cyberscape.model.LandscapeDataField
import javafx.collections.FXCollections
import javafx.event.ActionEvent
import javafx.scene.control.Button
import javafx.scene.control.ButtonBar
import javafx.scene.control.ButtonType
import javafx.scene.control.ComboBox
import javafx.scene.control.Dialog
import javafx.scene.layout.HBox
import javafx.stage.Window
import javafx.util.StringConverter

/**
 * Modal dialog that collects the application-wide [com.sw.cyberscape.Settings].
 **/
internal class SettingsDialog(
    owner: Window,
    settings: Settings,
) : Dialog<Settings>() {
    private val animation =
        ComboBox(FXCollections.observableArrayList(Generation.entries)).apply {
            selectionModel.select(settings.generationAnimation)
            converter =
                object : StringConverter<Generation>() {
                    override fun toString(value: Generation): String = value.label

                    override fun fromString(value: String?): Generation? = null
                }
            maxWidth = Double.MAX_VALUE
        }
    private val saveButtonType = ButtonType("Save", ButtonBar.ButtonData.OK_DONE)
    private val resetButtonType = ButtonType("Reset", ButtonBar.ButtonData.OTHER)

    private val sunSpeed = LandscapeDataField.SUN_SPEED.createLabeledSlider(settings.sunHoursPerSecond)
    private val stepMillis =
        LandscapeDataField.STEP_MILLIS.createLabeledSlider(
            settings.generationStepMillis.toDouble(),
        )
    private val lod =
        LandscapeDataField.LOD.createLabeledSlider(
            settings.landscapeDefaults.lod.toDouble(),
        )
    private val roughness =
        LandscapeDataField.ROUGHNESS.createLabeledSlider(
            settings.landscapeDefaults.roughness,
        )
    private val seaLevel =
        LandscapeDataField.SEA_LEVEL.createLabeledSlider(
            settings.landscapeDefaults.sea,
        )
    private val snowLevel =
        LandscapeDataField.SNOW_LEVEL.createLabeledSlider(
            settings.landscapeDefaults.snow,
        )
    private val exaggeration =
        LandscapeDataField.EXAGGERATION.createLabeledSlider(
            settings.landscapeDefaults.exaggeration,
        )
    private val ambient =
        LandscapeDataField.AMBIENT_LIGHT.createLabeledSlider(settings.lightingDefaults.ambient)
    private val diffuse =
        LandscapeDataField.DIFFUSE_REFLECTION.createLabeledSlider(settings.lightingDefaults.diffuse)
    private val strength =
        LandscapeDataField.LIGHT_STRENGTH.createLabeledSlider(settings.lightingDefaults.strength)
    private val hour =
        LandscapeDataField.HOUR.createLabeledSlider(settings.lightingDefaults.hour.toDouble())

    init {
        initOwner(owner)
        configureDialog("Settings", "Set the application options.")
        configureContent()
        configureButtons()
        configureResultConverter()
    }

    private fun configureContent() {
        val generationRow = HBox(8.0, "Wireframe generation".label(), animation)
        val grid =
            createGridPane().apply {
                var row = 0
                addRow(row++, generationRow)
                addRow(row++, sunSpeed.row)
                addRow(row++, stepMillis.row)

                addRow(row++, "Landscape Default Settings".label())
                addRow(row++, lod.row)
                addRow(row++, roughness.row)
                addRow(row++, seaLevel.row)
                addRow(row++, snowLevel.row)
                addRow(row++, exaggeration.row)

                addRow(row++, "Lighting Default Settings".label())
                addRow(row++, ambient.row)
                addRow(row++, diffuse.row)
                addRow(row++, strength.row)
                addRow(row++, hour.row)
            }
        dialogPane.content = grid
    }

    private fun configureButtons() {
        dialogPane.buttonTypes.addAll(saveButtonType, resetButtonType, ButtonType.CANCEL)
        (dialogPane.lookupButton(resetButtonType) as Button).addEventFilter(ActionEvent.ACTION) { event ->
            apply(Settings.defaults())
            event.consume()
        }
    }

    private fun configureResultConverter() {
        setResultConverter { button -> if (button == saveButtonType) settings() else null }
    }

    private fun apply(settings: Settings) {
        animation.selectionModel.select(settings.generationAnimation)
        val landscape = settings.landscapeDefaults
        val lighting = settings.lightingDefaults
        sunSpeed.slider.value = settings.sunHoursPerSecond
        stepMillis.slider.value = settings.generationStepMillis.toDouble()
        lod.slider.value = landscape.lod.toDouble()
        roughness.slider.value = landscape.roughness
        seaLevel.slider.value = landscape.sea
        snowLevel.slider.value = landscape.snow
        exaggeration.slider.value = landscape.exaggeration
        ambient.slider.value = lighting.ambient
        diffuse.slider.value = lighting.diffuse
        strength.slider.value = lighting.strength
        hour.slider.value = lighting.hour.toDouble()
    }

    private fun settings(): Settings =
        Settings(
            animation.value,
            sunSpeed.slider.value,
            stepMillis.slider.value.toInt(),
            Settings.LandscapeDefaults(
                lod.slider.value.toInt(),
                roughness.slider.value,
                seaLevel.slider.value,
                snowLevel.slider.value,
                exaggeration.slider.value,
            ),
            Settings.LightingDefaults(
                ambient.slider.value,
                diffuse.slider.value,
                strength.slider.value,
                hour.slider.value.toInt(),
            ),
        )
}
