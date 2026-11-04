package ir.kidzyland.story.feature.challenge.questions

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.component.ChallengeQuestionContent
import ir.kidzyland.story.feature.challenge.questions.component.ChallengeQuestionsMessage
import kotlinx.coroutines.launch

@Composable
fun ChallengeQuestionsScreenRoot(
    challengeId: Long,
    challengeTitle: String,
    onNavigateBack: () -> Unit,
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeQuestionsViewModel = hiltViewModel<ChallengeQuestionsViewModel, ChallengeQuestionsViewModel.Factory>(
        creationCallback = { it.create(challengeId, challengeTitle) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toastHost = LocalParandeToastHost.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    var permissionQuestionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var permissionStartsRecording by rememberSaveable { mutableStateOf(false) }
    val microphonePermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val id = permissionQuestionId
            permissionQuestionId = null
            if (!granted) viewModel.onAction(ChallengeQuestionsContract.Action.MicrophoneDenied)
            if (id != null && granted) scope.launch {
                lifecycle.withResumed {
                    viewModel.onAction(
                        ChallengeQuestionsContract.Action.AudioScreenActiveChanged(
                            true
                        )
                    )
                    viewModel.onAction(
                        ChallengeQuestionsContract.Action.MicrophoneGranted(
                            id,
                            permissionStartsRecording
                        )
                    )
                }
            }
        }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(ChallengeQuestionsContract.Action.AudioScreenActiveChanged(true))
        onPauseOrDispose {
            viewModel.onAction(ChallengeQuestionsContract.Action.AudioScreenActiveChanged(false))
        }
    }
    var pickerQuestionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedUri by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) pickerQuestionId = null
        else {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedUri = uri.toString()
        }
    }
    LaunchedEffect(selectedUri, state.isQuestionsLoading) {
        val id = pickerQuestionId
        val uri = selectedUri
        if (id != null && uri != null && state.questions.any { it.id == id }) {
            viewModel.onAction(ChallengeQuestionsContract.Action.FileSelected(id, uri))
            selectedUri = null
            pickerQuestionId = null
        }
    }
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.CREATED) { effect ->
        lifecycle.withResumed {
            when (effect) {
                is ChallengeQuestionsContract.Effect.RequestMicrophone -> {
                    if (activity == null || viewModel.uiState.value.currentQuestion?.id != effect.questionId) return@withResumed
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.onAction(
                            ChallengeQuestionsContract.Action.AudioScreenActiveChanged(
                                true
                            )
                        )
                        viewModel.onAction(
                            ChallengeQuestionsContract.Action.MicrophoneGranted(
                                effect.questionId,
                                effect.startImmediately
                            )
                        )
                    } else if (effect.previouslyRequested && !ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.RECORD_AUDIO
                        )
                    ) {
                        viewModel.onAction(ChallengeQuestionsContract.Action.MicrophoneBlocked)
                    } else if (permissionQuestionId == null) {
                        permissionQuestionId = effect.questionId
                        permissionStartsRecording = effect.startImmediately
                        microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                ChallengeQuestionsContract.Effect.OpenMicrophoneSettings -> {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                "package:${context.packageName}".toUri()
                            )
                        )
                    }
                }

                ChallengeQuestionsContract.Effect.AnswersSubmitted -> onSubmitted()
                ChallengeQuestionsContract.Effect.NavigateBack -> onNavigateBack()
                is ChallengeQuestionsContract.Effect.ShowMessage -> toastHost.show(
                    effect.message,
                    type = if (effect.isError) ParandeTopToastType.Error else ParandeTopToastType.Success
                )

                is ChallengeQuestionsContract.Effect.PickFile -> {
                    pickerQuestionId = effect.questionId
                    picker.launch(effect.mimeTypes.toTypedArray())
                }
            }
        }
    }
    BackHandler { viewModel.onAction(ChallengeQuestionsContract.Action.BackClicked) }
    ChallengeQuestionsScreen(state, viewModel::onAction, modifier)
}

@Composable
internal fun ChallengeQuestionsScreen(
    state: ChallengeQuestionsContract.State,
    onAction: (ChallengeQuestionsContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceDim)
            .imePadding()
    ) {
        ParandeTopBar(
            isLoading = state.isQuestionsLoading,
            title = state.title.ifBlank { stringResource(R.string.challenge_questions_title) },
            actionOneIcon = R.drawable.ic_login_back,
            onActionOneClick = rememberParandeClickAfterPress({ onAction(ChallengeQuestionsContract.Action.BackClicked) }),
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )
        Crossfade(
            targetState = state.isQuestionsLoading to state.errorMessage,
            modifier = Modifier.weight(1f),
            label = "ChallengeQuestionsState",
        ) { (isLoading, errorMessage) ->
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ParandeLoadingIndicator(Modifier.size(48.dp), showContainer = true)
                }

                errorMessage != null -> ParandeFullScreenError(
                    onRetryClick = { onAction(ChallengeQuestionsContract.Action.RetryClicked) },
                    description = errorMessage,
                )

                state.unavailableMessage != null -> ChallengeQuestionsMessage(
                    message = state.unavailableMessage.asString(),
                    onBackClick = { onAction(ChallengeQuestionsContract.Action.BackClicked) },
                )

                state.questions.isEmpty() -> ChallengeQuestionsMessage(
                    message = stringResource(R.string.challenge_questions_empty),
                    onBackClick = { onAction(ChallengeQuestionsContract.Action.BackClicked) },
                    onRetryClick = { onAction(ChallengeQuestionsContract.Action.RetryClicked) },
                )

                else -> ChallengeQuestionContent(state, onAction)
            }
        }
    }
    if (state.showMicrophoneDialog) {
        ParandeConfirmationDialog(
            title = stringResource(R.string.challenge_audio_permission_title),
            message = stringResource(R.string.challenge_audio_permission_message),
            confirmText = stringResource(R.string.challenge_audio_settings),
            dismissText = stringResource(R.string.challenge_questions_stay),
            onConfirm = { onAction(ChallengeQuestionsContract.Action.MicrophoneSettingsClicked) },
            onDismissRequest = { onAction(ChallengeQuestionsContract.Action.MicrophoneDialogDismissed) },
        )
    }
    if (state.showSubmitConfirmation) {
        ParandeConfirmationDialog(
            title = stringResource(R.string.challenge_file_confirmation_title),
            message = stringResource(R.string.challenge_file_confirmation_description),
            confirmText = stringResource(R.string.challenge_file_submit),
            dismissText = stringResource(R.string.challenge_questions_stay),
            onConfirm = rememberParandeClickAfterPress({ onAction(ChallengeQuestionsContract.Action.SubmitConfirmed) }),
            onDismissRequest = { onAction(ChallengeQuestionsContract.Action.SubmitDismissed) },
            modifier = Modifier.heightIn(min = 224.dp),
        )
    }
    if (state.showExitConfirmation) {
        ParandeConfirmationDialog(
            title = stringResource(R.string.challenge_questions_exit_title),
            message = stringResource(R.string.challenge_questions_exit_description),
            confirmText = stringResource(R.string.challenge_questions_exit),
            dismissText = stringResource(R.string.challenge_questions_stay),
            onConfirm = rememberParandeClickAfterPress({ onAction(ChallengeQuestionsContract.Action.ExitConfirmed) }),
            onDismissRequest = { onAction(ChallengeQuestionsContract.Action.ExitDismissed) },
            modifier = Modifier.heightIn(min = 224.dp),
        )
    }
}
