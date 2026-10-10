package ir.kidzyland.story.feature.search.model

import ir.kidzyland.domain.models.story.SearchedStoryState

data class SearchStoryUiModel(
    val entityId: Long,
    val title: String,
    val episode: String?,
    val imageUrl: String?,
    val rate: Float,
    val isSearchResult: Boolean,
)

internal fun SearchedStoryState.toPresentation() =
    SearchStoryUiModel(
        entityId = second.entityId,
        title = second.persianName.orEmpty(),
        episode = second.episode,
        imageUrl = second.previewImage,
        rate = second.rate,
        isSearchResult = first,
    )

internal val previewSearchResults =
    listOf(
        SearchStoryUiModel(1L, "خاله پیرزن خسته", null, null, 3.1f, true),
        SearchStoryUiModel(2L, "حسین‌قلی غصه‌خورک", null, null, 4f, true),
        SearchStoryUiModel(3L, "مهمان‌های ناخوانده", null, null, 2.4f, true),
        SearchStoryUiModel(4L, "قصه مردی که لب نداشت", null, null, 5f, true),
    )

internal val previewSuggestedStories =
    List(4) { index ->
        SearchStoryUiModel(
            entityId = index.toLong(),
            title = "قصه مردی که لب نداشت",
            episode = "قسمت ۱۲",
            imageUrl = null,
            rate = 0f,
            isSearchResult = false,
        )
    }
