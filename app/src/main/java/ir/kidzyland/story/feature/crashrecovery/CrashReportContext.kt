package ir.kidzyland.story.feature.crashrecovery

import java.util.concurrent.atomic.AtomicReference

internal object CrashReportContext {
    data class Snapshot(
        val screen: String? = null,
        val breadcrumbs: List<String> = emptyList(),
    )

    private const val MAX_BREADCRUMBS = 8
    private val current = AtomicReference(Snapshot())

    fun snapshot(): Snapshot = current.get()

    fun recordScreen(screen: String) {
        update { state ->
            if (state.screen == screen) state
            else state.copy(screen = screen, breadcrumbs = append(state, "screen:$screen"))
        }
    }

    fun recordAction(action: String) {
        update { it.copy(breadcrumbs = append(it, "action:$action")) }
    }

    private fun append(state: Snapshot, entry: String): List<String> =
        (state.breadcrumbs + entry).takeLast(MAX_BREADCRUMBS)

    private inline fun update(transform: (Snapshot) -> Snapshot) {
        while (true) {
            val state = current.get()
            val next = transform(state)
            if (next === state || current.compareAndSet(state, next)) return
        }
    }
}
