package ir.vidzy.tv.subscription.qrCode.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.qrose.options.QrBallShape
import io.github.alexzhirkevich.qrose.options.QrFrameShape
import io.github.alexzhirkevich.qrose.options.QrPixelShape
import io.github.alexzhirkevich.qrose.options.circle
import io.github.alexzhirkevich.qrose.options.roundCorners
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun QrCodeGenerator(url: String, isProblem: Boolean = false) {
    val qrcodePainter: Painter =
        rememberQrCodePainter(url) {
            shapes {
                ball = QrBallShape.circle()
                darkPixel = QrPixelShape.roundCorners()
                frame = QrFrameShape.roundCorners(.25f)
            }
        }
    if (!isProblem)
        Image(
            painter = qrcodePainter,
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .aspectRatio(1f),
        )
    else
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
            Image(
                painter = qrcodePainter,
                contentDescription = null,
                modifier = Modifier
                    .size(120.dp)
                    .aspectRatio(1f)
                    .blur(4.dp),
            )

            Text(
                "مشکلی در نمایش qr code به وجود اومده!",
                style = VidzyTheme.typography.bodyMedium,
                color = VidzyTheme.colors.textOnPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
}
