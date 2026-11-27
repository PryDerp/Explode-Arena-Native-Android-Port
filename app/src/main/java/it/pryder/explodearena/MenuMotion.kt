package it.pryder.explodearena

import kotlin.math.hypot
import kotlin.math.roundToInt

/** Recovered cubic geometry with provisional screen bindings/timing; small wick fallback. */
internal object MenuMotion {
    data class Point(val x: Float, val y: Float)
    data class Pose(val x: Int, val y: Int, val alpha: Int)
    private class Track(private val points: List<Point>, val duration: Float) {
        private val distances = FloatArray(points.size).also { d ->
            for (i in 1 until points.size) d[i] = d[i-1] + hypot(points[i].x-points[i-1].x, points[i].y-points[i-1].y)
        }
        fun sample(seconds: Float): Pose {
            val elapsed = ((seconds % duration) + duration) % duration
            val progress = elapsed / duration
            val distance = distances.last() * progress
            var i = 1
            while (i < points.lastIndex && distances[i] < distance) i++
            val a = points[i-1]; val b = points[i]
            val f = ((distance-distances[i-1])/(distances[i]-distances[i-1])).coerceIn(0f,1f)
            // Fade briefly at the end before the fuse loops back to its tip.
            val alpha = if (progress > .90f) ((1f-progress)/.10f*255f).roundToInt().coerceIn(0,255) else 255
            return Pose((a.x+(b.x-a.x)*f).roundToInt(), (a.y+(b.y-a.y)*f).roundToInt(), alpha)
        }
    }
    // Original cubic geometry, sampled by arc length (the ARM routine also advances by distance).
    // The original step per menu update has not yet been identified. Keep the v0.18 cycle time.
    private class CurveTrack(curves: List<OriginalMenuPaths.Cubic>, val duration: Float) {
        private val points = curves.flatMapIndexed { i, curve ->
            ((if (i == 0) 0 else 1)..64).map { curve.at(it/64.0) }
        }
        private val distance = DoubleArray(points.size).also { d ->
            for (i in 1 until points.size) d[i] = d[i-1] + hypot(points[i].x-points[i-1].x, points[i].y-points[i-1].y)
        }
        fun sample(seconds: Float): Pose {
            val elapsed = ((seconds % duration)+duration)%duration
            val target = elapsed/duration * distance.last()
            var i = distance.binarySearch(target)
            val alpha = if (elapsed/duration > .90f) ((1f-elapsed/duration)/.10f*255f).roundToInt().coerceIn(0,255) else 255
            if (i >= 0) return Pose(points[i].x.roundToInt(), points[i].y.roundToInt(), alpha)
            i = (-i-1).coerceIn(1,points.lastIndex)
            val a = points[i-1]; val b = points[i]
            val f = if (distance[i] == distance[i-1]) 0.0 else (target-distance[i-1])/(distance[i]-distance[i-1])
            return Pose((a.x+(b.x-a.x)*f).roundToInt(), (a.y+(b.y-a.y)*f).roundToInt(), alpha)
        }
    }
    // Path 0 is geometrically consistent with the large fuse. The binding to the
    // three specific screens is an inference, not a confirmed engine object mapping.
    // First six cubics follow the wick; the three remaining records travel below it.
    // Keep the full recovered path in OriginalMenuPaths, but do not light the bomb body.
    private val originalLarge = CurveTrack(OriginalMenuPaths.paths[0].take(6), 5.8f)
    // Preserve the small wick fallback from v0.18: no verified original small-wick binding yet.
    private val small = Track(listOf(Point(36f,12f), Point(32f,7f), Point(28f,4f),
        Point(24f,5f), Point(20f,8f), Point(16f,11f)), 2.1f)
    fun largeFuse(seconds: Float, bombX: Int, bombY: Int, @Suppress("UNUSED_PARAMETER") cropped: Boolean): Pose {
        // Cropped bomb uses the same full continuous path; screen clipping hides offscreen portions.
        val p = originalLarge.sample(seconds)
        return Pose(p.x+bombX+8, p.y+bombY+50, p.alpha)
    }
    fun smallFuse(seconds: Float, x: Int, y: Int): Pose {
        val p = small.sample(seconds)
        return Pose(p.x+x, p.y+y, p.alpha)
    }
    // Screen entrance uses the outward segment of recovered horizontal paths 1/2.
    // Association, direction, extent and 0.36 s duration are port design choices.
    const val TRANSITION_SECONDS = .36f
    fun transitionOffset(seconds: Float, direction: Int): Int {
        if (direction == 0 || seconds >= TRANSITION_SECONDS) return 0
        val curve = OriginalMenuPaths.paths[if (direction > 0) 1 else 2].first()
        val progress = (curve.at((seconds/TRANSITION_SECONDS).toDouble()).x / curve.p3.x).coerceIn(0.0,1.0)
        return ((1-progress)*176*direction.coerceIn(-1,1)).roundToInt()
    }
    // menu003 object 9: 01 00 00 01; menu004 object 5: 01 00 01 01.
    // menu003 object 10 has wait=1; objects 27/28 and menu004 sparks have wait=0.
    // Non-frame commands (including 0x87) are preserved in the dossier, not executed here.
    fun originalBombFrame(seconds: Float, modeScreen: Boolean = false): Int = frame(seconds, 2, if (modeScreen) 16f else 32f)
    fun originalSparkFrame(seconds: Float, wait: Int = 0): Int = frame(seconds, 8, 32f / (wait+1))
    fun frame(seconds: Float, frames: Int, fps: Float = 10f): Int =
        ((seconds.coerceAtLeast(0f)*fps).toInt() % frames.coerceAtLeast(1))
}
