package ir.vidzy.app.view.activity.api_log

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.view.activity.api_log.ui.apiLogDetails.ApiLogDetailsScreen
import ir.vidzy.app.view.activity.api_log.ui.apiLogList.ApiLogListScreen

@AndroidEntryPoint
class ApiLogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ApiLogApp(finishActivity = { finish() }) }
    }
}

@Composable
fun ApiLogApp(finishActivity: () -> Unit = {}) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            ApiLogListScreen(
                onBackClick = {
                    if (navController.popBackStack().not()) {
                        finishActivity()
                    }
                    /* Handled by Activity finish in a real scenario, or navController.popBackStack() if it was the entry point */
                },
                onLogClick = { log -> navController.navigate("details/${log.id}") },
            )
        }
        composable(
            route = "details/{logId}",
            arguments = listOf(navArgument("logId") { type = NavType.StringType }),
        ) {
            ApiLogDetailsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
