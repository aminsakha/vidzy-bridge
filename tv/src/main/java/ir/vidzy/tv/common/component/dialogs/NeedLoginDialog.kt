package ir.vidzy.tv.common.component.dialogs

import androidx.compose.runtime.Composable
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation

@Composable
fun NeedLoginDialog() {
    val navigation = LocalNavigation.current
    InformationDialog(
        title = null,
        description = R.string.dialog_must_login_description_text,
        buttonText = R.string.dialog_must_login_button_text,
        onDismiss = {
            navigation.popBackStack()
            navigation.popBackStack()
        },
        onConfirm = {
            navigation.navigate(Screen.LoginRoute.route) {
                popUpTo(Screen.Profile.route) { inclusive = true }
            }
        },
    )
}
