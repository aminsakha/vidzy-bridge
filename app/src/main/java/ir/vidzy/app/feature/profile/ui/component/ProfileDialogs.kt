package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.dialog.*
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.DialogState
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.Video

@Composable
internal fun ProfileDialogs(
    dialogState: DialogState?,
    onDismiss: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onRemoveFavouriteConfirm: (Video) -> Unit,
    onSwitchChildConfirm: (Long) -> Unit,
) {
    when (dialogState) {
        DialogState.Logout ->
            ProfileLogoutDialog(
                onDismiss = onDismiss,
                onConfirm = onLogoutConfirm,
            )
        is DialogState.RemoveFavourite ->
            RemoveFavouriteDialog(
                video = dialogState.video,
                onDismiss = onDismiss,
                onConfirm = { onRemoveFavouriteConfirm(dialogState.video) },
            )
        is DialogState.SwitchChild ->
            SwitchChildDialog(
                childName = dialogState.child.name.orEmpty(),
                onDismiss = onDismiss,
                onConfirm = { onSwitchChildConfirm(dialogState.child.ssoId) },
            )
        null -> Unit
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
    video: Video,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val thumbnailShape = RoundedCornerShape(8.dp)
    val thumbnailModel = video.thumbnail.toProfileImageUrl()
    var isThumbnailLoading by remember(thumbnailModel) { mutableStateOf(false) }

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
            AsyncImage(
                model = thumbnailModel,
                contentDescription = video.name,
                modifier =
                    Modifier
                        .size(width = 123.dp, height = 74.dp)
                        .clip(thumbnailShape)
                        .conditional(isThumbnailLoading) { shimmer() },
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                fallback = painterResource(R.drawable.ic_image_placeholder),
                error = painterResource(R.drawable.ic_image_placeholder),
                onLoading = { isThumbnailLoading = true },
                onSuccess = { isThumbnailLoading = false },
                onError = { isThumbnailLoading = false },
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

private fun String?.toProfileImageUrl(): String? =
    takeUnless { it.isNullOrBlank() }?.let(::createImageUrl)

@Composable
private fun SwitchChildDialog(
    childName: String,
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
                            childName,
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
