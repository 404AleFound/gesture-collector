package dev.gc

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * Swift 侧调用: `MainViewControllerKt.MainViewController()`。
 * 装好 swizzle, 返回一个 ComposeUIViewController 承载 App()。
 */
fun MainViewController(): UIViewController {
    GestureCollector.install()
    val state =
        object : CollectorState {
            override val writtenCount: Long get() = GestureCollector.writtenCount
            override val filePath: String get() = GestureCollector.filePath
            override val currentPath: List<TouchPoint> get() = GestureCollector.currentPath
            override var currentTag: HandTag?
                get() = GestureCollector.currentTag
                set(value) { GestureCollector.currentTag = value }
            override var currentDirection: Direction?
                get() = GestureCollector.currentDirection
                set(value) { GestureCollector.currentDirection = value }
            override var sampleStep: Float
                get() = GestureCollector.sampleStep
                set(value) { GestureCollector.sampleStep = value }
            override val lastPredictionLabel: String? get() = GestureCollector.lastPredictionLabel
            override val lastPredictionConfidence: Float get() = GestureCollector.lastPredictionConfidence
            override val availableClassifiers: List<String> = Classifiers.all.map { it.name }
            override var activeClassifierName: String
                get() = GestureCollector.activeClassifier.name
                set(value) { GestureCollector.activeClassifier = Classifiers.byName(value) }
            override fun clearCurrent() { GestureCollector.clearCurrent() }
            override fun clearAll() { GestureCollector.clearAll() }
            override fun setUpdateListener(listener: () -> Unit) {
                GestureCollector.onUpdate = listener
            }
        }
    return ComposeUIViewController { App(state) }
}