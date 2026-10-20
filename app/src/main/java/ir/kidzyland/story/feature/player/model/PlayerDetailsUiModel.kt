package ir.kidzyland.story.feature.player.model

import ir.kidzyland.domain.models.story.Story

data class PlayerDetailsUiModel(
    val favoritePostId: Long = 0L,
    val title: String = "",
    val episode: String? = null,
    val duration: String? = null,
    val description: String? = null,
    val rating: Float = 0f,
    val ratingCount: Int = 0,
    val isFavorite: Boolean = false,
    val artworkUrl: String? = null,
    val author: String? = null,
    val collectionName: String? = null,
)

internal fun Story.toDetailsPresentation() = PlayerDetailsUiModel(
    favoritePostId = id,
    title = persianName.orEmpty(),
    episode = episode?.takeIf(String::isNotBlank),
    duration = durationTime?.takeIf(String::isNotBlank),
    description = aboutStory?.takeIf(String::isNotBlank),
    rating = rate,
    ratingCount = rateCount,
    isFavorite = isFaved,
    artworkUrl = previewImage ?: coverImage,
    author = author,
    collectionName = collectionPersianName,
)
