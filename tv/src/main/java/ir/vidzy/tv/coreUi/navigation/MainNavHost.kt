package ir.vidzy.tv.coreUi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import ir.vidzy.tv.appInfo.aboutUs.AboutUsScreen
import ir.vidzy.tv.appInfo.privacyPolicy.PrivacyPolicyScreen
import ir.vidzy.tv.characterList.CharacterListScreen
import ir.vidzy.tv.coreUi.component.dialogs.NeedLoginDialog
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.download.DownloadListScreen
import ir.vidzy.tv.home.HomeScreen
import ir.vidzy.tv.movie.MoviesDetailScreen
import ir.vidzy.tv.movie.MoviesListScreen
import ir.vidzy.tv.moviesList.MoviesListByTagScreen
import ir.vidzy.tv.profile.ProfileScreen
import ir.vidzy.tv.search.SearchScreen
import ir.vidzy.tv.serialMovie.SerialEpisodeDetailScreen
import ir.vidzy.tv.serialMovie.SerialMovieListScreen
import ir.vidzy.tv.serialMovie.SerialSeasonDetailScreen
import ir.vidzy.tv.splash.SplashScreen
import ir.vidzy.tv.videoPlayer.VideoPlayerScreen

@Composable
fun MainNavHost(onShowSideBar: (Boolean) -> Unit) {
    val navController = LocalNavigation.current

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        composable(route = Screen.Splash.route) {
            SplashScreen()
            onShowSideBar(false)
        }

        composable(route = Screen.Home.route) {
            HomeScreen()
            onShowSideBar(true)
        }

        composable(route = Screen.MoviesListByTag.route) {
            MoviesListByTagScreen()
            onShowSideBar(false)
        }

        composable(
            route = Screen.Search.route,
            arguments = listOf(navArgument(Screen.SEARCH_TEXT_ARG) {
                type = NavType.StringType
            })
        ) {
            Screen.Search.GetArgs(it) { searchText ->
                SearchScreen(searchText)
                onShowSideBar(true)
            }
        }

        composable(route = Screen.Movie.route) {
            MoviesListScreen()
            onShowSideBar(true)
        }

        composable(route = Screen.SerialMovie.route) {
            SerialMovieListScreen()
            onShowSideBar(true)
        }

        composable(
            route = Screen.SerialDetail.route,
            arguments = listOf(navArgument(Screen.SERIAL_DETAIL_ARG) {
                type = NavType.LongType
            })
        ) {
            Screen.SerialDetail.GetArgs(it) { serialId ->
                SerialSeasonDetailScreen(serialId)
                onShowSideBar(false)
            }
        }

        composable(Screen.Profile.route) {
            ProfileScreen()
            onShowSideBar(true)
        }

        composable(
            route = Screen.MoviesDetail.route,
            arguments = listOf(
                navArgument(Screen.MOVIES_DETAIL_ARG) {
                    type = NavType.LongType
                })
        ) {
            Screen.MoviesDetail.GetArgs(it) { moviesId ->
                MoviesDetailScreen(filmId = moviesId)
                onShowSideBar(false)
            }
        }

        composable(
            route = Screen.SerialEpisodeDetail.route,
            arguments = listOf(
                navArgument(Screen.SERIAL_EPISODE_DETAIL_ARG) {
                    type = NavType.LongType
                })
        ) {
            Screen.SerialEpisodeDetail.GetArgs(it) { seasonId ->
                SerialEpisodeDetailScreen(id = seasonId)
                onShowSideBar(false)
            }
        }

        composable(
            route = Screen.CharacterMoviesList.route,
            arguments = listOf(
                navArgument(Screen.CHARACTER_MOVIES_LIST_ARG) {
                    type = NavType.StringType
                })
        ) {
            Screen.CharacterMoviesList.GetArgs(it) { charName ->
                CharacterListScreen(charName)
                onShowSideBar(false)
            }
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(
                navArgument(Screen.VIDEO_PLAYER_ARG) {
                    type = NavType.LongType
                })
        ) {
            Screen.VideoPlayer.GetArgs(it) { id ->
                VideoPlayerScreen(id)
                onShowSideBar(false)
            }
        }

        dialog(route = Screen.NeedLoginDialog.route) {
            NeedLoginDialog()
        }

        composable(Screen.AboutUs.route) {
            AboutUsScreen()
            onShowSideBar(false)
        }

        composable(Screen.Privacy.route) {
            PrivacyPolicyScreen()
            onShowSideBar(false)
        }

        composable(Screen.Downloads.route) {
            DownloadListScreen()
            onShowSideBar(true)
        }

        subscriptionNavGraph {
            onShowSideBar(it)
        }

        loginNavGraph {
            onShowSideBar(it)
        }
    }

}