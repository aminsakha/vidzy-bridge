package ir.kidzyland.story.feature.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.downloads.DownloadsContract.Action
import ir.kidzyland.story.feature.downloads.DownloadsContract.Effect
import ir.kidzyland.story.feature.downloads.DownloadsContract.State
import ir.kidzyland.story.feature.downloads.component.DownloadsContent

@Composable
fun DownloadsScreenRoot(
    onNavigateBack: () -> Unit,
    onOpenStory: (Long) -> Unit,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateBack -> onNavigateBack()
            is Effect.OpenStory -> onOpenStory(effect.entityId)
            is Effect.ShowMessage -> toastHost.show(
                effect.message,
                type = if (effect.isError) ParandeTopToastType.Error else ParandeTopToastType.Success,
            )
        }
    }
    DownloadsScreen(state, viewModel::onAction)
}

@Composable
private fun DownloadsScreen(state: State, onAction: (Action) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(Modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
            ParandeTopBar(
                title = stringResource(R.string.downloads_title),
                isLoading = state.isLoading,
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick = { onAction(Action.BackClicked) },
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
            )
            DownloadsContent(state, onAction, Modifier.weight(1f))
        }
        if (state.pendingDeleteId != null) {
            ParandeConfirmationDialog(
                title = stringResource(R.string.downloads_delete_confirmation),
                confirmText = stringResource(R.string.favorites_remove_confirm),
                dismissText = stringResource(R.string.favorites_remove_cancel),
                onConfirm = { onAction(Action.DeleteConfirmed) },
                onDismissRequest = { onAction(Action.DeleteDismissed) },
            )
        }
    }
}

@Preview(name = "دانلودها ـ خالی", widthDp = 360, heightDp = 760, locale = "fa")
@Composable
private fun EmptyDownloadsPreview() {
    ProvideParandeTheme {
        DownloadsScreen(state = State(isLoading = false), onAction = {})
    }
}

@Preview(name = "قصه‌های دانلودشده", widthDp = 360, heightDp = 760, locale = "fa")
@Composable
private fun DownloadsPreview() {
    ProvideParandeTheme {
        DownloadsScreen(
            State(
                isLoading = false,
                items = Status.entries.sortedBy { it != Status.Completed }.mapIndexed { index, status ->
                    DownloadEntry(
                        id = index.toString(),
                        entityId = index.toLong(),
                        title = "قصه مردی که لب نداشت",
                        episode = "قسمت ۱۲",
                        status = status,
                        progress = 50,
                    )
                },
            ),
            onAction = {},
        )
    }
}
