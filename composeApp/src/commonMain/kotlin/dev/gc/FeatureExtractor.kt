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
 *  features (16): length, disp_total_dx, disp_total_dy, disp_max_dx, disp_max_dy, velocity_max, velocity_mean, velocity_std, curvature_rmse, curvature_max, curvature_mean, convex_orientation, position_begin_x, position_begin_y, position_end_x, position_end_y
 *  Regenerate via the auto-algorithm skill.
 *  Must stay in lockstep with gesture-recognizer/gesture/feature.py.
 */
object FeatureExtractor {
    const val N_FEATURES: Int = 16

    val featureNames: List<String> = listOf(
        "length", "disp_total_dx", "disp_total_dy", "disp_max_dx", "disp_max_dy", "velocity_max", "velocity_mean", "velocity_std", "curvature_rmse", "curvature_max", "curvature_mean", "convex_orientation", "position_begin_x", "position_begin_y", "position_end_x", "position_end_y"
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
        val durationMs = (last.timestamp - first.timestamp).toDouble()
        val convexRaw = convexOrientation(path)
        val curvStats = curvatureStats(path)

        out[0] = length  // length
        out[1] = (last.x - first.x).toDouble()  // disp_total_dx
        out[2] = (last.y - first.y).toDouble()  // disp_total_dy
        out[3] = xMax - xMin  // disp_max_dx
        out[4] = yMax - yMin  // disp_max_dy
        out[5] = if (vs.isEmpty()) 0.0 else vs.max()  // velocity_max
        out[6] = velocityMean(length, durationMs, vs)  // velocity_mean
        out[7] = velocityStd(length, durationMs, vs)  // velocity_std
        out[8] = curvStats[0]  // curvature_rmse
        out[9] = curvStats[1]  // curvature_max
        out[10] = curvStats[2]  // curvature_mean
        out[11] = convexRaw.toDouble()  // convex_orientation
        out[12] = first.x.toDouble()  // position_begin_x
        out[13] = first.y.toDouble()  // position_begin_y
        out[14] = last.x.toDouble()  // position_end_x
        out[15] = last.y.toDouble()  // position_end_y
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

    private fun velocityMean(length: Double, durationMs: Double, vs: List<Double>): Double {
        if (vs.isEmpty()) return 0.0
        return if (durationMs > 0.0) length / durationMs else vs.sum() / vs.size
    }

    private fun velocityStd(length: Double, durationMs: Double, vs: List<Double>): Double {
        if (vs.isEmpty()) return 0.0
        val mean = if (durationMs > 0.0) length / durationMs else vs.sum() / vs.size
        var s = 0.0
        for (v in vs) { val d = v - mean; s += d * d }
        return sqrt(s / vs.size)
    }

    /** Returns [rmse, k_max, k_mean] where curvature is measured on a
     *  degree-4 polynomial v(u) fit to the trace after rotating so its
     *  net displacement lies along +u. Mirrors gesture-recognizer
     *  gesture/feature.py: _rotate_to_principal_axis + _shape_stats.
     */
    private const val CURV_DEGREE = 4
    private const val CURV_MIN_FIT_SPAN = 0.05

    private fun curvatureStats(path: List<TouchPoint>): DoubleArray {
        if (path.size < CURV_DEGREE + 2) return DoubleArray(3)
        val n = path.size
        val u = DoubleArray(n)
        val v = DoubleArray(n)
        rotateToPrincipalAxis(path, u, v)
        var uMin = u[0]; var uMax = u[0]
        for (i in 1 until n) { if (u[i] < uMin) uMin = u[i]; if (u[i] > uMax) uMax = u[i] }
        val span = uMax - uMin
        if (span < CURV_MIN_FIT_SPAN) return DoubleArray(3)

        // numpy Polynomial.fit maps u -> x_norm = (2u - (uMax+uMin)) / span,
        // then fits coefficients in the normalized-window basis.
        val mid = 0.5 * (uMax + uMin)
        val scale = 2.0 / span
        val x = DoubleArray(n) { (u[it] - mid) * scale }
        val coeffs = polyfit(x, v, CURV_DEGREE)  // length degree+1

        // residuals for rmse
        var sse = 0.0
        for (i in 0 until n) {
            val yhat = evalPoly(coeffs, x[i])
            val d = v[i] - yhat
            sse += d * d
        }
        val rmse = sqrt(sse / n)

        // derivatives in normalized space; multiply by scale per order for the
        // chain rule d/du = scale * d/dx_norm.
        val d1Coeffs = derivCoeffs(coeffs, scale)
        val d2Coeffs = derivCoeffs(d1Coeffs, scale)
        // But d1Coeffs/d2Coeffs still evaluate against x_norm inputs, so
        // we keep evaluating at x[i] and skip re-scaling inside evalPoly.
        var kSum = 0.0; var kMax = 0.0
        for (i in 0 until n) {
            val fp = evalPoly(d1Coeffs, x[i])
            val fpp = evalPoly(d2Coeffs, x[i])
            val denom = 1.0 + fp * fp
            val k = abs(fpp / (denom * sqrt(denom)))
            if (k > kMax) kMax = k
            kSum += k
        }
        return doubleArrayOf(rmse, kMax, kSum / n)
    }

    private fun rotateToPrincipalAxis(
        path: List<TouchPoint>, u: DoubleArray, v: DoubleArray,
    ) {
        val n = path.size
        val x0 = path[0].x.toDouble()
        val y0 = path[0].y.toDouble()
        val dx = path[n - 1].x.toDouble() - x0
        val dy = path[n - 1].y.toDouble() - y0
        val theta = kotlin.math.atan2(dy, dx)
        val cosT = kotlin.math.cos(theta)
        val sinT = kotlin.math.sin(theta)
        for (i in 0 until n) {
            val xi = path[i].x.toDouble() - x0
            val yi = path[i].y.toDouble() - y0
            u[i] = cosT * xi + sinT * yi
            v[i] = -sinT * xi + cosT * yi
        }
    }

    /** Least-squares degree-d fit via normal equations on the Vandermonde
     *  of x (already normalized to [-1, 1]). Returns coefficients in
     *  ascending power order (c0 + c1*x + ... + cd*x^d). d is small (=4)
     *  so a straight Gauss elimination on a (d+1)x(d+1) system is fine. */
    private fun polyfit(x: DoubleArray, y: DoubleArray, degree: Int): DoubleArray {
        val d = degree + 1
        val n = x.size
        // Moments s[k] = sum(x^k) for k in 0..2d
        val s = DoubleArray(2 * d - 1)
        for (i in 0 until n) {
            var p = 1.0
            for (k in 0 until 2 * d - 1) { s[k] += p; p *= x[i] }
        }
        // b[k] = sum(y * x^k) for k in 0..d-1
        val b = DoubleArray(d)
        for (i in 0 until n) {
            var p = 1.0
            for (k in 0 until d) { b[k] += y[i] * p; p *= x[i] }
        }
        // Augmented matrix (d rows, d+1 cols) for Gauss elimination.
        val a = Array(d) { r -> DoubleArray(d + 1) { c -> if (c < d) s[r + c] else b[r] } }
        // Partial pivoting.
        for (col in 0 until d) {
            var piv = col
            var best = abs(a[col][col])
            for (r in col + 1 until d) {
                val v2 = abs(a[r][col])
                if (v2 > best) { best = v2; piv = r }
            }
            if (best < 1e-18) return DoubleArray(d)
            if (piv != col) { val tmp = a[col]; a[col] = a[piv]; a[piv] = tmp }
            val inv = 1.0 / a[col][col]
            for (r in col + 1 until d) {
                val f = a[r][col] * inv
                if (f == 0.0) continue
                for (c in col until d + 1) a[r][c] -= f * a[col][c]
            }
        }
        val out = DoubleArray(d)
        for (row in d - 1 downTo 0) {
            var sum = a[row][d]
            for (c in row + 1 until d) sum -= a[row][c] * out[c]
            out[row] = sum / a[row][row]
        }
        return out
    }

    private fun evalPoly(coeffs: DoubleArray, x: Double): Double {
        // Horner's method
        var r = 0.0
        for (i in coeffs.indices.reversed()) r = r * x + coeffs[i]
        return r
    }

    /** Derivative of a polynomial expressed in the normalized-x basis.
     *  scale = du/dx_norm's inverse chain-rule factor. Returned
     *  coefficients evaluate against x_norm (i.e. still in [-1, 1]). */
    private fun derivCoeffs(coeffs: DoubleArray, scale: Double): DoubleArray {
        if (coeffs.size <= 1) return DoubleArray(0)
        val out = DoubleArray(coeffs.size - 1)
        for (i in 1 until coeffs.size) out[i - 1] = coeffs[i] * i * scale
        return out
    }

}
