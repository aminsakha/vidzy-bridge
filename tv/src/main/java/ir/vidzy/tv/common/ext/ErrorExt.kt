package ir.vidzy.tv.common.ext

import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.domain.base.Error
import ir.vidzy.tv.common.component.dialogs.EmptyState
import ir.vidzy.tv.common.component.dialogs.NoInternetDialog
import ir.vidzy.tv.common.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast

@Composable
fun <T : LazyPagingItems<*>> Throwable.HandlePagingScreenError(data: T) {

    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    when (this) {
        is Error.EmptyResult -> EmptyState()

        is Error.NotFound -> EmptyState()

        is Error.Internet ->
            NoInternetDialog(onDismiss = {}, onConfirm = {}, onDenied = { data.refresh() })

        is Error.NotLoggedIn,
        Error.TokenExpired -> navigation.navigate(Screen.NeedLoginDialog.route)

        is Error.ServerError -> {
            toast.showToast(VidzyToastModel(text = this.message, state = VidzyToastState.Error))
            ServerErrorDialog(onDismiss = {}, onRetry = { data.refresh() })
        }

        else -> ServerErrorDialog(onDismiss = {}, onRetry = { data.refresh() })
    }
}
