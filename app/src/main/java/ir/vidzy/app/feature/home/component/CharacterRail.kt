package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.vidzy.domain.model.home.HomeSectionEntity

@Composable
internal fun CharacterRail(
    entities: List<HomeSectionEntity>,
    onCharacterClick: (HomeSectionEntity) -> Unit,
) {
    LazyRow(
        modifier = Modifier.height(72.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        itemsIndexed(
            items = entities,
            key = { index, entity -> "${entity.entityId}:${entity.title}:$index" },
        ) { _, entity ->
            HomeImage(
                imageHash = entity.imageHash,
                contentDescription = entity.title,
                modifier =
                    Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onCharacterClick(entity) },
            )
        }
    }
}
