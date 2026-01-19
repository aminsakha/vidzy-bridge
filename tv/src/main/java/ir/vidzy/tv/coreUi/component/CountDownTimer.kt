package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.AppTextStyles

@Composable
fun CountDownTimer(
    isProfileScreen: Boolean = true,
    subsName: String?,
    timer: Long,
    modifier: Modifier = Modifier,
    onBuySubscription: () -> Unit
) {
    BaseCard(
        modifier = modifier
            .fillMaxWidth(0.5f)
            .height(150.dp)
    ) {

        Column(
            Modifier.fillMaxSize()
        ) {

            subsName?.let {
                UserWithSubscription(
                    subsName = it,
                    timer = timer
                )
            } ?: run {
                if (isProfileScreen)
                    UserWithoutSubscription { onBuySubscription() }
            }
        }
    }
}

@Composable
fun UserWithSubscription(subsName: String, timer: Long) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = subsName,
            style = AppTextStyles.textPurpleBold
        )

        BaseCountDownTimer(timer)

    }
}

@Composable
fun UserWithoutSubscription(onBuySubscription: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(R.string.profile_download_see_free_video_text),
            style = AppTextStyles.textPurple
        )

        YellowButton(
            text = R.string.profile_buy_subscription_Button_text,
            modifier = Modifier
                .fillMaxWidth(0.90f)
        ) {
            onBuySubscription()
        }
    }
}