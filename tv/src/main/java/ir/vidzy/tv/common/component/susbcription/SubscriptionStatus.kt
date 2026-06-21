package ir.vidzy.tv.common.component.susbcription

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize

@Composable
fun SubscriptionStatus(
    modifier: Modifier = Modifier,
    isAuthorized: Boolean,
    isProfileScreen: Boolean = true,
    subsName: String?,
    timer: Long,
    onBuySubscription: () -> Unit,
) {
    VidzyDialog(
        modifier = modifier
            .fillMaxWidth(0.5f)
            .height(if (isAuthorized) 180.dp else 150.dp),
        size = VidzyDialogSize.Small,
    ) {
        Column(Modifier.fillMaxSize()) {
            if (isAuthorized) ZypodSubscription()
            else
                subsName?.let { UserWithSubscription(subsName = it, timer = timer) }
                    ?: run { if (isProfileScreen) UserWithoutSubscription { onBuySubscription() } }
        }
    }
}

@Preview
@Composable
private fun SubscriptionStatusPreview() {
    SubscriptionStatus(
        modifier = Modifier.width(500.dp),
        isAuthorized = false,
        isProfileScreen = false,
        subsName = "اشتراک یک ماهه",
        timer = 12445353456234,
        onBuySubscription = {},
    )
}
