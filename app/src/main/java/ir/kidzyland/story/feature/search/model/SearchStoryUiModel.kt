package ir.kidzyland.story.feature.search.model

import ir.kidzyland.domain.models.story.Story

data class SearchStoryUiModel(
    val entityId: Long,
    val title: String,
    val episode: String?,
    val imageUrl: String?,
    val rate: Float,
)

internal fun Story.toPresentation() =
    SearchStoryUiModel(
        entityId = entityId,
        title = persianName.orEmpty(),
        episode = episode,
        imageUrl = previewImage,
        rate = rate,
    )

internal val previewSearchResults =
    listOf(
        SearchStoryUiModel(1L, "خاله پیرزن خسته", null, null, 3.1f),
        SearchStoryUiModel(2L, "حسین‌قلی غصه‌خورک", null, null, 4f),
        SearchStoryUiModel(3L, "مهمان‌های ناخوانده", null, null, 2.4f),
        SearchStoryUiModel(4L, "قصه مردی که لب نداشت", null, null, 5f),
    )

internal val previewSuggestedStories =
    List(5) { index ->
        SearchStoryUiModel(
            entityId = index.toLong(),
            title = "قصه مردی که لب نداشت",
            episode = "قسمت ۱۲",
            imageUrl = null,
            rate = 0f,
        )
    }
