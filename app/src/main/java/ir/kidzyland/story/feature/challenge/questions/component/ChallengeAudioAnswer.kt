package ir.kidzyland.story.feature.challenge.questions.component

import android.animation.ValueAnimator
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.ParandePlayPauseButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract.Action
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
import java.util.Locale

@Composable
internal fun ChallengeAudioAnswer(
    questionId: Long,
    audio: AudioRecording,
    isSubmitting: Boolean,
    onAction: (Action) -> Unit,
) {
    val colors = ParandeTheme.colors
    val horizontalInset = if (audio.phase == AudioRecording.Phase.Review) 8.dp else 0.dp
    Column(Modifier.fillMaxWidth()) {
        Text(stringArrayResource(R.array.challenge_audio_rules).joinToString("\n"), Modifier.padding(horizontal = horizontalInset),
            style = ParandeTheme.typography.bodyMedium, color = colors.textBrand)
        Spacer(Modifier.height(16.dp))
        AnimatedContent(
            targetState = audio.phase == AudioRecording.Phase.Review,
            transitionSpec = {
                ((slideInHorizontally(tween(250)) { it / 6 } + fadeIn(tween(250))) togetherWith
                    (slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(200)))).using(null)
            },
            label = "RecordingReview",
        ) { review ->
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (review) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally)) {
                            Box(Modifier.size(53.dp), contentAlignment = Alignment.Center) {
                                AudioHalo(active = audio.isPlaying, size = 53.dp)
                                ParandePlayPauseButton(audio.isPlaying, { onAction(Action.AudioPlaybackClicked(questionId)) },
                                    enabled = !audio.isBusy && !isSubmitting, loading = audio.isBusy, iconGlyphSize = 24.dp)
                            }
                            AudioWaveform(
                                amplitudes = audio.amplitudes,
                                positionMs = audio.positionMs,
                                durationMs = audio.durationMs,
                                modifier = Modifier.weight(1f, fill = false).width(174.dp).height(23.16065.dp),
                            )
                            Text(audioTime(if (audio.isPlaying || audio.positionMs > 0) audio.positionMs else audio.durationMs),
                                modifier = Modifier.width(72.dp),
                                maxLines = 1, softWrap = false, textAlign = TextAlign.Center,
                                style = ParandeTheme.typography.labelSmall, color = colors.textBrand)
                        }
                    }
                } else {
                    val recording = audio.phase == AudioRecording.Phase.Recording
                    RecordingButton(recording, audio.isBusy || isSubmitting) { onAction(Action.RecordingControlClicked(questionId)) }
                    Spacer(Modifier.height(4.dp))
                    Text(audioTime(if (recording) audio.durationMs else 0L), Modifier.fillMaxWidth(), style = ParandeTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center, color = colors.textBrand)
                }
                Spacer(Modifier.height(32.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = horizontalInset), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ParandeButton(
                        text = stringResource(if (review) R.string.challenge_audio_send else R.string.challenge_audio_listen),
                        onClick = { onAction(Action.AudioSendClicked(questionId)) },
                        style = ParandeButtonStyle.Outline, color = ParandeButtonColor.Tertiary,
                        enabled = review && !audio.isBusy && !isSubmitting, modifier = Modifier.weight(1f),
                    )
                    ParandeButton(
                        text = stringResource(R.string.challenge_audio_rerecord),
                        onClick = { onAction(Action.RecordClicked(questionId)) },
                        style = ParandeButtonStyle.Outline, color = ParandeButtonColor.Tertiary,
                        enabled = review && !audio.isBusy && !isSubmitting, modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioWaveform(amplitudes: List<Float>, positionMs: Long, durationMs: Long, modifier: Modifier = Modifier) {
    val progress = animateFloatAsState(
        if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
        tween(100, easing = LinearEasing), label = "AudioWaveformPosition",
    )
    val colors = ParandeTheme.colors
    Canvas(modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val barWidth = 4.dp.toPx().coerceAtMost(size.width)
        val barCount = (size.width / 6.dp.toPx()).toInt().coerceAtLeast(1)
        val spacing = size.width / barCount
        val peak = amplitudes.maxOrNull()?.coerceAtLeast(0.0001f) ?: 1f
        val radius = 6.dp.toPx().coerceAtMost(size.minDimension / 2)
        val x = (progress.value * size.width).coerceIn(radius, size.width - radius)
        val barPosition = (x / spacing - 0.5f).coerceIn(0f, (barCount - 1).toFloat())
        val leftIndex = barPosition.toInt()
        val rightIndex = (leftIndex + 1).coerceAtMost(barCount - 1)
        var leftY = size.height / 2
        var rightY = leftY
        repeat(barCount) { index ->
            val start = index * amplitudes.size / barCount
            val end = ((index + 1) * amplitudes.size / barCount).coerceAtLeast(start + 1).coerceAtMost(amplitudes.size)
            var amplitude = 0f
            for (sample in start until end) amplitude = maxOf(amplitude, amplitudes[sample])
            val height = lerp(4.dp.toPx().coerceAtMost(size.height), size.height, (amplitude / peak).coerceIn(0f, 1f))
            val top = (size.height - height) / 2
            if (index == leftIndex) leftY = top
            if (index == rightIndex) rightY = top
            drawRoundRect(
                color = if (index / 6 % 2 == 0) colors.tertiary else colors.brandPrimary,
                topLeft = Offset((index + 0.5f) * spacing - barWidth / 2, (size.height - height) / 2),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2),
            )
        }
        val y = lerp(leftY, rightY, barPosition - leftIndex).coerceIn(radius, size.height - radius)
        drawCircle(colors.brandSecondary, radius, Offset(x, y))
    }
}

@Composable
private fun RecordingButton(recording: Boolean, busy: Boolean, onClick: () -> Unit) {
    val colors = ParandeTheme.colors
    val morph = animateFloatAsState(if (recording) 1f else 0f, tween(250), label = "MicrophoneStop")
    Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
        AudioHalo(active = recording, size = 66.dp)
        ParandeIconButton(
            icon = ir.kidzyland.core.ui.R.drawable.ic_parande_voice,
            onClick = onClick, size = ParandeButtonSize.Large, enabled = !busy, loading = busy,
            iconContent = {
                Canvas(Modifier.size(32.dp)) {
                    val t = morph.value
                    scale(size.minDimension / 32f, pivot = Offset.Zero) {
                        drawRoundRect(colors.onBrandPrimary,
                            topLeft = Offset(lerp(11f, 8f, t), lerp(2f, 8f, t)),
                            size = Size(lerp(10f, 16f, t), lerp(18f, 16f, t)),
                            cornerRadius = CornerRadius(lerp(5f, 3f, t)), style = Stroke(2f))
                        drawArc(colors.onBrandPrimary, 0f, 180f, false, Offset(7f, 10f), Size(18f, 16f),
                            alpha = 1f - t, style = Stroke(2f, cap = StrokeCap.Round))
                        drawLine(colors.onBrandPrimary, Offset(16f, 26f), Offset(16f, 30f), 2f, alpha = 1f - t, cap = StrokeCap.Round)
                    }
                }
            },
        )
    }
}

@Composable
private fun AudioHalo(active: Boolean, size: Dp) {
    val colors = ParandeTheme.colors
    val context = LocalContext.current
    val motionEnabled = remember(context) {
        if (Build.VERSION.SDK_INT >= 26) ValueAnimator.areAnimatorsEnabled()
        else Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val opacity = animateFloatAsState(if (active) 1f else 0f, tween(200), label = "AudioHaloVisibility")
    val pulse = if (active && motionEnabled && !LocalInspectionMode.current) {
        rememberInfiniteTransition(label = "AudioHalo").animateFloat(1f, 1.12f,
            infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "AudioPulse")
    } else null
    Box(Modifier.size(size).graphicsLayer {
        alpha = opacity.value
        scaleX = pulse?.value ?: 1f
        scaleY = scaleX
    }.shadow(2.dp, RoundedCornerShape(16.dp)).background(colors.onSurfaceCard, RoundedCornerShape(16.dp)))
}

private fun audioTime(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1000
    return String.format(Locale.forLanguageTag("fa"), "%02d : %02d", seconds / 60, seconds % 60)
}
