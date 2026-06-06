package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.vidzy.tv.profile.components.UserWithSubscription
import ir.vidzy.tv.profile.components.UserWithoutSubscription
import ir.vidzy.tv.profile.components.ZypodSubscription

@Composable
fun CountDownTimer(
    modifier: Modifier = Modifier,
    isAuthorized: Boolean,
    isProfileScreen: Boolean = true,
    subsName: String?,
    timer: Long,
    onBuySubscription: () -> Unit,
) {
    BaseCard(modifier = modifier.fillMaxWidth(0.5f).height(if (isAuthorized) 180.dp else 150.dp)) {
        Column(Modifier.fillMaxSize()) {
            if (isAuthorized) ZypodSubscription()
            else
                subsName?.let { UserWithSubscription(subsName = it, timer = timer) }
                    ?: run { if (isProfileScreen) UserWithoutSubscription { onBuySubscription() } }
        }
    }
}
