package ir.vidzy.app.feature.subscriptions.common

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import ir.vidzy.app.feature.subscriptions.subscriptionPlans.SubscriptionPlansScreenRoot

fun NavGraphBuilder.subscriptionsNavGraph() {
    navigation(
        route = SubscriptionScreens.StartSubscriptionFlow.route,
        startDestination = SubscriptionScreens.SubscriptionPlane.route
    ) {

        composable(route = SubscriptionScreens.SubscriptionPlane.route) { SubscriptionPlansScreenRoot() }

    }
}