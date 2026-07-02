package ir.vidzy.app.feature.subscriptions.subscriptionplans.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun ZypodCollaborationDialog(onDismiss: () -> Unit) {
    VidzyCommonDialog(
        size = VidzyDialogSize.Medium,
        sizeMode = DialogSizeMode.Fixed,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.profile_fragment_zypod_collaboration),
                style = VidzyTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Image(
                painter = painterResource(id = R.mipmap.zypod_collaboration_image),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(235.2.dp)
                    .height(224.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Preview
@Composable
private fun ZypodCollaborationDialogPreview() {
    ProvideVidzyTheme {
        ZypodCollaborationDialog {}
    }
}