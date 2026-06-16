package ir.vidzy.tv.coreUi.util

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import ir.vidzy.tv.coreUi.component.toast.ToastState

val LocalNavigation =
  compositionLocalOf<NavHostController> { throw Exception("Navigation not set") }
val LocalToast = staticCompositionLocalOf<ToastState> { throw Exception("Typography not set") }
