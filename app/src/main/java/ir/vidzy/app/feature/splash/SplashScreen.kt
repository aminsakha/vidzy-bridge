package ir.vidzy.app.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.*
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.splash.SplashContract.Action
import ir.vidzy.app.feature.splash.SplashContract.Effect
import ir.vidzy.app.feature.splash.SplashContract.State

@Composable
fun SplashScreenRoot(
    viewModel: SplashViewModel = hiltViewModel(),
    onPlaySplashSound: () -> Unit,
    onStopSplashSound: () -> Unit,
    onNavigateToMain: () -> Unit,
    onFinish: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    CollectSideEffect(
        sideEffect = viewModel.sideEffect,
        minActiveState = Lifecycle.State.CREATED,
    ) { effect ->
        when (effect) {
            Effect.PlaySplashSound -> onPlaySplashSound()
            Effect.StopSplashSound -> onStopSplashSound()
            Effect.NavigateToMain -> onNavigateToMain()
            Effect.Finish -> onFinish()
        }
    }

    LaunchedEffect(viewModel) {
        onAction(Action.ScreenStarted)
    }

    SplashScreen(state = state, onAction = onAction)
}

@Composable
private fun SplashScreen(
    state: State,
    onAction: (Action) -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
    ) {
        Image(
            painter = painterResource(R.drawable.bg_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        SplashAnimation(modifier = Modifier.fillMaxSize())

        Text(
            text = stringResource(R.string.splash_version, BuildConfig.VERSION_NAME),
            style =
                VidzyTheme.typography.titleSmall.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    fontWeight = FontWeight.Normal,
                ),
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = dimensionResource(R.dimen.margin_padding_normal)),
        )

        if (state.isAppAccessDisabled) {
            VidzyCommonDialog(
                description = stringResource(R.string.enter_feature_disabled_dialog_text),
                confirmButtonText = stringResource(R.string.timer_finished_exit_button),
                onDismissRequest = { onAction(Action.ExitClicked) },
                onConfirmClick = { onAction(Action.ExitClicked) },
            )
        }
    }
}

@Composable
private fun SplashAnimation(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.splash_intro))
    val progress by
        animateLottieCompositionAsState(
            composition = composition,
            iterations = 1,
        )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Preview(name = "Splash")
@Composable
private fun SplashScreenPreview() {
    ProvideVidzyTheme {
        SplashScreen(
            state = State(),
            onAction = {},
        )
    }
}
