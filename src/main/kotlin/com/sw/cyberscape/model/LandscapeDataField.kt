package com.sw.cyberscape.model

enum class LandscapeDataField(
    val fieldName: String,
    val min: Double = 0.0,
    val max: Double = 1.0,
    val type: Type = Type.DOUBLE,
) {
    EXAGGERATION("exaggeration"),
    LOD("lod", 1.0, 10.0, Type.INTEGER),
    ROUGHNESS("roughness"),
    SEA_LEVEL("sea"),
    SNOW_LEVEL("snow"),

    AMBIENT_LIGHT("ambient"),
    DIFFUSE_REFLECTION("diffuse"),
    LIGHT_STRENGTH("strength"),
    HOUR("hour", max = 23.0, type = Type.INTEGER),

    SUN_SPEED("sunSpeed", max = 5.0),
    STEP_MILLIS("stepMillis", min = 50.0, max = 1500.0, Type.INTEGER),
}

enum class Type(
    val format: String,
) {
    INTEGER("%.0f"),
    DOUBLE("%.1f"),
}
