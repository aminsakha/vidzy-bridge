package ir.kidzyland.story.feature.crashrecovery

internal object CrashDiagnostics {
    private const val MAX_CAUSE_DEPTH = 32
    private const val MAX_TRACE_CAUSES = 8
    private const val MAX_FRAMES_PER_CAUSE = 32
    private const val MAX_FRAME_CHARS = 240
    private const val MAX_TRACE_CHARS = 12_000
    private const val MAX_MESSAGE_CHARS = 160
    private const val REDACTED = "[redacted]"

    private val safeMessages = setOf("/ by zero", "Crash recovery test from Home search")
    private val lateinitMessage = Regex("lateinit property [A-Za-z_][A-Za-z0-9_]* has not been initialized")
    private val safeFrame = Regex("[A-Za-z0-9_.$<>(): /-]+")

    fun collect(error: Throwable): Map<String, String?> {
        val causes = mutableListOf(error)
        while (causes.size < MAX_CAUSE_DEPTH) {
            val next = causes.last().cause ?: break
            if (causes.any { it === next }) break
            causes += next
        }
        val root = causes.last()
        val tracedCauses = if (causes.size <= MAX_TRACE_CAUSES) causes
        else causes.take(MAX_TRACE_CAUSES - 1) + root
        val trace = buildString {
            val frameBudget = MAX_TRACE_CHARS / tracedCauses.size
            for (cause in tracedCauses) {
                val limit = length + frameBudget
                if (isNotEmpty()) append("Caused by: ")
                appendLine(cause.javaClass.name)
                val frames = cause.stackTrace
                for (index in 0 until minOf(frames.size, MAX_FRAMES_PER_CAUSE)) {
                    val frame = frames[index].toString().take(MAX_FRAME_CHARS)
                    if (length + frame.length + 8 >= limit) {
                        appendLine("  …")
                        break
                    }
                    append("  at ").appendLine(frame.takeIf(safeFrame::matches) ?: REDACTED)
                }
                if (frames.size > MAX_FRAMES_PER_CAUSE && length + 5 < limit) appendLine("  …")
            }
        }
        return mapOf(
            "exception_type" to error.javaClass.name,
            "exception_message" to safeMessage(error.message),
            "stacktrace" to trace,
            "root_cause_type" to root.javaClass.name,
            "root_cause_message" to safeMessage(root.message),
        )
    }

    private fun safeMessage(message: String?): String? = when {
        message.isNullOrBlank() -> null
        message.length <= MAX_MESSAGE_CHARS &&
            (message in safeMessages || lateinitMessage.matches(message)) -> message
        else -> REDACTED
    }
}
