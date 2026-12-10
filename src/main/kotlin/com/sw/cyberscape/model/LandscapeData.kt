package com.sw.cyberscape.model

import com.sw.cyberscape.ext.validate
import com.sw.cyberscape.model.LandscapeData.Companion.serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText

@Serializable
data class LandscapeData(
    val lod: Int,
    val roughness: Double,
    val sea: Double,
    val snow: Double,
    val seed: Long,
    val exaggeration: Double,
) {
    init {
        lod validate LandscapeDataField.LOD
        roughness validate LandscapeDataField.ROUGHNESS
        sea validate LandscapeDataField.SEA_LEVEL
        snow validate LandscapeDataField.SNOW_LEVEL
        exaggeration validate LandscapeDataField.EXAGGERATION
    }
}

fun LandscapeData.writeToFile(file: File) = Json.encodeToString(serializer(), this).also { file.writeText(it) }

fun File.readLandscapeData(): LandscapeData = Json.decodeFromString(this.readText())
