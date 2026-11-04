package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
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
    val questionId = state.currentQuestion?.id ?: return
    val focusManager = LocalFocusManager.current
    val layoutDirection = LocalLayoutDirection.current
    val scrollState = rememberScrollState()
    LaunchedEffect(questionId) { scrollState.animateScrollTo(0) }
    Column(Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 24.dp)) {
        if (state.questions.size > 1) {
            ParandeProgress(
                progress = state.currentQuestionIndex.toFloat() / state.questions.size,
                modifier =
                    Modifier.padding(top = 16.dp)
                        .fillMaxWidth()
                        .height(24.dp)
                        .padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(25.dp))
        } else {
            Spacer(Modifier.height(16.dp))
        }
        Column(
            Modifier.fillMaxWidth().condition(state.currentQuestion?.type == QuestionType.FILE) {
                background(ParandeTheme.colors.surfaceContainer, RoundedCornerShape(10.dp))
                    .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(10.dp))
                    .animateContentSize(tween(250))
                    .padding(vertical = 24.dp)
            },
        ) {
            AnimatedContent(
                targetState = state.currentQuestionIndex,
                transitionSpec = {
                    val direction =
                        if ((targetState > initialState) == (layoutDirection == LayoutDirection.Ltr)) 1
                        else -1
                    (slideInHorizontally(
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        initialOffsetX = { direction * it / 10 },
                    ) + fadeIn(tween(300))) togetherWith
                        fadeOut(tween(220)) using
                        SizeTransform(clip = false, sizeAnimationSpec = { _, _ -> tween(220) })
                },
                label = "ChallengeQuestion",
            ) { questionIndex ->
                val question = state.questions.getOrNull(questionIndex)
                if (question != null) {
                    key(question.id) {
                        val exitTranslation by
                            transition.animateFloat(
                                transitionSpec = { tween(220) },
                                label = "QuestionExitTranslation",
                            ) { visibility ->
                                if (visibility == EnterExitState.PostExit) {
                                    if (
                                        (state.currentQuestionIndex > questionIndex) ==
                                            (layoutDirection == LayoutDirection.Ltr)
                                    )
                                        -0.1f
                                    else 0.1f
                                } else 0f
                            }
                        Column(
                            modifier =
                                Modifier.fillMaxWidth().graphicsLayer {
                                    translationX = size.width * exitTranslation
                                },
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            if (question.type != QuestionType.FILE) {
                                Text(
                                    question.title,
                                    style = ParandeTheme.typography.bodyLarge,
                                    color = ParandeTheme.colors.textOnSurface,
                                )
                            }
                            question.imageUrl?.let { imageUrl ->
                                Box(Modifier.condition(question.type == QuestionType.FILE) {
                                    padding(horizontal = 24.dp)
                                }) {
                                    QuestionImage(imageUrl)
                                }
                            }
                            when (question.type) {
                                QuestionType.TEXT_BOX,
                                QuestionType.TEXT_AREA ->
                                    ChallengeTextAnswer(
                                        question = question,
                                        value =
                                            (state.answers[question.id] as? AnswerDraft.Text)
                                                ?.value
                                                .orEmpty(),
                                        error =
                                            state.validationError.takeIf {
                                                state.currentQuestion?.id == question.id
                                            },
                                        onValueChange = {
                                            onAction(
                                                ChallengeQuestionsContract.Action.TextChanged(
                                                    question.id,
                                                    it,
                                                )
                                            )
                                        },
                                    )
                                QuestionType.RADIO,
                                QuestionType.CHECK_BOX ->
                                    ChallengeChoiceAnswer(
                                        options = question.options,
                                        selectedIds =
                                            (state.answers[question.id] as? AnswerDraft.Choice)
                                                ?.optionIds
                                                .orEmpty(),
                                        error =
                                            state.validationError.takeIf {
                                                state.currentQuestion?.id == question.id
                                            },
                                        onOptionClick = {
                                            onAction(
                                                ChallengeQuestionsContract.Action.OptionClicked(
                                                    question.id,
                                                    it,
                                                )
                                            )
                                        },
                                    )
                                QuestionType.IMAGE_CHOICE ->
                                    ChallengeImageChoiceAnswer(
                                        options = question.options,
                                        selectedIds =
                                            (state.answers[question.id] as? AnswerDraft.Choice)
                                                ?.optionIds
                                                .orEmpty(),
                                        error =
                                            state.validationError.takeIf {
                                                state.currentQuestion?.id == question.id
                                            },
                                        onOptionClick = {
                                            onAction(
                                                ChallengeQuestionsContract.Action.OptionClicked(
                                                    question.id,
                                                    it,
                                                )
                                            )
                                        },
                                    )
                                QuestionType.FILE -> ChallengeFileAnswer(
                                    question = question,
                                    state = state,
                                    onAction = onAction,
                                )
                                else -> Unit
                            }
                        }
                    }
                }
            }
            if (state.questions.size > 1) {
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().condition(state.currentQuestion?.type == QuestionType.FILE) {
                        padding(horizontal = 24.dp)
                    },
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.currentQuestionIndex < state.questions.lastIndex) {
                        ParandeButton(
                            text = stringResource(R.string.challenge_questions_next),
                            onClick =
                                rememberParandeClickAfterPress({
                                    focusManager.clearFocus()
                                    onAction(ChallengeQuestionsContract.Action.NextClicked(questionId))
                                }),
                            leadingIcon = R.drawable.ic_challenge_next,
                            enabled = state.canGoNext,
                            modifier = Modifier.weight(1f),
                        )
                    } else Spacer(Modifier.weight(1f))
                    ParandeButton(
                        text = stringResource(R.string.challenge_questions_previous),
                        onClick =
                            rememberParandeClickAfterPress({
                                focusManager.clearFocus()
                                onAction(ChallengeQuestionsContract.Action.PreviousClicked(questionId))
                            }),
                        trailingIcon = R.drawable.ic_login_back,
                        color = ParandeButtonColor.Secondary,
                        enabled = state.currentQuestionIndex > 0 && !state.isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (state.currentQuestionIndex == state.questions.lastIndex &&
                !(state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE)) {
                Spacer(Modifier.height(16.dp))
                state.submissionError?.let {
                    Text(
                        it.asString(),
                        modifier = Modifier.condition(state.currentQuestion?.type == QuestionType.FILE) {
                            padding(horizontal = 24.dp)
                        },
                        style = ParandeTheme.typography.bodySmall,
                        color = ParandeTheme.colors.error,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                ParandeButton(
                    text = stringResource(
                        if (state.questions.size == 1 && state.currentQuestion?.type == QuestionType.FILE)
                            R.string.challenge_file_submit else R.string.challenge_questions_submit,
                    ),
                    onClick = { onAction(ChallengeQuestionsContract.Action.SubmitClicked) },
                    loading = state.isSubmitting,
                    enabled = state.canSubmit,
                    modifier = Modifier.fillMaxWidth().condition(state.currentQuestion?.type == QuestionType.FILE) {
                        padding(horizontal = 24.dp)
                    },
                )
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
        modifier =
            Modifier.fillMaxWidth()
                .aspectRatio(2f)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, ParandeTheme.colors.borderDivider, RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop,
    ) {
        val state by painter.state.collectAsState()
        when (state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            is AsyncImagePainter.State.Error ->
                Box(Modifier.fillMaxSize().background(ParandeTheme.colors.primaryContainer))
            else ->
                Box(
                    Modifier.fillMaxSize()
                        .condition(!isInspection) { shimmer() }
                        .background(ParandeTheme.colors.primaryContainer)
                )
        }
    }
}
