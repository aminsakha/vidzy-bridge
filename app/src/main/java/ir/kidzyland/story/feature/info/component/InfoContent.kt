package ir.kidzyland.story.feature.info.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.info.InfoContract

internal const val INFO_ILLUSTRATION_ASPECT_RATIO = 360f / 257f

@Composable
internal fun InfoBody(
    state: InfoContract.State,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> ParandeLoadingIndicator()
            state.errorMessage != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = state.errorMessage.asString(),
                        style = ParandeTheme.typography.bodyMedium,
                        color = ParandeTheme.colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                    ParandeButton(
                        text = stringResource(R.string.info_retry),
                        onClick = onRetryClick,
                        size = ParandeButtonSize.Small,
                    )
                }
            }

            else -> InfoContent(content = state.content)
        }
    }
}

@Composable
private fun InfoContent(content: String) {
    val textColor = ParandeTheme.colors.textOnSurface
    val annotatedContent =
        remember(content, textColor) {
            AnnotatedString.fromHtml(
                htmlString = content,
                linkStyles =
                    TextLinkStyles(
                        style =
                            SpanStyle(
                                color = textColor,
                                textDecoration = TextDecoration.Underline,
                            )
                    ),
            )
        }

    Text(
        text = annotatedContent,
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        style = ParandeTheme.typography.bodyMedium,
        color = textColor,
        textAlign = TextAlign.Right,
    )
}
