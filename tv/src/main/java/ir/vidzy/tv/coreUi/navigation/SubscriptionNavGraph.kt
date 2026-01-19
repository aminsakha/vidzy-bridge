package ir.vidzy.tv.coreUi.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import androidx.navigation.navigation
import ir.vidzy.tv.subscription.SubscriptionPlansListScreen
import ir.vidzy.tv.subscription.SubscriptionProfileScreen
import ir.vidzy.tv.subscription.SubscriptionQrCodeDialog

fun NavGraphBuilder.subscriptionNavGraph(onShowSideBar: (Boolean) -> Unit) {
    navigation(
        route = Screen.SubscriptionRoute.route,
        startDestination = Screen.SubscriptionPlansList.route
    ) {

        composable(route = Screen.SubscriptionPlansList.route) {
            SubscriptionPlansListScreen()
            onShowSideBar(true)
        }

        composable(route = Screen.SubscriptionProfile.route) {
            SubscriptionProfileScreen()
            onShowSideBar(true)
        }

        dialog(
            route = Screen.SubscriptionQrCodeDialog.route,
            arguments = listOf(
                navArgument(Screen.SUBSCRIPTION_URL_ARG) {
                    type = NavType.StringType
                },
                navArgument(Screen.SUBSCRIPTION_PRODUCT_NAME_ARG) {
                    type = NavType.StringType
                },
                navArgument(Screen.SUBSCRIPTION_PRICE_ARG) {
                    type = NavType.StringType
                },
            )
        ) {
            Screen.SubscriptionQrCodeDialog.GetArgs(it) { url, productName, price ->
                SubscriptionQrCodeDialog(url, productName, price)
                onShowSideBar(false)
            }
        }

    }
}