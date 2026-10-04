package ir.vidzy.tv.common.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import ir.vidzy.tv.appInfo.aboutUs.AboutUsScreen
import ir.vidzy.tv.appInfo.privacyPolicy.PrivacyPolicyScreen
import ir.vidzy.tv.characterList.CharacterListScreen
import ir.vidzy.tv.common.component.dialogs.NeedLoginDialog
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.crash.CrashScreen
import ir.vidzy.tv.download.DownloadListScreen
import ir.vidzy.tv.home.HomeScreen
import ir.vidzy.tv.movie.detail.MoviesDetailScreen
import ir.vidzy.tv.movie.moviesList.MoviesListScreen
import ir.vidzy.tv.moviesList.MoviesListByTagScreen
import ir.vidzy.tv.profile.ProfileScreen
import ir.vidzy.tv.search.SearchScreen
import ir.vidzy.tv.serialMovie.episodeDetail.SerialEpisodeDetailScreen
import ir.vidzy.tv.serialMovie.seasonDetail.SerialSeasonDetailScreen
import ir.vidzy.tv.serialMovie.serialList.SerialMovieListScreen
import ir.vidzy.tv.splash.SplashScreen
import ir.vidzy.tv.videoPlayer.VideoPlayerScreen

@Composable
fun MainNavHost() {
    val navController = LocalNavigation.current

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(route = Screen.Splash.route) { SplashScreen() }

        composable(route = Screen.Home.route) { HomeScreen() }

        composable(
            route = Screen.MoviesListByTag.route,
            arguments = listOf(navArgument(Screen.VIDEO_TAGS_KEY) { type = NavType.StringType }),
        ) { backStackEntry ->
            Screen.MoviesListByTag.GetArgs(backStackEntry) { tags ->
                MoviesListByTagScreen(tags = tags)
            }
        }
        composable(
            route = Screen.Search.route,
            arguments = listOf(navArgument(Screen.SEARCH_TEXT_ARG) { type = NavType.StringType }),
        ) {
            Screen.Search.GetArgs(it) { searchText -> SearchScreen(searchText) }
        }

        composable(route = Screen.Movie.route) { MoviesListScreen() }

        composable(route = Screen.SerialMovie.route) { SerialMovieListScreen() }

        composable(
            route = Screen.SerialDetail.route,
            arguments = listOf(navArgument(Screen.SERIAL_DETAIL_ARG) { type = NavType.LongType }),
        ) {
            Screen.SerialDetail.GetArgs(it) { serialId -> SerialSeasonDetailScreen(serialId) }
        }

        composable(Screen.Profile.route) { ProfileScreen() }

        composable(
            route = Screen.MoviesDetail.route,
            arguments = listOf(navArgument(Screen.MOVIES_DETAIL_ARG) { type = NavType.LongType }),
        ) {
            Screen.MoviesDetail.GetArgs(it) { moviesId -> MoviesDetailScreen(filmId = moviesId) }
        }

        composable(
            route = Screen.SerialEpisodeDetail.route,
            arguments =
                listOf(navArgument(Screen.SERIAL_EPISODE_DETAIL_ARG) { type = NavType.LongType }),
        ) {
            Screen.SerialEpisodeDetail.GetArgs(it) { seasonId ->
                SerialEpisodeDetailScreen(id = seasonId)
            }
        }

        composable(
            route = Screen.CharacterMoviesList.route,
            arguments =
                listOf(navArgument(Screen.CHARACTER_MOVIES_LIST_ARG) { type = NavType.StringType }),
        ) {
            Screen.CharacterMoviesList.GetArgs(it) { charName -> CharacterListScreen(charName) }
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments =
                listOf(
                    navArgument(Screen.VIDEO_PLAYER_ARG) { type = NavType.LongType },
                    navArgument(Screen.VIDEO_IS_DOWNLOADED_ARG) { type = NavType.BoolType },
                    navArgument(Screen.VIDEO_MODEL_ARG) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = ""
                    },
                ),
        ) {
            Screen.VideoPlayer.GetArgs(it) { id, isDownloaded, video ->
                VideoPlayerScreen(id, isDownloaded, video)
            }
        }

        dialog(route = Screen.NeedLoginDialog.route) { NeedLoginDialog() }

        composable(Screen.AboutUs.route) { AboutUsScreen() }

        composable(Screen.Privacy.route) { PrivacyPolicyScreen() }

        composable(Screen.Downloads.route) { DownloadListScreen() }

        composable(
            route = Screen.Crash.route,
            arguments = listOf(
                navArgument(Screen.CRASH_TITLE_ARG) { type = NavType.StringType },
                navArgument(Screen.CRASH_STACK_TRACE_ARG) { type = NavType.StringType },
            )
        ) {
            Screen.Crash.GetArgs(it) { title, stackTrace ->
                CrashScreen(title, stackTrace)
            }
        }

        subscriptionNavGraph()

        loginNavGraph()
    }
}
