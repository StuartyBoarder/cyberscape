package com.sw.cyberscape

import com.sw.cyberscape.model.LandscapeData
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.File

/**
 * The application-wide options the user can change from the menu.
 *
 * @param generationAnimation  how the terrain wireframe is revealed as a new
 *                             landscape generates.
 * @param exaggeration         how strongly the terrain's altitude is exaggerated.
 * @param sunHoursPerSecond    how many hours of the day pass each real second
 *                             while the sun animates.
 * @param generationStepMillis how long each level of the terrain takes to
 *                             generate, in milliseconds.
 * @param landscapeDefaults    the values a new landscape is created from.
 * @param lightingDefaults     the default lighting parameters.
 * **/
@Serializable
data class Settings(
    val generationAnimation: Generation,
    val sunHoursPerSecond: Double,
    val generationStepMillis: Int,
    val landscapeDefaults: LandscapeDefaults,
    val lightingDefaults: LightingDefaults,
) {
    /**
     * The parameters a newly created landscape starts from.
     *
     * @param lod       the number of levels of detail.
     * @param roughness how jagged the terrain is.
     * @param sea       the sea level.
     * @param snow      the snow line.
     **/
    @Serializable
    data class LandscapeDefaults(
        val lod: Int,
        val roughness: Double,
        val sea: Double,
        val snow: Double,
        val exaggeration: Double,
    ) {
        fun toLandscapeData(seed: Long): LandscapeData = LandscapeData(lod, roughness, sea, snow, seed, exaggeration)
    }

    // TODO maybe combine with LightingData
    @Serializable
    data class LightingDefaults(
        val ambient: Double,
        val diffuse: Double,
        val strength: Double,
        val hour: Int,
    ) {
        fun toLightingData(): LightingData = LightingData(ambient, diffuse, strength, hour)
    }

    companion object {
        private val SETTINGS_FILE = File("settings.json")
        private const val DEFAULT_SETTINGS_RESOURCE = "/com/sw/cyberscape/settings.json"

        fun Settings.writeToFile() = Json.encodeToString(serializer(), this).also { SETTINGS_FILE.writeText(it) }

        fun readSettings(): Settings =
            runCatching { Json.decodeFromString(serializer(), SETTINGS_FILE.readText()) }
                .getOrElse { defaults() }

        @OptIn(ExperimentalSerializationApi::class)
        fun loadDefaultSettings(): Settings =
            Settings::class.java
                .getResourceAsStream(DEFAULT_SETTINGS_RESOURCE)
                ?.use { Json.decodeFromStream(serializer(), it) }
                ?: error("Missing resource: $DEFAULT_SETTINGS_RESOURCE")

        private val DEFAULT: Settings by lazy { loadDefaultSettings() }

        fun defaults(): Settings = DEFAULT
    }
}
