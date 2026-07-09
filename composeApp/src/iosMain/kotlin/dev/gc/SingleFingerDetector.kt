package dev.gc

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time
import kotlin.math.hypot

/**
 * 单指手势状态机：追主指 (首根 Began) 到 Ended/Cancelled。
 *
 * 输出 CLICK / DOUBLE_CLICK / LONG_CLICK / SCROLL / DOWN / UP。
 * Cancelled 静默 reset，不 emit CANCEL。
 * 与 kntr iOS 现有 SingleFingerDetector 对齐；本项目只关心 SCROLL，但保留完整识别逻辑以便对照。
 */
class SingleFingerDetector(
    private val onSignal: (signal: GestureSignal, ts: Long, nx: Float, ny: Float) -> Unit,
) {
    // 采样步长(归一化坐标, 一次 SCROLL 至少要移动这么远才 emit 下一点)。UI 侧可改。
    var scrollPushDistanceNorm: Float = DEFAULT_SCROLL_PUSH_DISTANCE_NORM

    private var primaryPointerId: Long = 0L
    private var lastSeenPrimaryTs: Long = 0L

    private var downPx: Float = 0f
    private var downPy: Float = 0f

    private var lastScrollPushNx: Float = 0f
    private var lastScrollPushNy: Float = 0f

    private var lastKnownPx: Float = 0f
    private var lastKnownPy: Float = 0f
    private var moved: Boolean = false
    private var longClickFired: Boolean = false
    private var pendingLongClickToken: Int = 0
    private var pendingClickToken: Int = 0
    private var lastUpTimeMs: Long = 0
    private var lastUpPx: Float = 0f
    private var lastUpPy: Float = 0f

    fun dispose() {
        pendingLongClickToken++
        pendingClickToken++
    }

    fun feedFrame(snapshots: List<RawTouchSnapshot>) {
        if (snapshots.isEmpty()) return
        if (primaryPointerId == 0L) {
            val firstBegan = snapshots.firstOrNull { it.phase == TouchPhase.BEGAN } ?: return
            primaryPointerId = firstBegan.pointerId
            lastSeenPrimaryTs = firstBegan.tsMs
            onBegan(firstBegan)
            return
        }
        val tracked = snapshots.firstOrNull { it.pointerId == primaryPointerId }
        if (tracked == null) {
            if (snapshots[0].tsMs - lastSeenPrimaryTs > PRIMARY_LOST_TIMEOUT_MS) {
                pendingLongClickToken++
                pendingClickToken++
                primaryPointerId = 0L
                lastUpTimeMs = 0
            }
            return
        }
        lastSeenPrimaryTs = tracked.tsMs
        when (tracked.phase) {
            TouchPhase.BEGAN -> onBegan(tracked)
            TouchPhase.MOVED -> onChanged(tracked)
            TouchPhase.ENDED -> { onEnded(tracked); primaryPointerId = 0L }
            TouchPhase.CANCELLED -> { onCancelled(); primaryPointerId = 0L }
        }
    }

    private fun onBegan(s: RawTouchSnapshot) {
        downPx = s.px
        downPy = s.py
        val (nxDown, nyDown) = normalize(s)
        lastScrollPushNx = nxDown
        lastScrollPushNy = nyDown
        lastKnownPx = s.px
        lastKnownPy = s.py
        moved = false
        longClickFired = false
        emit(GestureSignal.DOWN, s)
        val token = ++pendingLongClickToken
        scheduleOnMain(LONG_PRESS_TIMEOUT_MS) {
            if (token == pendingLongClickToken && !moved && !longClickFired) {
                longClickFired = true
                emit(GestureSignal.LONG_CLICK, s.copy(tsMs = nowMs()))
            }
        }
    }

    private fun onChanged(s: RawTouchSnapshot) {
        if (longClickFired) return
        lastKnownPx = s.px
        lastKnownPy = s.py
        val (nx, ny) = normalize(s)
        val ddx = nx - lastScrollPushNx
        val ddy = ny - lastScrollPushNy
        val threshold = scrollPushDistanceNorm * scrollPushDistanceNorm
        if (ddx * ddx + ddy * ddy >= threshold) {
            moved = true
            pendingLongClickToken++
            emit(GestureSignal.SCROLL, s)
            lastScrollPushNx = nx
            lastScrollPushNy = ny
        } else if (!moved) {
            val totalDx = s.px - downPx
            val totalDy = s.py - downPy
            if (hypot(totalDx, totalDy) >= TAP_SLOP_PT) {
                moved = true
                pendingLongClickToken++
            }
        }
    }

    private fun onEnded(s: RawTouchSnapshot) {
        pendingLongClickToken++
        val endSnapshot = s.copy(px = lastKnownPx, py = lastKnownPy)
        emit(GestureSignal.UP, endSnapshot)
        if (moved || longClickFired) { lastUpTimeMs = 0; return }
        val sinceLastUp = s.tsMs - lastUpTimeMs
        val distFromLastUp = hypot(endSnapshot.px - lastUpPx, endSnapshot.py - lastUpPy)
        if (lastUpTimeMs > 0 &&
            sinceLastUp in DOUBLE_TAP_MIN_TIME_MS..DOUBLE_TAP_TIMEOUT_MS &&
            distFromLastUp <= DOUBLE_TAP_SLOP_PT
        ) {
            pendingClickToken++
            lastUpTimeMs = 0
            emit(GestureSignal.DOUBLE_CLICK, endSnapshot)
            return
        }
        lastUpTimeMs = s.tsMs
        lastUpPx = endSnapshot.px
        lastUpPy = endSnapshot.py
        val token = ++pendingClickToken
        scheduleOnMain(DOUBLE_TAP_TIMEOUT_MS) {
            if (token == pendingClickToken) {
                emit(GestureSignal.CLICK, endSnapshot.copy(tsMs = nowMs()))
                lastUpTimeMs = 0
            }
        }
    }

    private fun onCancelled() {
        pendingLongClickToken++
        pendingClickToken++
        lastUpTimeMs = 0
    }

    private fun emit(signal: GestureSignal, s: RawTouchSnapshot) {
        val (nx, ny) = normalize(s)
        onSignal(signal, s.tsMs, nx, ny)
    }

    private fun normalize(s: RawTouchSnapshot): Pair<Float, Float> {
        val nx = if (s.windowW > 0f) s.px / s.windowW else 0f
        val ny = if (s.windowH > 0f) s.py / s.windowH else 0f
        return nx to ny
    }

    private companion object {
        const val LONG_PRESS_TIMEOUT_MS: Long = 500
        const val DOUBLE_TAP_TIMEOUT_MS: Long = 300
        const val DOUBLE_TAP_MIN_TIME_MS: Long = 40
        const val DEFAULT_SCROLL_PUSH_DISTANCE_NORM: Float = 0.020f
        const val TAP_SLOP_PT: Float = 12f
        const val DOUBLE_TAP_SLOP_PT: Float = 20f
        const val PRIMARY_LOST_TIMEOUT_MS: Long = 5000L
    }
}

internal fun nowMs(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

private inline fun scheduleOnMain(delayMs: Long, crossinline action: () -> Unit) {
    val nanos = delayMs * 1_000_000L
    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, nanos),
        dispatch_get_main_queue(),
    ) { action() }
}
