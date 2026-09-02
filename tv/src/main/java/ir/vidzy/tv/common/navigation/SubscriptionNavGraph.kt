package ir.vidzy.tv.common.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import androidx.navigation.navigation
import ir.vidzy.tv.subscription.planList.SubscriptionPlansListScreen
import ir.vidzy.tv.subscription.profile.SubscriptionProfileScreen
import ir.vidzy.tv.subscription.qrCode.SubscriptionQrCodeDialog

fun NavGraphBuilder.subscriptionNavGraph() {
    navigation(
        route = Screen.SubscriptionRoute.route,
        startDestination = Screen.SubscriptionPlansList.route,
    ) {
        composable(route = Screen.SubscriptionPlansList.route) { SubscriptionPlansListScreen() }

        composable(route = Screen.SubscriptionProfile.route) { SubscriptionProfileScreen() }

        dialog(
            route = Screen.SubscriptionQrCodeDialog.route,
            arguments =
                listOf(
                    navArgument(Screen.SUBSCRIPTION_URL_ARG) { type = NavType.StringType },
                    navArgument(Screen.SUBSCRIPTION_PRODUCT_NAME_ARG) { type = NavType.StringType },
                    navArgument(Screen.SUBSCRIPTION_PRICE_ARG) { type = NavType.StringType },
                ),
        ) {
            Screen.SubscriptionQrCodeDialog.GetArgs(it) { url, productName, price ->
                SubscriptionQrCodeDialog(url, productName, price)
            }
        }
    }
}
