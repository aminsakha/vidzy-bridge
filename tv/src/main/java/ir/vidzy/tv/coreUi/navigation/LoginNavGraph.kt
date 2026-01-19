package ir.vidzy.tv.coreUi.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import ir.vidzy.tv.login.EnterOtpCodeScreen
import ir.vidzy.tv.login.EnterPhoneNumberScreen
import ir.vidzy.tv.login.SelectChildScreen

fun NavGraphBuilder.loginNavGraph(onShowSideBar: (Boolean) -> Unit) {

    navigation(
        route = Screen.LoginRoute.route,
        startDestination = Screen.EnterPhoneNumber.route
    ) {

        composable(route = Screen.EnterPhoneNumber.route) {
            EnterPhoneNumberScreen()
            onShowSideBar(false)
        }

        composable(
            route = Screen.EnterOtpCode.route,
            arguments = listOf(
                navArgument(Screen.LOGIN_PHONE_NUMBER_ARG) { type = NavType.StringType },
                navArgument(Screen.LOGIN_REQUEST_TIMER_ARG) { type = NavType.IntType }
            )
        ) {
            Screen.EnterOtpCode.GetArgs(it) { phoneNumber, requestOtpNumber ->
                EnterOtpCodeScreen(phoneNumber, requestOtpNumber)
                onShowSideBar(false)
            }
        }

        composable(route = Screen.SelectedChild.route) {
            SelectChildScreen()
            onShowSideBar(false)
        }

    }

}