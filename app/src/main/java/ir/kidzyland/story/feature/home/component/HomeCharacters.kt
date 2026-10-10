package ir.kidzyland.story.feature.home.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.feature.home.HomeContract
import ir.kidzyland.story.feature.home.model.CharacterUiModel

@Composable
internal fun HomeCharacters(state: HomeContract.State, onAction: (HomeContract.Action) -> Unit) {
    Crossfade(
        targetState = when {
            state.isCharactersLoading -> HomeSectionState.Loading
            state.charactersError != null -> HomeSectionState.Error
            else -> HomeSectionState.Content
        },
        modifier = Modifier.fillMaxWidth().height(98.dp),
        label = "HomeCharacters",
    ) { sectionState ->
        when (sectionState) {
            HomeSectionState.Loading -> LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(7, key = { it }) { HomeCharacterCard(isLoading = true) }
            }
            HomeSectionState.Error -> Box(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                HomeSectionError(message = state.charactersError) {
                    onAction(HomeContract.Action.CharactersRetryClicked)
                }
            }
            HomeSectionState.Content -> LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(state.characters, key = CharacterUiModel::id) { character ->
                    HomeCharacterCard(character)
                }
            }
        }
    }
}

@Composable
private fun HomeCharacterCard(character: CharacterUiModel? = null, isLoading: Boolean = false) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.size(109.dp, 98.dp).background(ParandeTheme.colors.borderDefault, shape),
    ) {
        Box(
            Modifier.fillMaxSize().padding(bottom = 1.dp).clip(shape)
                .background(ParandeTheme.colors.surfaceDisable)
                .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                HomeCardShimmer()
            } else {
                Column(
                    Modifier.width(69.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    SubcomposeAsyncImage(
                        model = character?.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(42.dp, 48.dp),
                        contentScale = ContentScale.Fit,
                        loading = { HomeCardShimmer() },
                        error = { Box(Modifier.fillMaxSize()) },
                    )
                    Text(
                        character?.name.orEmpty(),
                        modifier = Modifier.fillMaxWidth().basicMarquee(),
                        style = ParandeTheme.typography.overlineMedium,
                        color = ParandeTheme.colors.textOnSurface,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
