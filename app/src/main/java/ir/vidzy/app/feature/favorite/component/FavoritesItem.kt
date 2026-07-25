package ir.vidzy.app.feature.favorite.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
fun FavoritesItem(
    modifier: Modifier = Modifier,
    title: String,
    image: String,
    onItemClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Box(
        modifier = modifier
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .shadow(2.dp)
            .border(1.dp, VidzyTheme.colors.borderVariant, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .height(64.dp)
            .clickable { onItemClick() }
    ) {
        OneJarBackground(modifier = Modifier.fillMaxSize())

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.SpaceBetween
        ) {
            VidzyIconButton(
                onClick = { onRemoveClick() },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_download),
                        contentDescription = null
                    )
                },
                style = VidzyButtonStyle.Icon.NoBack,
                modifier = Modifier
            )

            Text(
                text = title,
                style = VidzyTheme.typography.labelSmall,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .fillMaxWidth()
                    .weight(1f)
            )

            AsyncImage(
                model = image,
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .padding(start = 8.dp)
                    .size(56.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun OneJarBackground(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(Color.White)
            .clip(RoundedCornerShape(6.dp))
    ) {

        val ellipseWidth = size.width * 0.42f
        val ellipseHeight = size.height * 2.7f

        drawOval(
            color = Color(0xFFFBF5D8),
            topLeft = Offset(
                x = -ellipseWidth * 0.22f,
                y = -(ellipseHeight - size.height) / 2.1f
            ),
            size = Size(
                ellipseWidth,
                ellipseHeight
            )
        )

        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x33FFF7DA),
                    Color.Transparent
                ),
                center = Offset(
                    x = ellipseWidth * 0.28f,
                    y = size.height / 2
                ),
                radius = ellipseWidth * 0.95f
            ),
            topLeft = Offset(
                x = -ellipseWidth * 0.62f,
                y = -(ellipseHeight - size.height) / 2f
            ),
            size = Size(
                ellipseWidth,
                ellipseHeight
            )
        )
    }
}

@Preview
@Composable
private fun FavoritesItemPreview() {
    ProvideVidzyTheme {
        FavoritesItem(
            title = "tom",
            image = "",
            onItemClick = {},
            onRemoveClick = {}
        )
    }
}