package ir.kidzyland.core.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun VidzyBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
) {
    val colors = VidzyTheme.colors
    val resolvedContainerColor =
        if (containerColor == Color.Unspecified) colors.brandPrimary else containerColor
    val resolvedContentColor =
        if (contentColor == Color.Unspecified) colors.textOnPrimary else contentColor
    val resolvedBorderColor =
        if (borderColor == Color.Unspecified) colors.borderDivider else borderColor

    Box(
        modifier =
            modifier
                .border(
                    width = 1.dp,
                    color = resolvedBorderColor,
                    shape = RoundedCornerShape(999.dp),
                )
                .background(color = resolvedContainerColor, shape = RoundedCornerShape(999.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = VidzyTheme.typography.label, color = resolvedContentColor)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = VidzyTheme.typography.titleLarge,
        color = VidzyTheme.colors.textOnPrimary,
    )
}

@Composable
private fun VidzyDesignSystemPlayground() {
    val colors = VidzyTheme.colors
    val typography = VidzyTheme.typography

    Column(
        modifier =
            Modifier.fillMaxWidth()
                .background(colors.surfaceBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionTitle("ترکیب رنگی بج")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VidzyBadge(text = "اصلی")
            VidzyBadge(
                text = "ثانویه",
                containerColor = colors.brandSecondary,
                contentColor = colors.textOnSurface,
                borderColor = colors.borderDefault,
            )
            VidzyBadge(
                text = "برند",
                containerColor = colors.textBrand,
                contentColor = colors.textOnPrimary,
                borderColor = colors.borderDivider,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VidzyBadge(
                text = "کارت",
                containerColor = colors.surfaceCard,
                contentColor = colors.textOnSurface,
                borderColor = colors.borderDefault,
            )
            VidzyBadge(
                text = "غیرفعال",
                containerColor = colors.surfaceDisable,
                contentColor = colors.textDisable,
                borderColor = colors.borderDivider,
            )
            VidzyBadge(
                text = "متن فرعی",
                containerColor = colors.surfaceCard,
                contentColor = colors.textOnSurfaceVariant,
                borderColor = colors.borderDivider,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VidzyBadge(
                text = "موفق",
                containerColor = colors.success,
                contentColor = colors.textOnPrimary,
                borderColor = colors.success,
            )
            VidzyBadge(
                text = "خطا",
                containerColor = colors.error,
                contentColor = colors.textOnPrimary,
                borderColor = colors.error,
            )
            VidzyBadge(
                text = "هشدار",
                containerColor = colors.warning,
                contentColor = colors.textOnSurface,
                borderColor = colors.warning,
            )
        }

        SectionTitle("نمونه تایپوگرافی")
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("لیبل نمونه", style = typography.label, color = colors.textOnSurface)
            Text("عنوان بزرگ", style = typography.titleLarge, color = colors.textOnSurface)
            Text("عنوان متوسط", style = typography.titleMedium, color = colors.textOnSurface)
            Text("دکمه غول", style = typography.buttonGiant, color = colors.textBrand)
            Text("دکمه بزرگ", style = typography.buttonLarge, color = colors.textOnSurface)
            Text("دکمه متوسط", style = typography.buttonMedium, color = colors.textOnSurface)
            Text("دکمه کوچک", style = typography.buttonSmall, color = colors.textOnSurfaceVariant)
            Text("پاراگراف بزرگ", style = typography.paragraphLarge, color = colors.textOnSurface)
            Text("پاراگراف متوسط", style = typography.paragraphMedium, color = colors.textOnSurface)
            Text(
                "پاراگراف کوچک",
                style = typography.paragraphSmall,
                color = colors.textOnSurfaceVariant,
            )
            Text("بدنه بزرگ", style = typography.bodyLarge, color = colors.textOnSurface)
            Text("بدنه متوسط", style = typography.bodyMedium, color = colors.textOnSurface)
            Text("بدنه کوچک", style = typography.bodySmall, color = colors.textOnSurfaceVariant)
            Text("منو بزرگ", style = typography.menuLarge, color = colors.textOnSurface)
            Text("منو متوسط", style = typography.menuMedium, color = colors.textOnSurfaceVariant)
        }

        SectionTitle("ترکیبی: متن و بج")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("اشتراک فعال", style = typography.titleMedium, color = colors.textOnSurface)
                VidzyBadge(
                    text = "فعال",
                    containerColor = colors.success,
                    contentColor = colors.textOnPrimary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "هشدار خرید",
                    style = typography.paragraphSmall,
                    color = colors.textOnSurfaceVariant,
                )
                VidzyBadge(
                    text = "نیاز به توجه",
                    containerColor = colors.warning,
                    contentColor = colors.textOnSurface,
                    borderColor = colors.borderDefault,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("وضعیت حساب", style = typography.bodySmall, color = colors.textDisable)
                VidzyBadge(
                    text = "غیرفعال",
                    containerColor = colors.surfaceDisable,
                    contentColor = colors.textDisable,
                    borderColor = colors.borderDivider,
                )
            }
        }
    }
}

@Preview(name = "Vidzy DS Playground", showBackground = true, widthDp = 420, heightDp = 920)
@Composable
private fun VidzyBadgeDesignSystemPreview() {
    ProvideVidzyTheme { VidzyDesignSystemPlayground() }
}
