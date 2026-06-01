package ir.vidzy.tv.coreUi.util.deeplink

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import ir.vidzy.tv.coreUi.ext.openUrlInBrowser
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation

@Composable
fun HandleDeepLink(intent: Intent?) {

    val navController = LocalNavigation.current
    val activity = LocalContext.current as? Activity

    LaunchedEffect(intent) {
        intent?.data?.let { uri ->
            handleDeepLink(
                navController = navController,
                link = uri.toString(),
                dataUri = uri,
                openUrlInBrowser = { url -> activity?.openUrlInBrowser(url) },
                finish = { activity?.finish() },
            )
        }
    }
}

/** deep link */
fun handleDeepLink(
    navController: NavController,
    link: String,
    dataUri: Uri? = null,
    openUrlInBrowser: (String) -> Unit,
    finish: (() -> Unit)? = null,
) {
    when (val destination = parseDeepLinkDestination(link, dataUri)) {
        is DeepLinkDestination.OpenFilm ->
            navController.navigate(Screen.VideoPlayer.withArg(destination.videoId, false))

        is DeepLinkDestination.OpenSeason ->
            navController.navigate(Screen.SerialDetail.withArg(destination.seasonId))

        is DeepLinkDestination.OpenSerial ->
            navController.navigate(Screen.SerialDetail.withArg(destination.serialId))

        is DeepLinkDestination.OpenProfile -> navController.navigate(Screen.Profile.route)

        is DeepLinkDestination.OpenTagData ->
            navController.navigate(Screen.MoviesListByTag.withArg(destination.tags))

        is DeepLinkDestination.OpenBrowser -> openUrlInBrowser(destination.url)

        is DeepLinkDestination.FinishCurrentActivity -> finish?.invoke()

        is DeepLinkDestination.NoOp -> Unit
    }
}
