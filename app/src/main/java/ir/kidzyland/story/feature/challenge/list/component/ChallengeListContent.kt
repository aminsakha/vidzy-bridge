package ir.kidzyland.story.feature.challenge.list.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.story.R

@Composable
internal fun ChallengeListContent(
    challenges: LazyPagingItems<Challenge>,
    onRetry: () -> Unit,
    onChallengeClick: (Long) -> Unit,
) {
    val snapshot = challenges.itemSnapshotList
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "intro", contentType = "intro", span = { GridItemSpan(maxLineSpan) }) {
            ChallengeListIntro()
        }
        items(
            count = snapshot.size,
            key = { index -> "challenge-${snapshot[index]?.entityId}-$index" },
            contentType = { index -> if (snapshot[index]?.expired == true) "expired" else "active" },
            span = { index -> GridItemSpan(if (snapshot[index]?.expired == true) 1 else maxLineSpan) },
        ) { index ->
            if (index < challenges.itemCount) challenges[index]?.let { challenge ->
                ChallengeCard(challenge, onClick = { onChallengeClick(challenge.entityId) })
            }
        }
        if (snapshot.isEmpty() && challenges.loadState.refresh is LoadState.NotLoading) {
            item(key = "empty", contentType = "empty", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.challenge_list_empty),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    color = ParandeTheme.colors.textOnSurface,
                    style = ParandeTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
        when (challenges.loadState.append) {
            LoadState.Loading -> item(
                key = "append-loading",
                contentType = "loading",
                span = { GridItemSpan(maxLineSpan) },
            ) { ChallengeListLoading(Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)) }

            is LoadState.Error -> item(
                key = "append-error", contentType = "error", span = { GridItemSpan(maxLineSpan) },
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ParandeButton(
                        text = stringResource(R.string.categories_retry),
                        onClick = onRetry,
                        trailingIcon = ir.kidzyland.core.ui.R.drawable.ic_parande_retry,
                    )
                }
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
internal fun ChallengeListLoading(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        ParandeLoadingIndicator(Modifier.size(48.dp), showContainer = true)
    }
}

@Composable
private fun ChallengeListIntro() {
    val colors = ParandeTheme.colors
    val title = ParandeTheme.typography.titleMedium.toSpanStyle().copy(color = colors.textBrand)
    val lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Top, LineHeightStyle.Trim.None)
    val introTitle = stringResource(R.string.challenge_list_intro_title)
    val introDescription = stringResource(R.string.challenge_list_intro_description)
    val introFooter = stringResource(R.string.challenge_list_intro_footer)
    val text = buildAnnotatedString {
        withStyle(ParagraphStyle(lineHeight = 29.sp, lineHeightStyle = lineHeightStyle)) {
            withStyle(title) {
                append(introTitle)
                append('\n')
            }
        }
        withStyle(ParagraphStyle(lineHeight = 32.sp, lineHeightStyle = lineHeightStyle)) {
            withStyle(SpanStyle(color = colors.textOnSurface)) {
                append(introDescription)
                append('\n')
            }
        }
        withStyle(ParagraphStyle(lineHeight = 20.sp, lineHeightStyle = lineHeightStyle)) {
            append(introFooter)
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(147.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = ParandeTheme.typography.labelTiny,
            color = colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(7.dp))
    }
}
