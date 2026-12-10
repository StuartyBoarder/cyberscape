package com.sw.cyberscape.model.types

data class RGB(
    val r: Double,
    val g: Double,
    val b: Double,
) {
    /**
     * Linearly interpolates (lerps) between this color and another color.
     * @param fraction must be between 0.0 (returns 'this') and 1.0 (returns 'other')
     */
    fun mix(
        other: RGB,
        fraction: Double,
    ): RGB {
        val f = fraction.coerceIn(0.0, 1.0)
        return RGB(
            r = this.r + (other.r - this.r) * f,
            g = this.g + (other.g - this.g) * f,
            b = this.b + (other.b - this.b) * f,
        )
    }

    /**
     * Packed as opaque ARGB, one byte per channel.
     */
    fun toArgb(): Int {
        val a = OPAQUE shl 24
        val r = r.channel() shl 16
        val g = g.channel() shl 8
        val b = b.channel()
        return a or r or g or b
    }

    /**
     * Scales a channel in 0.0..1.0 to 0..255. The bias is added before
     * truncating so that the result rounds, and the value is indeterminate
     * outside the unit range, so it is clamped afterwards.
     */
    private fun Double.channel(): Int = (this * CHANNEL_BIAS).toInt().coerceIn(0, CHANNEL_MAX)

    private companion object {
        const val CHANNEL_MAX = 255

        /** Alpha is always fully opaque. */
        const val OPAQUE = 0xff

        /** One past the highest channel value, so truncation rounds instead of floors. */
        const val CHANNEL_BIAS = CHANNEL_MAX + 0.5
    }
}
