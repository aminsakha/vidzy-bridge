package ir.kidzyland.story.feature.challenge.detail.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun ChallengeCountdown(startsAt: Long, onFinished: () -> Unit) {
    var remainingSeconds by remember(startsAt) {
        mutableLongStateOf(((startsAt - System.currentTimeMillis() + 999L) / 1000L).coerceAtLeast(0L))
    }
    val currentOnFinished by rememberUpdatedState(onFinished)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val isInspection = LocalInspectionMode.current
    LaunchedEffect(startsAt, lifecycle, isInspection) {
        if (isInspection) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val remainingMillis = startsAt - System.currentTimeMillis()
                remainingSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
                if (remainingMillis <= 0L) {
                    currentOnFinished()
                    break
                }
                delay(minOf(1000L, remainingMillis).milliseconds)
            }
        }
    }
    Column(
        Modifier.padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.challenge_detail_countdown), style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textOnSurface)
        Row {
            CountdownUnit(remainingSeconds % 60, stringResource(R.string.challenge_detail_seconds))
            CountdownSeparator()
            CountdownUnit(remainingSeconds / 60 % 60, stringResource(R.string.challenge_detail_minutes))
            CountdownSeparator()
            CountdownUnit(remainingSeconds / 3600 % 24, stringResource(R.string.challenge_detail_hours))
            CountdownSeparator()
            CountdownUnit(remainingSeconds / 86400, stringResource(R.string.challenge_detail_days))
        }
    }
}

@Composable
private fun CountdownUnit(value: Long, label: String) {
    val colors = ParandeTheme.colors
    val number = remember(value) { String.format(Locale.forLanguageTag("fa"), "%02d", value) }
    val digitSlots = remember { number.length }
    val digits = number.padStart(digitSlots)
    val digitStyle = ParandeTheme.typography.bodyLarge.copy(fontSize = (48f / digits.length).sp)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(44.11.dp, 34.57.dp), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.size(39.81.dp, 34.57.dp)
                        .clip(RoundedCornerShape(2.42.dp))
                        .background(colors.onSurfaceBackground)
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                        .clearAndSetSemantics { text = AnnotatedString(number) },
                ) {
                    digits.forEach { digit ->
                        AnimatedContent(
                            targetState = digit,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            transitionSpec = {
                                val timing = tween<IntOffset>(260)
                                (slideInVertically(timing) { -it } togetherWith
                                    slideOutVertically(timing) { it }).using(null)
                            },
                            label = "CountdownDigit",
                        ) { shownDigit ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    shownDigit.toString(),
                                    style = digitStyle,
                                    color = colors.surfaceContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(label, style = ParandeTheme.typography.overlineSmall, color = colors.onSurfaceBackground)
    }
}

@Composable
private fun CountdownSeparator() {
    Image(
        painterResource(R.drawable.challenge_countdown_separator),
        contentDescription = null,
        modifier = Modifier.padding(top = 13.45.dp).size(2.15.dp, 7.53.dp),
        colorFilter = ColorFilter.tint(ParandeTheme.colors.surfaceCard),
    )
}
