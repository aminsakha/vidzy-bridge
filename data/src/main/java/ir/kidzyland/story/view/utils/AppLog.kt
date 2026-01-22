package ir.kidzyland.story.view.utils

import android.util.Log
import ir.kidzyland.data.BuildConfig

object AppLog {
    private const val FIXED_TAG = "ParandeTest"
    fun d(vararg parts: Any?) = log(Log.DEBUG, *parts)
    fun e(vararg parts: Any?) = log(Log.ERROR, *parts)
    private fun log(level: Int, vararg parts: Any?) {
        if (!BuildConfig.DEBUG) return
        val msg = parts.joinToString(" ") { partToString(it) }
        val msgLines = if (msg.isNotEmpty()) msg.split("\n") else emptyList()
        val ctx = callerInfo()
        val icon = when (level) { Log.ERROR -> "❌"; Log.DEBUG -> "🔹"; else -> "•" }
        val lines = if (msgLines.isNotEmpty()) listOf("$icon $ctx ➜ ${msgLines.first()}") + msgLines.drop(1).map { "  $it" } else listOf("$icon $ctx")
        val boxed = box(lines)
        if (level == Log.ERROR) Log.e(FIXED_TAG, boxed) else Log.d(FIXED_TAG, boxed)
    }

    private fun partToString(part: Any?): String = when (part) {
        null -> "<null>"
        is Throwable -> part.stackTraceToString()
        else -> part.toString()
    }

    private fun callerInfo(): String {
        val loggerClassName = AppLog::class.java.name
        val el = Throwable().stackTrace.firstOrNull { it.className != loggerClassName && it.className != "java.lang.Throwable" }
        val className = el?.className?.substringAfterLast('.') ?: el?.fileName ?: "Unknown"
        val method = cleanMethodName(el?.methodName ?: "unknown")
        return "$className.$method()"
    }

    private fun cleanMethodName(rawMethodName: String): String {
        val beforeDollar = rawMethodName.substringBefore('$')
        return beforeDollar.ifBlank { rawMethodName.replace('$', '_').ifBlank { "unknown" } }
    }

    private fun box(lines: List<String>): String {
        val max = lines.maxOfOrNull { it.length } ?: 0
        val h = "┌" + "─".repeat(max + 2) + "┐"
        val sb = StringBuilder(h.length * (lines.size + 2)).append(h)
        for (line in lines) sb.append('\n').append("│ ").append(line).append(" ".repeat(max - line.length)).append(" │")
        return sb.append('\n').append("└" + "─".repeat(max + 2) + "┘").toString()
    }
}