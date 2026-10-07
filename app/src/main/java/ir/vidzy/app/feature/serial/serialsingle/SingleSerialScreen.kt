package ir.vidzy.app.feature.serial.serialsingle

import android.annotation.SuppressLint
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.LoginActivity
import ir.vidzy.app.feature.player.PlayVideoActivity
import ir.vidzy.app.feature.serial.component.SerialHeaderBanner
import ir.vidzy.app.feature.serial.component.VideoDescription
import ir.vidzy.app.feature.serial.component.VideoListItem
import ir.vidzy.app.feature.serial.component.VideoListItemLoadingShimmer
import ir.vidzy.app.feature.serial.serialsingle.component.SerialActionBar
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.flow.StateFlow

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun SingleSerialScreenRoot(
    viewModel: SingleSerialViewModel = hiltViewModel(),
    serialId: Long,
    seasonId: Long,
    source: SourceScreens,
    intent: StateFlow<Intent?>,
    onShareClick: (String, Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction
    val intent by intent.collectAsState()

    LaunchedEffect(intent) {
        intent?.data?.let { link ->
            if ((link.toString()).contains(
                    MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true
                )
            ) {
                onAction(SingleSerialContract.Action.GetPaymentData(link))
            }
        }
    }

    LaunchedEffect(Unit) {
        onAction(SingleSerialContract.Action.OnLaunch(serialId, source, seasonId))
    }

    BackHandler {
        onNavigateBack()
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            SingleSerialContract.Effect.NavigateToBack -> onNavigateBack()
            SingleSerialContract.Effect.NavigateToDownload -> MainActivity.showDownloadPage(context)
            SingleSerialContract.Effect.NavigateToLogin -> context.startActivity(
                Intent(
                    context, LoginActivity::class.java
                )
            )

            is SingleSerialContract.Effect.NavigateToOfflinePlayer -> PlayVideoActivity.showOfflineVideo(
                context, effect.movie
            )

            is SingleSerialContract.Effect.NavigateToOnlinePlayer -> PlayVideoActivity.showVideo(
                context, effect.id
            )

            is SingleSerialContract.Effect.ShowError -> Toaster.error(
                context, effect.message.asString(context)
            )

            is SingleSerialContract.Effect.ShowMessage -> Toaster.message(
                context, effect.message.asString(context)
            )

            is SingleSerialContract.Effect.ShareSerial -> onShareClick(
                effect.title,
                effect.entityId
            )

            SingleSerialContract.Effect.NavigateToSubscription -> SubscriptionActivity.showSubscription(
                context,
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }
    }

    SingleSerialScreen(
        state = state,
        onAction = onAction
    )

}

@Composable
private fun SingleSerialScreen(
    state: SingleSerialContract.State,
    onAction: (SingleSerialContract.Action) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidzyTheme.colors.surfaceBackground)
    ) {

        Image(
            painter = painterResource(R.mipmap.bg_background_page_shadow),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .conditional(state.isLoading || state.isDownloadRequestLoading) { blur(8.dp) }
        ) {

            SerialHeaderBanner(
                image = state.serial?.image.orEmpty(),
                showPlayButton = true,
                tryAgain = state.needTryAgainToWatch,
                onBackClick = { onAction(SingleSerialContract.Action.OnBackClicked) },
                onPlayClick = {
                    state.serialId?.let { id ->
                        onAction(SingleSerialContract.Action.OnPlayVideoClicked(id))
                    }
                }
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = state.serial?.title.orEmpty(),
                        style = VidzyTheme.typography.titleLarge,
                        color = VidzyTheme.colors.textOnPrimary
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    VideoDescription(
                        modifier = Modifier
                            .padding(top = 16.dp),
                        description = state.serial?.description.orEmpty(),
                        ageRange = state.serial?.ageRange ?: 0
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    SerialActionBar(
                        modifier = Modifier.padding(top = 26.dp),
                        isFave = state.isFave,
                        isDownloaded = state.isDownloaded,
                        onFavoriteClick = {
                            onAction(SingleSerialContract.Action.OnFavoriteClicked)
                        },
                        onShareClick = {
                            state.serial?.let {
                                onAction(
                                    SingleSerialContract.Action.OnShareClicked(
                                        it.title,
                                        it.entityId
                                    )
                                )
                            }
                        },
                        onDownloadClick = {
                            onAction(SingleSerialContract.Action.OnDownloadClick)
                        }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = state.serial?.title
                            ?.replace(Regex("""-\s*قسمت\s*\d+\s*$"""), "")
                            ?.replace("-", "/")
                            ?.trim() ?: "",
                        style = VidzyTheme.typography.titleSmall,
                        color = VidzyTheme.colors.textOnPrimary,
                        modifier = Modifier.padding(top = 22.dp, bottom = 16.dp)
                    )
                }

                if (state.isSerialEpisodeLoading) {
                    items(6) {
                        VideoListItemLoadingShimmer()
                    }
                } else {
                    items(state.seriaEpisodeList.size) { index ->
                        VideoListItem(
                            data = state.seriaEpisodeList[index],
                            onItemClick = { data ->
                                onAction(
                                    SingleSerialContract.Action.OnEpisodeItemClicked(
                                        data.entityId
                                    )
                                )
                            }
                        )
                    }
                }

            }
        }

        if (state.isLoading || state.isDownloadRequestLoading) {
            VidzyLoadingOverlay()
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = {
                    onAction(SingleSerialContract.Action.OnLoginClicked)
                    onAction(SingleSerialContract.Action.DismissDialog)
                },
                onDismissRequest = { onAction(SingleSerialContract.Action.DismissDialog) })
        }

        if (state.existInPausedDownload) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_activity_is_downloading_description),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(SingleSerialContract.Action.ResumeDownloadVideo)
                    onAction(SingleSerialContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(SingleSerialContract.Action.DismissDialog) },
                onDismissRequest = { onAction(SingleSerialContract.Action.DismissDialog) })
        }

        if (state.existInDownloading) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_activity_is_paused_description),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(SingleSerialContract.Action.PauseDownloadVideo)
                    onAction(SingleSerialContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(SingleSerialContract.Action.DismissDialog) },
                onDismissRequest = { onAction(SingleSerialContract.Action.DismissDialog) })
        }

        if (state.needDownloadPremiumService) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                title = stringResource(R.string.dialog_need_premium_tittle_download),
                description = stringResource(R.string.dialog_need_premium_description_download),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(SingleSerialContract.Action.ShowSubscription)
                    onAction(SingleSerialContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(SingleSerialContract.Action.DismissDialog) },
                onDismissRequest = { onAction(SingleSerialContract.Action.DismissDialog) })
        }

        if (state.needDownloadConformation) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_do_you_want_to_download),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(SingleSerialContract.Action.DismissDialog)
                    onAction(SingleSerialContract.Action.StartDownload)
                },
                onDeniedClick = { onAction(SingleSerialContract.Action.DismissDialog) },
                onDismissRequest = { onAction(SingleSerialContract.Action.DismissDialog) })
        }
    }
}

@Preview
@Composable
private fun SingleSerialScreenPreview() {
    ProvideVidzyTheme {
        SingleSerialScreen(
            state = SingleSerialContract.State(),
            onAction = {}
        )
    }
}
