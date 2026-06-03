package ir.kidzyland.core.ui.extensions

import androidx.compose.ui.Modifier

inline fun Modifier.conditional(
    condition: Boolean,
    ifFalse: Modifier.() -> Modifier = { this },
    ifTrue: Modifier.() -> Modifier,
): Modifier =
    if (condition)
        ifTrue()
    else
        ifFalse()