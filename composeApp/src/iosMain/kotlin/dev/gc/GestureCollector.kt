package dev.gc

/**
 * 单例入口: 装 swizzle → SingleFingerDetector → SessionBuffer → ScrollWriter。
 * 同时向外暴露实时轨迹和落盘计数, 供 Compose UI 观察。
 */
object GestureCollector {
    private val writer = ScrollWriter()

    private var _writtenCount: Long = 0
    val writtenCount: Long get() = _writtenCount

    val filePath: String get() = writer.filePath

    private val _currentPath = ArrayDeque<TouchPoint>()
    val currentPath: List<TouchPoint> get() = _currentPath.toList()

    // 用户当前选择的手指 tag, null 表示未选择。UI 侧读写。
    var currentTag: HandTag? = null

    // 用户当前选择的方向, null 表示未选择。UI 侧读写。
    var currentDirection: Direction? = null

    // DOWN 时锁定的 tag / direction, 保证一次 SCROLL 会话中即使用户切了选择, 记录用的仍是会话开始那一刻的值。
    private var sessionTag: HandTag? = null
    private var sessionDirection: Direction? = null

    var onUpdate: () -> Unit = {}

    private val buffer =
        SessionBuffer { record ->
            // 没选够标签就丢弃, 不落盘 (也不会让 writtenCount 前进)。
            val tag = sessionTag ?: return@SessionBuffer
            val direction = sessionDirection ?: return@SessionBuffer
            writer.append(record, tag, direction)
        }

    private val detector =
        SingleFingerDetector { signal, ts, nx, ny ->
            val event = ScreenActionEvent(signal, ts, TouchPoint(nx, ny, ts))
            buffer.accept(event)
            when (signal) {
                GestureSignal.DOWN -> {
                    sessionTag = currentTag
                    sessionDirection = currentDirection
                    _currentPath.clear()
                    _currentPath.addLast(event.point)
                }
                GestureSignal.SCROLL -> _currentPath.addLast(event.point)
                GestureSignal.UP, GestureSignal.CANCEL -> {
                    _currentPath.clear()
                }
                else -> Unit
            }
            onUpdate()
        }

    private var installed = false

    fun install() {
        if (installed) return
        installed = true
        writer.onWrittenCountChanged = { c ->
            _writtenCount = c
            onUpdate()
        }
        UIApplicationSendEventSwizzle.install { snapshots ->
            detector.feedFrame(snapshots)
        }
    }
}