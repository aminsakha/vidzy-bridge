package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.progress.ParandeProgress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
import ir.kidzyland.story.feature.challenge.questions.model.ChallengeQuestionUiModel
import ir.kidzyland.story.feature.challenge.questions.model.formatFileSizeMegabytes

@Composable
internal fun ChallengeFileAnswer(
    question: ChallengeQuestionUiModel,
    state: ChallengeQuestionsContract.State,
    onAction: (ChallengeQuestionsContract.Action) -> Unit,
) {
    val draft = state.answers[question.id] as? AnswerDraft.File
    val colors = ParandeTheme.colors
    val recording = state.recordings[question.id]
    val showAudio = question.fileType == "MEDIA" && recording != null &&
        (draft == null || recording.phase == AudioRecording.Phase.Recording)
    AnimatedContent(
        targetState = recording.takeIf { showAudio },
        contentKey = { it != null },
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = {
            (fadeIn(tween(250)) togetherWith fadeOut(tween(250))) using
                SizeTransform(clip = false, sizeAnimationSpec = { _, _ -> tween(250) })
        },
        label = "AudioUpload",
    ) { audio ->
        if (audio != null) {
            Box(
                Modifier.padding(horizontal = if (audio.phase == AudioRecording.Phase.Review) 16.dp else 24.dp)
            ) {
                ChallengeAudioAnswer(question.id, audio, state.isSubmitting || !showAudio, onAction)
            }
        } else {
            AnimatedContent(
                targetState = draft,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                contentKey = { it == null },
                transitionSpec = { (fadeIn(tween(250)) togetherWith fadeOut(tween(250))).using(null) },
                label = "FileSelection",
            ) { file ->
                if (file == null) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            question.title,
                            Modifier.fillMaxWidth(),
                            style = ParandeTheme.typography.bodyLarge,
                            color = colors.textBrand,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(40.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ParandeButton(
                                text = stringResource(R.string.challenge_file_upload),
                                trailingIcon = R.drawable.ic_challenge_upload,
                                iconSize = 24.dp,
                                onClick = {
                                    onAction(
                                        ChallengeQuestionsContract.Action.UploadClicked(
                                            question.id
                                        )
                                    )
                                },
                                style = ParandeButtonStyle.Outline,
                                color = ParandeButtonColor.Tertiary,
                                enabled = draft == null && !state.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                            if (question.fileType == "MEDIA") {
                                ParandeButton(
                                    text = stringResource(R.string.challenge_file_record),
                                    onClick = { onAction(ChallengeQuestionsContract.Action.RecordClicked(question.id)) },
                                    leadingIcon = ir.kidzyland.core.ui.R.drawable.ic_parande_voice,
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                } else {
                    val isCurrentFile = draft?.uri == file.uri
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        Text(
                            fileGuidelines(question),
                            style = ParandeTheme.typography.bodyMedium,
                            color = colors.textOnSurface,
                        )
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceCard, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Crossfade(
                                targetState = file.status to file.error,
                                animationSpec = tween(250),
                                label = "FileUploadHeader",
                            ) { (status, error) ->
                                val busy = status == AnswerDraft.UploadStatus.Loading
                                val canInteract =
                                    isCurrentFile && draft.status == status && !state.isSubmitting
                                val statusColor = when (status) {
                                    AnswerDraft.UploadStatus.Error -> colors.error
                                    AnswerDraft.UploadStatus.Success -> colors.success
                                    else -> colors.textBrand
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 32.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            when {
                                                busy -> stringResource(R.string.challenge_file_wait)
                                                status == AnswerDraft.UploadStatus.Error -> stringResource(R.string.challenge_file_error)
                                                else -> file.name.ifBlank { stringResource(R.string.challenge_file_name) }
                                            },
                                            modifier = Modifier.weight(1f),
                                            style = ParandeTheme.typography.titleLarge,
                                            color = colors.textOnSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        ParandeIconButton(
                                            icon = R.drawable.ic_challenge_file_trash,
                                            onClick = {
                                                onAction(
                                                    if (busy) ChallengeQuestionsContract.Action.FileCancelled(
                                                        question.id
                                                    )
                                                    else ChallengeQuestionsContract.Action.FileRemoved(
                                                        question.id
                                                    )
                                                )
                                            },
                                            style = ParandeButtonStyle.Outline,
                                            size = ParandeButtonSize.Small,
                                            iconGlyphSize = 24.dp,
                                            enabled = canInteract,
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Image(
                                                painterResource(R.drawable.ic_challenge_file_status),
                                                contentDescription = null,
                                                modifier = Modifier.size(32.dp),
                                                colorFilter = ColorFilter.tint(statusColor)
                                            )
                                            Text(
                                                stringResource(
                                                    when (status) {
                                                        AnswerDraft.UploadStatus.Loading -> R.string.challenge_file_uploading
                                                        AnswerDraft.UploadStatus.Success -> R.string.challenge_file_success
                                                        AnswerDraft.UploadStatus.Error -> R.string.challenge_file_upload_error
                                                        AnswerDraft.UploadStatus.Cancelled -> R.string.challenge_file_cancelled
                                                    }
                                                ),
                                                style = ParandeTheme.typography.labelSmall,
                                                color = statusColor,
                                            )
                                        }
                                        if (status == AnswerDraft.UploadStatus.Error) {
                                            error?.let {
                                                Text(
                                                    it.asString(),
                                                    style = ParandeTheme.typography.labelSmall,
                                                    color = colors.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Crossfade(
                                targetState = file.status to (file.progress in 1..99),
                                animationSpec = tween(250),
                                label = "FileUploadControls",
                            ) { (status, showProgress) ->
                                val isSubmit = status == AnswerDraft.UploadStatus.Success
                                val canInteract = isCurrentFile && draft.status == status
                                if (status == AnswerDraft.UploadStatus.Loading) {
                                    if (showProgress) ParandeProgress(
                                        file.progress / 100f,
                                        Modifier.fillMaxWidth()
                                    )
                                    else ParandeLoadingIndicator(Modifier.size(24.dp))
                                } else if (!isSubmit || state.questions.size == 1) {
                                    ParandeButton(
                                        text = stringResource(if (isSubmit && file.isRecordedAudio) R.string.challenge_audio_send else if (isSubmit) R.string.challenge_file_submit else R.string.challenge_file_retry),
                                        onClick = {
                                            onAction(
                                                if (isSubmit) ChallengeQuestionsContract.Action.SubmitClicked
                                                else ChallengeQuestionsContract.Action.FileRetryClicked(
                                                    question.id
                                                )
                                            )
                                        },
                                        style = ParandeButtonStyle.Outline,
                                        color = ParandeButtonColor.Tertiary,
                                        size = ParandeButtonSize.Small,
                                        loading = isSubmit && state.isSubmitting,
                                        enabled = canInteract && if (isSubmit) state.canSubmit else !state.isSubmitting,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun fileGuidelines(question: ChallengeQuestionUiModel): String =
    stringResource(R.string.challenge_file_guidelines) + "\n" +
            stringResource(R.string.challenge_file_limit, formatFileSizeMegabytes(question.maxFileSizeBytes)) + "\n" +
            stringResource(
                when (question.fileType) {
                    "IMAGE" -> R.string.challenge_file_image_formats
                    "MEDIA" -> R.string.challenge_file_audio_formats
                    "DOCUMENT" -> R.string.challenge_file_document_formats
                    else -> R.string.challenge_file_all_formats
                }
            )
