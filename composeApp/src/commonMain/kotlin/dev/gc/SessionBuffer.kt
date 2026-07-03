package dev.gc

private fun toActionType(signal: GestureSignal): ScreenActionType =
    when (signal) {
        GestureSignal.CLICK -> ScreenActionType.CLICK
        GestureSignal.DOUBLE_CLICK -> ScreenActionType.DOUBLE_CLICK
        GestureSignal.LONG_CLICK -> ScreenActionType.LONG_CLICK
        GestureSignal.SCROLL -> ScreenActionType.SCROLL
        GestureSignal.PINCH_IN -> ScreenActionType.PINCH_IN
        GestureSignal.PINCH_OUT -> ScreenActionType.PINCH_OUT
        GestureSignal.DOWN,
        GestureSignal.UP,
        GestureSignal.CANCEL,
        GestureSignal.UNKNOWN,
        -> ScreenActionType.UNKNOWN
    }

class SessionBuffer(private val onCommit: (ScreenActionRecord) -> Unit) {
    private val buffer = mutableListOf<ScreenActionEvent>()

    fun accept(event: ScreenActionEvent) {
        if (event.type != GestureSignal.DOWN && buffer.isEmpty()) return
        when (event.type) {
            GestureSignal.DOWN -> {
                if (buffer.isNotEmpty()) buffer.clear()
                buffer.add(event)
            }
            GestureSignal.SCROLL -> {
                if (buffer.size < MAX_SESSION_EVENTS) buffer.add(event)
            }
            GestureSignal.CLICK,
            GestureSignal.DOUBLE_CLICK,
            GestureSignal.LONG_CLICK,
            GestureSignal.PINCH_IN,
            GestureSignal.PINCH_OUT,
            GestureSignal.CANCEL,
            -> {
                buffer.add(event)
                commit(event.type)
            }
            GestureSignal.UP -> {
                buffer.add(event)
                if (buffer.any { it.type == GestureSignal.SCROLL }) commit(GestureSignal.SCROLL)
            }
            GestureSignal.UNKNOWN -> Unit
        }
    }

    private fun commit(terminal: GestureSignal) {
        if (buffer.isEmpty()) return
        val type = toActionType(terminal)
        val path =
            if (type == ScreenActionType.SCROLL) buffer.map { it.point }
            else listOf(buffer.last().point)
        onCommit(
            ScreenActionRecord(
                type = type,
                startTimestamp = buffer.first().timestamp,
                endTimestamp = buffer.last().timestamp,
                path = path,
            ),
        )
        buffer.clear()
    }

    private companion object {
        const val MAX_SESSION_EVENTS = 70
    }
}