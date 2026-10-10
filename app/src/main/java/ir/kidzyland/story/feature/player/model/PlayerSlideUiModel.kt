package ir.kidzyland.story.feature.player.model

import ir.kidzyland.domain.models.story.Story

data class PlayerSlideUiModel(
    val imageUrl: String,
    val durationSeconds: Int?,
)

internal fun Story.toSlides(): List<PlayerSlideUiModel> {
    val images = imagesGalleryModels.orEmpty().ifEmpty {
        listOfNotNull(coverImage ?: previewImage)
    }
    val times = imagesGalleryTimes?.takeIf {
        !imagesGalleryModels.isNullOrEmpty() && it.size == images.size
    }
    return images.mapIndexed { index, imageUrl ->
        PlayerSlideUiModel(imageUrl = imageUrl, durationSeconds = times?.getOrNull(index))
    }
}
