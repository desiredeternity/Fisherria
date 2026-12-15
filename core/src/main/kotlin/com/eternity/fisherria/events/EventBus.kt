package com.eternity.fisherria.events

object EventBus {
    private val listeners = mutableListOf<(GameEvent) -> Unit>()

    fun subscribe(listener: (GameEvent) -> Unit) {
        listeners += listener
    }

    fun unsubscribe(listener: (GameEvent) -> Unit) {
        listeners -= listener
    }

    fun emit(event: GameEvent) {
        // копируем, чтобы можно было спокойно отписываться внутри хендлера
        listeners.toList().forEach { it(event) }
    }
}
