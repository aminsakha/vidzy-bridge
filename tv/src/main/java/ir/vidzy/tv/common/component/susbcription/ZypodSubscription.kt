package ir.vidzy.tv.common.component.susbcription

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R

@Composable
fun ZypodSubscription(modifier: Modifier = Modifier) {
    Box(modifier = modifier
        .fillMaxWidth()
        .aspectRatio(2.3f)) {
        Image(
            painter = painterResource(id = R.mipmap.zypod_collaboration),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.mipmap.zypod_collaboration_image),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = stringResource(R.string.profile_fragment_zypod_collaboration),
                style = VidzyTheme.typography.caption,
                color = VidzyTheme.colors.textOnPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview
@Composable
private fun ZypodSubscriptionPreview() {
    ProvideVidzyTheme { ZypodSubscription() }
}
