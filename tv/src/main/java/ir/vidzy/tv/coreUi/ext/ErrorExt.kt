package ir.vidzy.tv.coreUi.ext

import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import ir.vidzy.domain.base.Error
import ir.vidzy.tv.coreUi.component.dialogs.EmptyState
import ir.vidzy.tv.coreUi.component.dialogs.NoInternetDialog
import ir.vidzy.tv.coreUi.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast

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
      toast.showToast(KidzyToastModel(text = this.message, state = KidzyToastState.Error))
      ServerErrorDialog(onDismiss = {}, onRetry = { data.refresh() })
    }

    else -> ServerErrorDialog(onDismiss = {}, onRetry = { data.refresh() })
  }
}
