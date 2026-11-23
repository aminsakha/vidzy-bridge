package ir.kidzyland.story.feature.home.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.button.rememberParandePressOffset
import ir.kidzyland.core.ui.components.error.ParandeSectionError
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.story.feature.home.HomeContract
import kotlin.math.roundToInt

@Composable
internal fun HomeCharacters(state: HomeContract.State, onAction: (HomeContract.Action) -> Unit) {
    Crossfade(
        targetState = when {
            state.isCharactersLoading -> HomeSectionState.Loading
            state.charactersError != null -> HomeSectionState.Error
            else -> HomeSectionState.Content
        },
        modifier = Modifier.fillMaxWidth(),
        label = "HomeCharacters",
    ) { sectionState ->
        when (sectionState) {
            HomeSectionState.Loading -> LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                items(7, key = { it }) { HomeCharacterCard(isLoading = true) }
            }
            HomeSectionState.Error -> ParandeSectionError(
                onRetryClick = { onAction(HomeContract.Action.CharactersRetryClicked) },
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            HomeSectionState.Content -> LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                itemsIndexed(
                    state.characters,
                    key = { index, character -> "${character.entityId}-$index" },
                ) { _, character ->
                    HomeCharacterCard(character, onClick = {
                        onAction(HomeContract.Action.CharacterClicked(character.entityId, character.name))
                    })
                }
            }
        }
    }
}

@Composable
private fun HomeCharacterCard(
    character: StoryCharacter? = null,
    isLoading: Boolean = false,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressOffset = rememberParandePressOffset(interactionSource, 1.dp)
    val clickAfterPress = rememberParandeClickAfterPress(onClick, enabled = character != null && !isLoading)
    var isImageLoading by remember(character?.imageUrl) {
        mutableStateOf(character?.imageUrl != null)
    }
    Box(Modifier.width(109.dp).heightIn(min = 122.dp)
        .clickable(enabled = character != null && !isLoading,
            interactionSource = interactionSource, indication = null, role = Role.Button, onClick = clickAfterPress)) {
        Box(
            Modifier.align(Alignment.BottomCenter).size(109.dp, 98.dp)
                .background(ParandeTheme.colors.borderDefault, shape)
                .padding(bottom = 1.dp)
                .offset { IntOffset(0, pressOffset.value.roundToInt()) }.clip(shape)
                .background(ParandeTheme.colors.surfaceDisable)
                .border(1.dp, ParandeTheme.colors.borderDefault, shape),
        ) {
            if (isLoading || isImageLoading) HomeCardShimmer()
        }
        Column(
            Modifier.align(Alignment.BottomCenter)
                .offset { IntOffset(0, pressOffset.value.roundToInt()) }
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (isLoading) {
                Spacer(Modifier.size(70.dp, 80.dp))
            } else {
                SubcomposeAsyncImage(
                    model = character?.imageUrl,
                    contentDescription = null,
                    // Keep the reference size while bounding overflow within the padded card width.
                    modifier = Modifier.sizeIn(
                        minWidth = 70.dp,
                        minHeight = 80.dp,
                        maxWidth = 93.dp,
                        maxHeight = 104.dp,
                    ),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomCenter,
                    onLoading = { isImageLoading = true },
                    onSuccess = { isImageLoading = false },
                    onError = { isImageLoading = false },
                    loading = {
                        Spacer(Modifier.size(70.dp, 80.dp))
                    },
                    error = { Box(Modifier.size(70.dp, 80.dp)) },
                )
            }
            Text(
                character?.name.orEmpty(),
                modifier = Modifier.fillMaxWidth().basicMarquee(),
                style = ParandeTheme.typography.overlineMedium,
                color = ParandeTheme.colors.textOnSurface,
                maxLines = 1,
                minLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
