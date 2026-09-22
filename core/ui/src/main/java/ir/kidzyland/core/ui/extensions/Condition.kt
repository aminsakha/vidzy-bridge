package ir.kidzyland.core.ui.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
inline fun Modifier.condition(
    condition: Boolean,
    crossinline ifFalse: @Composable Modifier.() -> Modifier = { this },
    crossinline ifTrue: @Composable Modifier.() -> Modifier,
): Modifier = if (condition) ifTrue() else ifFalse()
