package com.sw.cyberscape.model

fun aLandscapeData(
    lod: Int = 5,
    roughness: Double = 0.5,
    sea: Double = 0.3,
    snow: Double = 0.8,
    seed: Long = 1L,
    exaggeration: Double = 0.7,
) = LandscapeData(lod, roughness, sea, snow, seed, exaggeration)
