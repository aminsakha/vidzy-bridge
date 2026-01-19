package ir.vidzy.tv.coreUi.component.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import kotlinx.coroutines.delay

@Composable
fun NeedLoginDialog() {
    var visibility by remember { mutableStateOf(false) }
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) {
        delay(300)
        visibility = true
    }

    InformationDialog(
        showDialog = visibility,
        title = null,
        description = R.string.dialog_must_login_description_text,
        buttonText = R.string.dialog_must_login_button_text,
        onDismiss = {
            navigation.popBackStack()
            navigation.popBackStack()
        },
        onConfirm = {
            navigation.navigate(Screen.LoginRoute.route) {
                popUpTo(Screen.Profile.route) {
                    inclusive = true
                }
            }
        }
    )
}