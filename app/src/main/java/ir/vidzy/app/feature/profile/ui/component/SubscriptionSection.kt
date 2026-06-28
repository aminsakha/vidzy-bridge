package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.SubscriptionState

@Composable
internal fun SubscriptionSection(
    subscriptionState: SubscriptionState,
    onAction: (Action) -> Unit,
) {
    Crossfade(
        targetState = subscriptionState.toSubscriptionContentState(),
        label = "ProfileSubscriptionState",
    ) { subscriptionContentState ->
        when (subscriptionContentState) {
            SubscriptionContentState.Hidden -> Unit
            SubscriptionContentState.WithoutSubscription ->
                WithoutSubscriptionCard(onClick = { onAction(Action.BuySubscriptionClicked) })
            SubscriptionContentState.Active ->
                (subscriptionState as? SubscriptionState.Active)?.let { subscription ->
                    ActiveSubscriptionCard(subscription)
                }
            SubscriptionContentState.ZypodCollaboration -> ZypodSubscriptionCard()
        }
    }
}

private enum class SubscriptionContentState {
    Hidden,
    WithoutSubscription,
    Active,
    ZypodCollaboration,
}

private fun SubscriptionState.toSubscriptionContentState(): SubscriptionContentState =
    when (this) {
        SubscriptionState.Hidden -> SubscriptionContentState.Hidden
        SubscriptionState.WithoutSubscription -> SubscriptionContentState.WithoutSubscription
        is SubscriptionState.Active -> SubscriptionContentState.Active
        SubscriptionState.ZypodCollaboration -> SubscriptionContentState.ZypodCollaboration
    }

@Composable
private fun WithoutSubscriptionCard(onClick: () -> Unit) {
    VidzySurface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(108.dp),
        elevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.dialog_update_profile_no_subscription),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textOnSurface,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            VidzyButton(
                text = stringResource(R.string.dialog_update_buy_subscription),
                onClick = onClick,
                style = VidzyButtonStyle.Text.Filled.Secondary,
                buttonSpec = VidzyButtonSpec.Medium,
                buttonWidth = 312.dp,
            )
        }
    }
}

@Composable
private fun ActiveSubscriptionCard(subscription: SubscriptionState.Active) {
    VidzySurface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(108.dp),
        elevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subscription.name,
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.textBrand,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.profile_activity_subscription_status_active),
                    style =
                        VidzyTheme.typography.paragraphSmall.copy(
                            color = VidzyTheme.colors.brandSecondary,
                            fontWeight = FontWeight.Bold,
                        ),
                )
            }

            ProfileCountdownTimer(remainingTime = subscription.remainingTime)
        }
    }
}

@Composable
private fun ZypodSubscriptionCard() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ZypodBanner()
        ZypodFreeSubscriptionCard()
    }
}

@Composable
private fun ZypodBanner() {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(shape)
                .background(VidzyTheme.colors.brandPrimary)
                .border(1.dp, VidzyTheme.colors.borderVariant, shape)
                .padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.profile_fragment_zypod_collaboration),
            style =
                VidzyTheme.typography.paragraphSmall.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                ),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        Image(
            painter = painterResource(R.mipmap.zypod_collaboration_image),
            contentDescription = null,
            modifier = Modifier.size(112.dp),
        )
    }
}

@Composable
private fun ZypodFreeSubscriptionCard() {
    VidzySurface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(54.dp),
        elevation = 2.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_activity_free_zypod_subscription),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Medium,
                    ),
            )
            Text(
                text = stringResource(R.string.profile_activity_subscription_status_active),
                style =
                    VidzyTheme.typography.paragraphSmall.copy(
                        color = VidzyTheme.colors.brandSecondary,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        }
    }
}
