package com.sw.cyberscape

/**
 * How the terrain wireframe is revealed while a new landscape generates.
 **/
enum class Generation(
    val label: String,
) {
    /**
     * Generate the whole landscape in one pass, with no animation.
     **/
    INSTANT("No animation"),

    /**
     * Show the terrain building itself, level by level, as soon as it starts.
     **/
    ANIMATED("Automated animation"),

    /**
     * Show the first level and advance only when the user steps through it.
     **/
    STEPPED("Stepped animation"),
}
