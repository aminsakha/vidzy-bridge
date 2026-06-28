package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action

@Composable
internal fun MustLoginContent(onAction: (Action) -> Unit) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        VidzySurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.layout_must_login_description),
                    style =
                        VidzyTheme.typography.paragraphLarge.copy(
                            color = VidzyTheme.colors.textOnSurface,
                            textAlign = TextAlign.Center,
                        ),
                )
                VidzyButton(
                    text = stringResource(R.string.layout_login_register_or_login),
                    onClick = { onAction(Action.LoginClicked) },
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                )
            }
        }
    }
}
