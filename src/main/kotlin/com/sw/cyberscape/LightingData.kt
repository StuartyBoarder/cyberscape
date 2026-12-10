package com.sw.cyberscape

/**
 * The lighting parameters used to color a landscape.
 *
 * @param ambient  the ambient light level.
 * @param diffuse  the diffuse reflection coefficient.
 * @param strength the light strength.
 * @param hour     the hour of the day used to place the sun.
 **/
data class LightingData(
    val ambient: Double,
    val diffuse: Double,
    val strength: Double,
    val hour: Int,
)
