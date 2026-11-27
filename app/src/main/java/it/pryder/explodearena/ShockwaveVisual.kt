package it.pryder.explodearena

/** Visual reconstruction of the missing shockwave rim. Not a damage radius. */
internal object ShockwaveVisual {
    data class Pose(val radius: Float, val alpha: Int)
    fun sample(age: Float, duration: Float): Pose? {
        if (duration <= 0f || age < 0f || age >= duration) return null
        val u = (age / duration).coerceIn(0f, 1f)
        val radius = kotlin.math.round(8f + 24f * u)
        val alpha = (255f * (1f - u * u)).toInt().coerceIn(0, 255)
        return Pose(radius, alpha)
    }
}
