package dev.gc

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sqrt

/** Auto-generated feature extractor -- do not edit by hand.
 *  source: MLP.joblib
 *  features (11): length, disp_total_dx, disp_total_dy, disp_max_dx, disp_max_dy, convex_orientation, straightness, direction_change, position_begin_x, position_begin_y, velocity_peak_position
 *  Regenerate via the auto-algorithm-move skill.
 *  Must stay in lockstep with gesture-recognizer/gesture/feature.py.
 */
object FeatureExtractor {
    const val N_FEATURES: Int = 11

    val featureNames: List<String> = listOf(
        "length", "disp_total_dx", "disp_total_dy", "disp_max_dx", "disp_max_dy", "convex_orientation", "straightness", "direction_change", "position_begin_x", "position_begin_y", "velocity_peak_position"
    )

    fun extract(path: List<TouchPoint>): DoubleArray {
        val out = DoubleArray(N_FEATURES)
        if (path.size < 2) return out

        val n = path.size
        val first = path[0]
        val last = path[n - 1]
        var length = 0.0
        var xMin = first.x.toDouble(); var xMax = xMin
        var yMin = first.y.toDouble(); var yMax = yMin
        val vs = ArrayList<Double>(n - 1)
        for (i in 1 until n) {
            val prev = path[i - 1]
            val cur = path[i]
            val dx = (cur.x - prev.x).toDouble()
            val dy = (cur.y - prev.y).toDouble()
            val step = hypot(dx, dy)
            length += step
            val cx = cur.x.toDouble(); val cy = cur.y.toDouble()
            if (cx < xMin) xMin = cx else if (cx > xMax) xMax = cx
            if (cy < yMin) yMin = cy else if (cy > yMax) yMax = cy
            val dt = (cur.timestamp - prev.timestamp).toDouble()
            if (dt > 0.0) vs.add(step / dt)
        }
        val convexRaw = convexOrientation(path)
        val dirChange = directionChange(path)

        out[0] = length  // length
        out[1] = (last.x - first.x).toDouble()  // disp_total_dx
        out[2] = (last.y - first.y).toDouble()  // disp_total_dy
        out[3] = xMax - xMin  // disp_max_dx
        out[4] = yMax - yMin  // disp_max_dy
        out[5] = convexRaw.toDouble()  // convex_orientation
        out[6] = straightness(first, last, length)  // straightness
        out[7] = dirChange  // direction_change
        out[8] = first.x.toDouble()  // position_begin_x
        out[9] = first.y.toDouble()  // position_begin_y
        out[10] = velocityPeakPosition(vs)  // velocity_peak_position
        return out
    }

    private fun convexOrientation(path: List<TouchPoint>): Int {
        if (path.size < 3) return 0
        val s = path.first(); val e = path.last()
        val m = path[path.size / 2]
        val v1x = (s.x - m.x).toDouble(); val v1y = (s.y - m.y).toDouble()
        val v2x = (e.x - m.x).toDouble(); val v2y = (e.y - m.y).toDouble()
        val z = v2x * v1y - v2y * v1x
        if (abs(z) < 1e-6) return 0
        val dx = (e.x - s.x).toDouble(); val dy = (e.y - s.y).toDouble()
        val norm = if (abs(dy) >= abs(dx)) dy else dx
        if (norm == 0.0) return 0
        return sign(norm * z).toInt()
    }

    private fun directionChange(path: List<TouchPoint>): Double {
        if (path.size < 3) return 0.0
        val n = path.size
        val ax = (path[1].x - path[0].x).toDouble()
        val ay = (path[1].y - path[0].y).toDouble()
        val bx = (path[n - 1].x - path[n - 2].x).toDouble()
        val by = (path[n - 1].y - path[n - 2].y).toDouble()
        val na = hypot(ax, ay); val nb = hypot(bx, by)
        if (na < 1e-9 || nb < 1e-9) return 0.0
        val cos = max(-1.0, min(1.0, (ax * bx + ay * by) / (na * nb)))
        return acos(cos)
    }

    private fun straightness(first: TouchPoint, last: TouchPoint, length: Double): Double {
        if (length <= 1e-9) return 0.0
        return hypot((last.x - first.x).toDouble(), (last.y - first.y).toDouble()) / length
    }

    private fun velocityPeakPosition(vs: List<Double>): Double {
        if (vs.size < 2) return 0.0
        var peak = 0
        for (i in 1 until vs.size) if (vs[i] > vs[peak]) peak = i
        return peak.toDouble() / (vs.size - 1).toDouble()
    }

}
