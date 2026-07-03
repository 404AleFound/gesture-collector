@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package dev.gc

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.CFunction
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCClass
import kotlinx.cinterop.interpretObjCPointer
import kotlinx.cinterop.invoke
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.staticCFunction
import kotlinx.cinterop.useContents
import platform.Foundation.NSDate
import platform.Foundation.NSLock
import platform.Foundation.NSSelectorFromString
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIEvent
import platform.UIKit.UIEventTypeTouches
import platform.UIKit.UITouch
import platform.UIKit.UITouchPhase
import platform.UIKit.UIWindowLevelNormal
import platform.objc.class_getInstanceMethod
import platform.objc.method_getImplementation
import platform.objc.method_setImplementation
import platform.objc.objc_getClass

enum class TouchPhase { BEGAN, MOVED, ENDED, CANCELLED }

/**
 * @property pointerId 跨帧追踪同一手指 (UITouch 实例 hash)。
 * @property px,py window 内绝对 pt。
 * @property windowW,windowH window 尺寸 pt。
 * @property tsMs 整帧统一墙钟毫秒。
 */
data class RawTouchSnapshot(
    val pointerId: Long,
    val phase: TouchPhase,
    val px: Float,
    val py: Float,
    val windowW: Float,
    val windowH: Float,
    val tsMs: Long,
)

private typealias SendEventImp = CFunction<(COpaquePointer, COpaquePointer, COpaquePointer) -> Unit>

private val swizzleLock = NSLock()
private var swizzleListener: ((List<RawTouchSnapshot>) -> Unit)? = null
private var swizzleOrigImp: COpaquePointer? = null
private var swizzled = false

object UIApplicationSendEventSwizzle {
    fun install(callback: (List<RawTouchSnapshot>) -> Unit) {
        swizzleLock.lock()
        try {
            swizzleListener = callback
            if (swizzled) return
            val cls = objc_getClass("UIApplication") as? ObjCClass ?: return
            val method = class_getInstanceMethod(cls, NSSelectorFromString("sendEvent:")) ?: return
            swizzleOrigImp = method_getImplementation(method)
            method_setImplementation(method, hookedSendEvent.reinterpret())
            swizzled = true
        } finally {
            swizzleLock.unlock()
        }
    }

    fun uninstall() {
        swizzleLock.lock()
        swizzleListener = null
        swizzleLock.unlock()
    }
}

private val hookedSendEvent =
    staticCFunction { self: COpaquePointer, _cmd: COpaquePointer, event: COpaquePointer ->
        swizzleOrigImp?.reinterpret<SendEventImp>()?.invoke(self, _cmd, event)
        val l = swizzleListener ?: return@staticCFunction
        val uiEvent = interpretObjCPointer<UIEvent>(event.rawValue)
        if (uiEvent.type != UIEventTypeTouches) return@staticCFunction
        val snapshots = collectTouches(uiEvent)
        if (snapshots.isNotEmpty()) l(snapshots)
    }

private fun collectTouches(event: UIEvent): List<RawTouchSnapshot> {
    val touches = event.allTouches ?: return emptyList()
    val nowMs = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
    val snapshots = mutableListOf<RawTouchSnapshot>()
    for (any in touches) {
        val touch = any as? UITouch ?: continue
        val window = touch.window ?: continue
        if (window.windowLevel > UIWindowLevelNormal) continue
        val (w, h) = window.bounds.useContents { size.width to size.height }
        if (w <= 0.0 || h <= 0.0) continue
        val phase =
            when (touch.phase) {
                UITouchPhase.UITouchPhaseBegan -> TouchPhase.BEGAN
                UITouchPhase.UITouchPhaseMoved -> TouchPhase.MOVED
                UITouchPhase.UITouchPhaseEnded -> TouchPhase.ENDED
                UITouchPhase.UITouchPhaseCancelled -> TouchPhase.CANCELLED
                else -> continue
            }
        val (px, py) = touch.locationInView(window).useContents { x to y }
        snapshots +=
            RawTouchSnapshot(
                pointerId = touch.hash.toLong(),
                phase = phase,
                px = px.toFloat(),
                py = py.toFloat(),
                windowW = w.toFloat(),
                windowH = h.toFloat(),
                tsMs = nowMs,
            )
    }
    return snapshots
}