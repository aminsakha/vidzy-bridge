package ir.kidzyland.story.feature.login.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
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
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(ParandeTheme.colors.surfaceBackground),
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
                onActionOneClick = rememberParandeClickAfterPress(onBackClick),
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
private fun LoginFooter(
    onAboutUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 24.dp),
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
