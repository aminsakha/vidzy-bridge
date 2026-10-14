package ir.kidzyland.story.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.dialog.ParandeDialog
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.story.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private fun Context.isNotificationPermissionRequired(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED

internal fun Context.canPostNotifications(): Boolean =
    !isNotificationPermissionRequired() && NotificationManagerCompat.from(this).areNotificationsEnabled()

@Composable
internal fun NotificationPermissionPrompt(
    preferences: StoryPreferences,
    isHomeVisible: Boolean,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showExplanation by rememberSaveable { mutableStateOf(false) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            result ->
            preferences.recordNotificationPermissionResult(result[Manifest.permission.POST_NOTIFICATIONS])
        }

    LaunchedEffect(isHomeVisible, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val permissionRequired = context.isNotificationPermissionRequired()
            if (!isHomeVisible || !permissionRequired) showExplanation = false
            if (isHomeVisible) {
                delay(1_000.milliseconds)
                if (preferences.offerNotificationPermission(context.isNotificationPermissionRequired())) {
                    showExplanation = true
                }
            }
        }
    }

    if (isHomeVisible && showExplanation) {
        NotificationPermissionDialog(
            onConfirm = {
                if (showExplanation) {
                    showExplanation = false
                    if (context.isNotificationPermissionRequired()) {
                        launcher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                    }
                }
            },
            onDismissRequest = { showExplanation = false },
        )
    }
}

@Composable
private fun NotificationPermissionDialog(onConfirm: () -> Unit, onDismissRequest: () -> Unit) {
    ParandeDialog(onDismissRequest = onDismissRequest) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.notification_permission_title),
                style = ParandeTheme.typography.titleMedium,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.notification_permission_message),
                style = ParandeTheme.typography.bodyLarge,
                color = ParandeTheme.colors.textOnSurface,
                textAlign = TextAlign.Center,
            )
            ParandeButton(
                text = stringResource(R.string.notification_permission_confirm),
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
            )
            ParandeButton(
                text = stringResource(R.string.notification_permission_dismiss),
                onClick = onDismissRequest,
                modifier = Modifier.fillMaxWidth(),
                color = ParandeButtonColor.Secondary,
            )
        }
    }
}

@Preview(name = "اجازه اعلان برای والدین", locale = "fa", widthDp = 360, showBackground = true)
@Composable
private fun NotificationPermissionDialogPreview() {
    ProvideParandeTheme { NotificationPermissionDialog(onConfirm = {}, onDismissRequest = {}) }
}
