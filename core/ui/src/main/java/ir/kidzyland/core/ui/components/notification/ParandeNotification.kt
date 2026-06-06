package ir.kidzyland.core.ui.components.notification

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeNotificationSize(val width: Dp) {
    Small(width = 400.dp),
    Medium(width = 656.dp),
}

@Composable
fun ParandeNotification(
    text: String,
    modifier: Modifier = Modifier,
    size: ParandeNotificationSize = ParandeNotificationSize.Small,
    @DrawableRes actionIcon: Int? = R.drawable.notif_star,
) {
    val colors = ParandeTheme.colors
    val outerShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(10.dp)

    Box(
        modifier =
            modifier
                .width(size.width)
                .height(60.dp)
                .clip(outerShape)
                .background(colors.brandSecondary, outerShape)
                .padding(3.dp)
                .clip(innerShape)
                .background(
                    Brush.verticalGradient(
                        colorStops =
                            arrayOf(
                                0.26969f to colors.surfaceCard,
                                0.98708f to colors.surfaceVariant,
                            )
                    ),
                    innerShape,
                )
                .border(3.dp, colors.borderDivider, innerShape),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (actionIcon == null) {
                        0.dp
                    } else {
                        when (size) {
                            ParandeNotificationSize.Small -> 11.dp
                            ParandeNotificationSize.Medium -> 21.dp
                        }
                    },
                ),
            horizontalArrangement =
                if (actionIcon == null) {
                    Arrangement.Center
                } else {
                    if (size == ParandeNotificationSize.Small)
                        Arrangement.spacedBy(
                            16.dp,
                            Alignment.CenterHorizontally,
                        )
                    else
                        Arrangement.Center
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actionIcon?.let { icon ->
                NotificationAction(
                    icon = icon,
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                modifier = Modifier.width(292.dp),
                text = text,
                style =
                    ParandeTheme.typography.titleMedium.copy(
                        color = colors.textOnPrimary,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun NotificationAction(@DrawableRes icon: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            modifier = Modifier.size(32.dp),
            painter = painterResource(icon),
            contentDescription = "",
        )
        Spacer(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(40.dp)
                    .background(ParandeTheme.colors.borderDivider)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 700, heightDp = 340)
@Composable
private fun ParandeNotificationLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                size = ParandeNotificationSize.Small,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                actionIcon = null,
                size = ParandeNotificationSize.Small,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                size = ParandeNotificationSize.Medium,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                actionIcon = null,
                size = ParandeNotificationSize.Medium,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 700, heightDp = 340)
@Composable
private fun ParandeNotificationDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                size = ParandeNotificationSize.Small,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                actionIcon = null,
                size = ParandeNotificationSize.Small,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                size = ParandeNotificationSize.Medium,
            )
            ParandeNotification(
                text = "رفت تو لیست قصه هایی که دوست داری",
                actionIcon = null,
                size = ParandeNotificationSize.Medium,
            )
        }
    }
}
