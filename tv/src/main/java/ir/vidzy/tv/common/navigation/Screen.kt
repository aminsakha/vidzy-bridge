package ir.vidzy.tv.common.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel

sealed class Screen(val route: String) {

    companion object {
        const val SEARCH_TEXT_ARG = "SEARCH_TEXT_ARG"
        const val SERIAL_DETAIL_ARG = "SERIAL_DETAIL_ARG"
        const val SERIAL_EPISODE_DETAIL_ARG = "SERIAL_EPISODE_DETAIL_ARG"
        const val MOVIES_DETAIL_ARG = "MOVIES_DETAIL_ARG"
        const val CHARACTER_MOVIES_LIST_ARG = "CHARACTER_MOVIES_LIST_ARG"
        const val VIDEO_PLAYER_ARG = "VIDEO_PLAYER_ARG"
        const val VIDEO_IS_DOWNLOADED_ARG = "VIDEO_IS_DOWNLOADED_ARG"
        const val VIDEO_MODEL_ARG = "VIDEO_MODEL_ARG"
        const val VIDEO_TAGS_KEY = "VIDEO_TAGS_KEY"

        const val SUBSCRIPTION_URL_ARG = "SUBSCRIPTION_URL_ARG"
        const val SUBSCRIPTION_PRODUCT_NAME_ARG = "SUBSCRIPTION_PRODUCT_NAME_ARG"

        const val SUBSCRIPTION_PRICE_ARG = "SUBSCRIPTION_PRICE_ARG"
        const val LOGIN_PHONE_NUMBER_ARG = "LOGIN_PHONE_NUMBER_ARG"

        const val LOGIN_REQUEST_TIMER_ARG = "LOGIN_REQUEST_TIMER_ARG"

        const val CRASH_TITLE_ARG = "CRASH_TITLE_ARG"
        const val CRASH_STACK_TRACE_ARG = "CRASH_STACK_TRACE_ARG"
    }

    // General
    data object Splash : Screen("splash")

    // Home
    data object Home : Screen("home")

    data object MoviesListByTag : Screen("moviesListByTag/{$VIDEO_TAGS_KEY}") {
        fun withArg(tags: List<String>): String {
            val tagsJson = Uri.encode(Gson().toJson(tags))
            return route.replace("{$VIDEO_TAGS_KEY}", tagsJson)
        }

        @Composable
        fun GetArgs(
            navBackStackEntry: NavBackStackEntry,
            args: @Composable (List<String>) -> Unit,
        ) {
            val json = navBackStackEntry.arguments?.getString(VIDEO_TAGS_KEY)

            val tags: List<String>? =
                if (json.isNullOrEmpty()) null
                else {
                    val type = object : TypeToken<List<String>>() {}.type
                    Gson().fromJson(Uri.decode(json), type)
                }

            tags ?: return
            args(tags)
        }
    }

    // Search
    data object Search : Screen("search/{$SEARCH_TEXT_ARG}") {
        fun withArg(searchText: String): String = route.replace("{$SEARCH_TEXT_ARG}", searchText)

        @Composable
        fun GetArgs(navBackStackEntry: NavBackStackEntry, args: @Composable (String) -> Unit) {
            val searchText = navBackStackEntry.arguments?.getString(SEARCH_TEXT_ARG) ?: return
            args(searchText)
        }
    }

    // Film
    data object SerialMovie : Screen("serial_movie")

    data object SerialDetail : Screen("serial_detail/{$SERIAL_DETAIL_ARG}") {
        fun withArg(serialId: Long) = route.replace("{$SERIAL_DETAIL_ARG}", serialId.toString())

        @Composable
        fun GetArgs(navBackStackEntry: NavBackStackEntry, args: @Composable (Long) -> Unit) {
            val serialId = navBackStackEntry.arguments?.getLong(SERIAL_DETAIL_ARG) ?: return
            args(serialId)
        }
    }

    data object SerialEpisodeDetail : Screen("serial_episode_detail/{$SERIAL_EPISODE_DETAIL_ARG}") {
        fun withArg(serialSeasonId: Long): String =
            route.replace("{$SERIAL_EPISODE_DETAIL_ARG}", serialSeasonId.toString())

        @Composable
        fun GetArgs(navBackStackEntry: NavBackStackEntry, args: @Composable (Long) -> Unit) {
            val seasonId = navBackStackEntry.arguments?.getLong(SERIAL_EPISODE_DETAIL_ARG) ?: return
            args(seasonId)
        }
    }

    // Cinema
    data object Movie : Screen("movie")

    data object MoviesDetail : Screen("movies_detail/{$MOVIES_DETAIL_ARG}") {
        fun withArg(moviesId: Long) = route.replace("{$MOVIES_DETAIL_ARG}", moviesId.toString())

        @Composable
        fun GetArgs(navBackStackEntry: NavBackStackEntry, args: @Composable (Long) -> Unit) {
            val moviesId = navBackStackEntry.arguments?.getLong(MOVIES_DETAIL_ARG) ?: return
            args(moviesId)
        }
    }

    // Profile
    data object Profile : Screen("profile")

    // Character
    data object CharacterMoviesList : Screen("character_movies_list/{$CHARACTER_MOVIES_LIST_ARG}") {
        fun withArg(charName: String) = route.replace("{$CHARACTER_MOVIES_LIST_ARG}", charName)

        @Composable
        fun GetArgs(navBackStackEntry: NavBackStackEntry, args: @Composable (String) -> Unit) {
            val charName =
                navBackStackEntry.arguments?.getString(CHARACTER_MOVIES_LIST_ARG) ?: return
            args(charName)
        }
    }

    // Video player
    data object VideoPlayer :
        Screen("video_player/{$VIDEO_PLAYER_ARG}/{$VIDEO_IS_DOWNLOADED_ARG}/{$VIDEO_MODEL_ARG}") {
        const val BASE_ROUTE = "video_player"

        fun withArg(
            id: Long,
            isDownloaded: Boolean,
            video: DownloadVideoItemModel? = null,
        ): String {
            val videoJson = video?.let { Uri.encode(Gson().toJson(it)) } ?: ""
            return route
                .replace("{$VIDEO_PLAYER_ARG}", id.toString())
                .replace("{$VIDEO_IS_DOWNLOADED_ARG}", isDownloaded.toString())
                .replace("{$VIDEO_MODEL_ARG}", videoJson)
        }

        @Composable
        fun GetArgs(
            navBackStackEntry: NavBackStackEntry,
            args: @Composable (Long, Boolean, DownloadVideoItemModel?) -> Unit,
        ) {
            val id = navBackStackEntry.arguments?.getLong(VIDEO_PLAYER_ARG) ?: return
            val isDownloaded =
                navBackStackEntry.arguments?.getBoolean(VIDEO_IS_DOWNLOADED_ARG) ?: false
            val json = navBackStackEntry.arguments?.getString(VIDEO_MODEL_ARG)
            val video =
                if (json.isNullOrEmpty()) null
                else Gson().fromJson(Uri.decode(json), DownloadVideoItemModel::class.java)
            args(id, isDownloaded, video)
        }
    }

    // Subscription
    data object SubscriptionRoute : Screen("subscription_route")

    data object SubscriptionPlansList : Screen("SubscriptionPlansList")

    data object SubscriptionProfile : Screen("subscription_profile")

    data object SubscriptionQrCodeDialog :
        Screen(
            "subscription_qrcode?url={$SUBSCRIPTION_URL_ARG}&productName={$SUBSCRIPTION_PRODUCT_NAME_ARG}&price={$SUBSCRIPTION_PRICE_ARG}"
        ) {
        fun withArg(url: String, productName: String, price: String): String {
            val encodedUrl = Uri.encode(url)
            val encodedName = Uri.encode(productName)
            val encodedPrice = Uri.encode(price)
            return route
                .replace("{$SUBSCRIPTION_URL_ARG}", encodedUrl)
                .replace("{$SUBSCRIPTION_PRODUCT_NAME_ARG}", encodedName)
                .replace("{$SUBSCRIPTION_PRICE_ARG}", encodedPrice)
        }

        @Composable
        fun GetArgs(
            navBackStackEntry: NavBackStackEntry,
            args: @Composable (url: String, productName: String, price: String) -> Unit,
        ) {
            val url = navBackStackEntry.arguments?.getString(SUBSCRIPTION_URL_ARG) ?: return
            val productName =
                navBackStackEntry.arguments?.getString(SUBSCRIPTION_PRODUCT_NAME_ARG) ?: return
            val price = navBackStackEntry.arguments?.getString(SUBSCRIPTION_PRICE_ARG) ?: return
            args(url, productName, price)
        }
    }

    // Login
    data object NeedLoginDialog : Screen("need_Login_dialog")

    data object LoginRoute : Screen("login_route")

    data object EnterPhoneNumber : Screen("enter_phone_number")

    data object EnterOtpCode :
        Screen("enter_otp_code/{$LOGIN_PHONE_NUMBER_ARG}/{$LOGIN_REQUEST_TIMER_ARG}") {
        fun withArg(phoneNumber: String, requestOtpNumber: Int) =
            route
                .replace("{$LOGIN_PHONE_NUMBER_ARG}", phoneNumber)
                .replace("{$LOGIN_REQUEST_TIMER_ARG}", requestOtpNumber.toString())

        @Composable
        fun GetArgs(
            navBackStackEntry: NavBackStackEntry,
            args: @Composable (phoneNumber: String, requestOtpNumber: Int) -> Unit,
        ) {
            val phoneNumber =
                navBackStackEntry.arguments?.getString(LOGIN_PHONE_NUMBER_ARG) ?: return
            val requestOtpNumber =
                navBackStackEntry.arguments?.getInt(LOGIN_REQUEST_TIMER_ARG) ?: return
            args(phoneNumber, requestOtpNumber)
        }
    }

    data object SelectedChild : Screen("selected_child")

    // Download
    data object Downloads : Screen("downloads")

    // About us
    data object AboutUs : Screen("about_us")

    data object Privacy : Screen("privacy")

    data object Crash : Screen("crash/{$CRASH_TITLE_ARG}/{$CRASH_STACK_TRACE_ARG}") {
        fun withArg(title: String, stackTrace: String) =
            route
                .replace("{$CRASH_TITLE_ARG}", title)
                .replace("{$CRASH_STACK_TRACE_ARG}", stackTrace)

        @Composable
        fun GetArgs(
            navBackStackEntry: NavBackStackEntry,
            args: @Composable (title: String, stackTrace: String) -> Unit,
        ) {
            val title =
                navBackStackEntry.arguments?.getString(CRASH_TITLE_ARG) ?: return
            val stackTrace =
                navBackStackEntry.arguments?.getString(CRASH_STACK_TRACE_ARG) ?: return
            args(title, stackTrace)
        }
    }
}
