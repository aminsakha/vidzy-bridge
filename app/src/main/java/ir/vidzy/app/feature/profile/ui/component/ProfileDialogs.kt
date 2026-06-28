package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.dialog.*
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.DialogState

@Composable
internal fun ProfileDialogs(
    dialogState: DialogState?,
    onAction: (Action) -> Unit,
) {
    when (dialogState) {
        DialogState.MoreOptions ->
            ProfileMoreOptionsDialog(
                onDismiss = { onAction(Action.DialogDismissed) },
                onAboutClick = { onAction(Action.AboutClicked) },
                onPrivacyClick = { onAction(Action.PrivacyClicked) },
                onLogoutClick = { onAction(Action.LogoutClicked) },
            )
        DialogState.Logout ->
            ProfileLogoutDialog(
                onDismiss = { onAction(Action.DialogDismissed) },
                onConfirm = { onAction(Action.LogoutConfirmed) },
            )
        is DialogState.RemoveFavourite ->
            RemoveFavouriteDialog(
                dialogState = dialogState,
                onDismiss = { onAction(Action.DialogDismissed) },
                onConfirm = { onAction(Action.RemoveFavouriteConfirmed(dialogState.video)) },
            )
        is DialogState.SwitchChild ->
            SwitchChildDialog(
                dialogState = dialogState,
                onDismiss = { onAction(Action.DialogDismissed) },
                onConfirm = { onAction(Action.SwitchChildConfirmed(dialogState.child.ssoId)) },
            )
        null -> Unit
    }
}

@Composable
private fun ProfileMoreOptionsDialog(
    onDismiss: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    VidzyDialog(
        size = VidzyDialogSize.Medium,
        sizeMode = DialogSizeMode.WrapHeight,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            DialogCloseButton(onDismiss = onDismiss)
            MoreOptionRow(
                iconRes = R.drawable.ic_about_us,
                text = stringResource(R.string.login_about_page),
                onClick = onAboutClick,
            )
            MoreOptionRow(
                iconRes = R.drawable.ic_privacy,
                text = stringResource(R.string.login_privacy),
                onClick = onPrivacyClick,
            )
            MoreOptionRow(
                iconRes = R.drawable.ic_logout,
                text = stringResource(R.string.activity_profile_log_out_title),
                onClick = onLogoutClick,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MoreOptionRow(
    iconRes: Int,
    text: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
        )
        Text(
            text = text,
            style =
                VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontWeight = FontWeight.Bold,
                ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileLogoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    VidzyDialog(
        size = VidzyDialogSize.Medium,
        sizeMode = DialogSizeMode.WrapHeight,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DialogCloseButton(onDismiss = onDismiss)
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.dialog_logout_message),
                style =
                    VidzyTheme.typography.titleMedium.copy(
                        color = VidzyTheme.colors.textBrand,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
            )
            Image(
                painter = painterResource(R.drawable.bg_log_out_dialog),
                contentDescription = null,
                modifier =
                    Modifier
                        .padding(top = 16.dp)
                        .size(112.dp),
            )
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VidzyButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.activity_profile_log_out_title),
                    onClick = onConfirm,
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                    leadingIcon = {
                        Image(
                            painter = painterResource(R.drawable.ic_logout),
                            contentDescription = null,
                        )
                    },
                )
                VidzyButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.dialog_remember_me_btn),
                    onClick = onDismiss,
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                )
            }
        }
    }
}

@Composable
private fun RemoveFavouriteDialog(
    dialogState: DialogState.RemoveFavourite,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    VidzyDialog(
        size = VidzyDialogSize.Medium,
        sizeMode = DialogSizeMode.WrapHeight,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DialogCloseButton(onDismiss = onDismiss)
            VideoThumbnailImage(
                imageHash = dialogState.video.thumbnail,
                contentDescription = dialogState.video.name,
                modifier = Modifier.size(width = 123.dp, height = 74.dp),
            )
            Text(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                text = stringResource(R.string.activity_favourites_un_fav_description),
                style =
                    VidzyTheme.typography.titleMedium.copy(
                        color = VidzyTheme.colors.textBrand,
                        textAlign = TextAlign.Center,
                    ),
            )
            VidzyButton(
                modifier = Modifier.padding(top = 24.dp),
                text = stringResource(R.string.activity_favourites_confirm_remove),
                onClick = onConfirm,
                style = VidzyButtonStyle.Text.Filled.Primary,
                buttonSpec = VidzyButtonSpec.Medium,
            )
        }
    }
}

@Composable
private fun SwitchChildDialog(
    dialogState: DialogState.SwitchChild,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    VidzyDialog(
        size = VidzyDialogSize.Small,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DialogCloseButton(onDismiss = onDismiss)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text =
                        stringResource(
                            R.string.activity_profile_switch_children_confirm,
                            dialogState.child.name.orEmpty(),
                        ),
                    style =
                        VidzyTheme.typography.titleMedium.copy(
                            color = VidzyTheme.colors.textBrand,
                            textAlign = TextAlign.Center,
                        ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VidzyButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.button_cancel_text),
                    onClick = onDismiss,
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                )
                VidzyButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.button_confirm_text),
                    onClick = onConfirm,
                    style = VidzyButtonStyle.Text.Filled.Primary,
                    buttonSpec = VidzyButtonSpec.Medium,
                )
            }
        }
    }
}

@Composable
private fun DialogCloseButton(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_close_purple),
            contentDescription = null,
            modifier =
                Modifier
                    .size(32.dp)
                    .clickable(onClick = onDismiss),
        )
    }
}
