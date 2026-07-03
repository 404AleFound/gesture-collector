package dev.gc

enum class GestureSignal {
    UNKNOWN,
    DOWN,
    UP,
    CANCEL,
    CLICK,
    DOUBLE_CLICK,
    LONG_CLICK,
    SCROLL,
    PINCH_IN,
    PINCH_OUT,
}

data class TouchPoint(
    val x: Float, // normalized [0, 1]
    val y: Float, // normalized [0, 1]
    val timestamp: Long, // wall clock ms
)

data class ScreenActionEvent(
    val type: GestureSignal,
    val timestamp: Long,
    val point: TouchPoint,
)

enum class ScreenActionType {
    UNKNOWN,
    CLICK,
    DOUBLE_CLICK,
    LONG_CLICK,
    SCROLL,
    PINCH_IN,
    PINCH_OUT,
}

enum class HandTag(val label: String) {
    LEFT_THUMB("左手拇指"),
    LEFT_INDEX("左手食指"),
    RIGHT_THUMB("右手拇指"),
    RIGHT_INDEX("右手食指"),
}

enum class Direction(val label: String, val jsonValue: String) {
    UP("向上", "up"),
    DOWN("向下", "down"),
    LEFT("向左", "left"),
    RIGHT("向右", "right"),
}

data class ScreenActionRecord(
    val type: ScreenActionType,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val path: List<TouchPoint>,
)