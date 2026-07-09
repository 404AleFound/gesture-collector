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

    /** 清空当前 jsonl 文件, 计数归零. */
    fun clearCurrent() = writer.clearCurrent()

    /** 删除 Documents 里所有 gestures-*.jsonl, 计数归零, 当前文件重建为空. */
    fun clearAll() = writer.clearAll()

    // 用户当前选择的手指 tag, null 表示未选择。UI 侧读写。
    var currentTag: HandTag? = null

    // 用户当前选择的方向, null 表示未选择。UI 侧读写。
    var currentDirection: Direction? = null

    // 采样步长(归一化坐标), 值越小采样越密。UI 侧读写。
    var sampleStep: Float
        get() = detector.scrollPushDistanceNorm
        set(value) { detector.scrollPushDistanceNorm = value }

    // 最近一次 SCROLL 会话结束后的推理结果, null 表示还没有过。UI 只读。
    var lastPredictionLabel: String? = null
        private set
    var lastPredictionConfidence: Float = 0f
        private set

    // 当前用于推理的分类器。UI 侧读写; 默认走 Classifiers.default (MLP)。
    var activeClassifier: GestureClassifier = Classifiers.default

    // DOWN 时锁定的 tag / direction, 保证一次 SCROLL 会话中即使用户切了选择, 记录用的仍是会话开始那一刻的值。
    private var sessionTag: HandTag? = null
    private var sessionDirection: Direction? = null

    var onUpdate: () -> Unit = {}

    private val buffer =
        SessionBuffer { record ->
            if (record.type == ScreenActionType.SCROLL && record.path.size >= 2) {
                val features = FeatureExtractor.extract(record.path)
                val (label, probs) = activeClassifier.predictWithProbs(features)
                lastPredictionLabel = label
                lastPredictionConfidence = (probs.maxOrNull() ?: 0.0).toFloat()
                onUpdate()
            }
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