package ir.kidzyland.story.feature.challenge.detail.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.detail.ChallengeDetailContract
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailStatus
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailUiModel

@Composable
internal fun ColumnScope.ChallengeDetailContent(
    detail: ChallengeDetailUiModel,
    onAction: (ChallengeDetailContract.Action) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(top = 24.dp).animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ChallengeDetailHeader(detail)
        Column(
            modifier = Modifier.padding(top = if (detail.status == ChallengeDetailStatus.Ended) 8.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (detail.rules.isNotBlank()) {
                Text(
                    detail.rules,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    style = ParandeTheme.typography.bodyMedium,
                    color = ParandeTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                )
            }
            if (detail.stories.isNotEmpty()) {
                ChallengeDetailStories(detail.stories, onAction)
            }
        }
        Column(
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(
                visible = detail.status == ChallengeDetailStatus.Active,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Text(
                    stringResource(R.string.challenge_detail_ready),
                    modifier = Modifier.fillMaxWidth(),
                    style = ParandeTheme.typography.bodyMedium,
                    color = ParandeTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                )
            }
            if (detail.status == ChallengeDetailStatus.Upcoming && detail.startsAt > 0L) {
                ChallengeCountdown(detail.startsAt) { onAction(ChallengeDetailContract.Action.CountdownFinished) }
            }
            ChallengeDetailActions(detail, onAction)
        }
    }
    Spacer(Modifier.height(45.dp))
    Spacer(Modifier.weight(1f))
    Image(
        painterResource(R.drawable.challenge_detail_footer),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth(),
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.BottomCenter,
    )
}

@Composable
private fun ChallengeDetailHeader(detail: ChallengeDetailUiModel) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(10.dp)
    when (detail.status) {
        ChallengeDetailStatus.Upcoming, ChallengeDetailStatus.Active -> Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (detail.prize.isNotBlank()) {
                Text(
                    text = when {
                        detail.status == ChallengeDetailStatus.Upcoming -> stringResource(R.string.challenge_detail_prize_upcoming, detail.prize)
                        detail.endDate.isNotEmpty() -> stringResource(R.string.challenge_detail_prize_deadline, detail.prize, detail.endDate)
                        else -> detail.prize
                    },
                    modifier = Modifier.fillMaxWidth().background(colors.brandPrimary, shape).padding(16.dp),
                    style = if (detail.status == ChallengeDetailStatus.Active) ParandeTheme.typography.titleSmall
                    else ParandeTheme.typography.bodyLarge,
                    color = colors.onBrandPrimary,
                    textAlign = TextAlign.Center,
                )
            }
            if (detail.status == ChallengeDetailStatus.Upcoming) {
                Text(
                    stringResource(R.string.challenge_detail_coming),
                    style = ParandeTheme.typography.titleSmall,
                    color = colors.textBrand,
                    textAlign = TextAlign.Center,
                )
            }
        }
        ChallengeDetailStatus.Participated, ChallengeDetailStatus.Ended -> Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().background(colors.borderDefault, shape).padding(bottom = 1.dp)
                    .background(colors.primaryContainer, shape).border(1.dp, colors.borderDefault, shape).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(if (detail.status == ChallengeDetailStatus.Ended) R.string.challenge_detail_ended
                    else R.string.challenge_detail_participated),
                    style = ParandeTheme.typography.bodyLarge,
                    color = colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                if (detail.status == ChallengeDetailStatus.Participated) {
                    Text(
                        stringResource(R.string.challenge_detail_good_luck),
                        style = ParandeTheme.typography.bodyMedium,
                        color = colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (detail.status == ChallengeDetailStatus.Participated && detail.announcementDate.isNotEmpty()) {
                Text(
                    stringResource(R.string.challenge_detail_announcement, detail.announcementDate),
                    style = ParandeTheme.typography.titleMedium,
                    color = colors.textBrand,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ChallengeDetailActions(
    detail: ChallengeDetailUiModel,
    onAction: (ChallengeDetailContract.Action) -> Unit,
) {
    val showStart = detail.status == ChallengeDetailStatus.Upcoming || detail.status == ChallengeDetailStatus.Active
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (showStart) {
            ParandeButton(
                text = stringResource(R.string.challenge_detail_start),
                onClick = rememberParandeClickAfterPress({ onAction(ChallengeDetailContract.Action.StartClicked) }),
                enabled = detail.status == ChallengeDetailStatus.Active,
                modifier = Modifier.weight(173f),
            )
        }
        ParandeButton(
            text = stringResource(R.string.challenge_detail_winners),
            onClick = rememberParandeClickAfterPress({ onAction(ChallengeDetailContract.Action.WinnersClicked) }),
            enabled = detail.showWinners && detail.winnersUrl != null,
            color = if (detail.status == ChallengeDetailStatus.Ended) ParandeButtonColor.Secondary
            else ParandeButtonColor.Primary,
            modifier = Modifier.weight(if (showStart) 123f else 1f),
        )
    }
}
