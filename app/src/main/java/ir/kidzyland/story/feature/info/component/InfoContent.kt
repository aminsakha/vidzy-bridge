package ir.kidzyland.story.feature.info.component

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import ir.kidzyland.core.ui.theme.ParandeTheme

internal const val INFO_ILLUSTRATION_ASPECT_RATIO = 360f / 257f

@Composable
internal fun InfoContent(content: String, modifier: Modifier = Modifier) {
    val textColor = ParandeTheme.colors.textOnSurface
    val annotatedContent =
        remember(content, textColor) {
            AnnotatedString.fromHtml(
                htmlString = content,
                linkStyles =
                    TextLinkStyles(
                        style =
                            SpanStyle(color = textColor, textDecoration = TextDecoration.Underline)
                    ),
            )
        }

    Text(
        text = annotatedContent,
        modifier = modifier.verticalScroll(rememberScrollState()),
        style = ParandeTheme.typography.bodyMedium,
        color = textColor,
        textAlign = TextAlign.Right,
    )
}
