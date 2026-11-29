package ir.kidzyland.story.feature.home.component

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transformations
import coil3.request.transitionFactory
import coil3.size.Size
import coil3.transform.Transformation
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.button.rememberParandePressOffset
import ir.kidzyland.core.ui.components.error.ParandeSectionError
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.story.feature.home.HomeContract
import kotlin.math.roundToInt

private enum class HomeSectionState { Loading, Content, Error }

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
    val context = LocalContext.current
    val imageUrl = character?.imageUrl
    val imageRequest = remember(context, imageUrl) {
        imageUrl?.let {
            ImageRequest.Builder(context)
                .data(it)
                .transformations(TrimCharacterImageTop)
                .transitionFactory(HomeArtworkTransition)
                .build()
        }
    }
    Box(Modifier.width(109.dp)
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
            if (isLoading) HomeCardShimmer()
        }
        Column(
            Modifier.align(Alignment.BottomCenter)
                .offset { IntOffset(0, pressOffset.value.roundToInt()) }
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(Modifier.size(93.dp, 104.dp)) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Inside,
                        alignment = Alignment.BottomCenter,
                    )
                }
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

private object TrimCharacterImageTop : Transformation() {
    override val cacheKey = "HomeCharacterTrimTop"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        if (!input.hasAlpha()) return input

        val row = IntArray(input.width)
        for (y in 0 until input.height) {
            input.getPixels(row, 0, input.width, 0, y, input.width, 1)
            if (row.any { it ushr 24 != 0 }) {
                return if (y == 0) input
                else Bitmap.createBitmap(input, 0, y, input.width, input.height - y)
            }
        }
        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    }
}
