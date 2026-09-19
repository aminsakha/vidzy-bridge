package ir.kidzyland.story.feature.login.component

import androidx.annotation.StringRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.components.topbar.ParandeTopBarStyle
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun LoginScreenScaffold(
    onBackClick: () -> Unit,
    onAboutUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier,
    showInformationCard: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier =
                Modifier.weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandeTopBar(
                style = ParandeTopBarStyle.Clear,
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick = onBackClick,
            )
            Spacer(Modifier.height(24.dp))
            content()

            if (showInformationCard) {
                Spacer(Modifier.height(24.dp))
                LoginInformationCard()
            }
        }

        LoginFooter(
            onAboutUsClick = onAboutUsClick,
            onPrivacyPolicyClick = onPrivacyPolicyClick,
        )
    }
}

@Composable
internal fun LoginCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val borderColor = ParandeTheme.colors.borderDefault

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ParandeTheme.colors.surface)
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                .drawBehind {
                    drawLine(
                        color = borderColor,
                        start = androidx.compose.ui.geometry.Offset(10.dp.toPx(), size.height - 0.5.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 10.dp.toPx(), size.height - 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun LoginInformationCard() {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .height(272.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ParandeTheme.colors.surfaceContainer)
                .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(10.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.login_info_title),
            style = ParandeTheme.typography.titleLarge,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.login_info_description),
            modifier = Modifier.padding(horizontal = 24.dp),
            style = ParandeTheme.typography.paragraphLarge,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.hands),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(116.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
        )
    }
}

@Composable
private fun LoginFooter(
    onAboutUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LoginFooterLink(textRes = R.string.login_about, onClick = onAboutUsClick)
        LoginFooterLink(textRes = R.string.login_privacy, onClick = onPrivacyPolicyClick)
    }
}

@Composable
private fun LoginFooterLink(
    @StringRes textRes: Int,
    onClick: () -> Unit,
) {
    ParandeButton(
        text = stringResource(textRes),
        onClick = onClick,
        style = ParandeButtonStyle.Text,
        color = ParandeButtonColor.Primary,
        size = ParandeButtonSize.Medium,
    )
}
