package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.progress.ParandeProgress
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.challenge.QuestionType
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsContract
import ir.kidzyland.story.feature.challenge.questions.model.AnswerDraft

@Composable
internal fun ChallengeQuestionContent(
    state: ChallengeQuestionsContract.State,
    onAction: (ChallengeQuestionsContract.Action) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    LaunchedEffect(state.currentQuestion?.id) { scrollState.scrollTo(0) }
    Column(Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 24.dp)) {
        ParandeProgress(
            progress = state.currentQuestionIndex.toFloat() / state.questions.size,
            modifier = Modifier.padding(top = 16.dp).fillMaxWidth().height(24.dp).padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(25.dp))
        Crossfade(targetState = state.currentQuestion, animationSpec = tween(160), label = "ChallengeQuestion") { question ->
            if (question != null) {
                key(question.id) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(question.title, style = ParandeTheme.typography.bodyLarge, color = ParandeTheme.colors.textOnSurface)
                        question.imageUrl?.let { QuestionImage(it) }
                        when (question.type) {
                            QuestionType.TEXT_BOX, QuestionType.TEXT_AREA -> ChallengeTextAnswer(
                                question = question,
                                value = (state.answers[question.id] as? AnswerDraft.Text)?.value.orEmpty(),
                                error = state.validationError.takeIf { state.currentQuestion?.id == question.id },
                                onValueChange = { onAction(ChallengeQuestionsContract.Action.TextChanged(question.id, it)) },
                            )
                            else -> Unit
                        }
                        if (state.questions.size > 1) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                if (state.currentQuestionIndex < state.questions.lastIndex) {
                                    ParandeButton(
                                        text = stringResource(R.string.challenge_questions_next),
                                        onClick = rememberParandeClickAfterPress({
                                            focusManager.clearFocus()
                                            onAction(ChallengeQuestionsContract.Action.NextClicked(question.id))
                                        }),
                                        leadingIcon = R.drawable.ic_challenge_next,
                                        enabled = state.canGoNext,
                                        modifier = Modifier.weight(1f),
                                    )
                                } else Spacer(Modifier.weight(1f))
                                ParandeButton(
                                    text = stringResource(R.string.challenge_questions_previous),
                                    onClick = rememberParandeClickAfterPress({
                                        focusManager.clearFocus()
                                        onAction(ChallengeQuestionsContract.Action.PreviousClicked(question.id))
                                    }),
                                    trailingIcon = R.drawable.ic_login_back,
                                    color = ParandeButtonColor.Secondary,
                                    enabled = state.currentQuestionIndex > 0,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuestionImage(url: String) {
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = url,
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(6.dp)),
        contentScale = ContentScale.Crop,
    ) {
        val state by painter.state.collectAsState()
        when (state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            is AsyncImagePainter.State.Error -> Box(Modifier.fillMaxSize().background(ParandeTheme.colors.primaryContainer))
            else -> Box(Modifier.fillMaxSize().condition(!isInspection) { shimmer() }.background(ParandeTheme.colors.primaryContainer))
        }
    }
}
