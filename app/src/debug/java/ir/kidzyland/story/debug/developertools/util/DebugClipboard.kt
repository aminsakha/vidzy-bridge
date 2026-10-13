package ir.kidzyland.story.debug.developertools.util

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle

internal fun Context.copyDebugText(text: String) {
    val clip = ClipData.newPlainText("Parande Developer Tools", text)
    if (Build.VERSION.SDK_INT >= 33) {
        clip.description.extras = PersistableBundle().apply {
            putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
        }
    }
    getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
}

internal fun Context.readDebugClipboard(): String =
    getSystemService(ClipboardManager::class.java).primaryClip?.let { clip ->
        if (clip.itemCount > 0) clip.getItemAt(0).coerceToText(this).toString() else ""
    }.orEmpty()

