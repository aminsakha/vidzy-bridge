package ir.kidzyland.data.models.response.story

import ir.kidzyland.domain.models.story.Story

data class StoryDTO(
    val id: Int?,
    val entityId: Long,
    val postId: Int?,
    val name: String,
    val description: String?,
    val numOfLikes: Int,
    val numOfDisLikes: Int,
    val numOfShare: Int?,
    val numOfFavorites: Int,
    val numOfComments: Int,
    val tags: List<String>?,
    val rate: RateDTO?,
    val userPostInfo: UserPostInfoDTO?,
    val customFields: CustomFieldsDTO?,
    val imageGalleryIds: List<String>,
    val imageGallery: List<ImageGalleryDto>?,
)

internal fun StoryDTO.toDomain(): Story {
    val galleryImages =
        imageGallery
            ?.takeIf { it.isNotEmpty() }
            ?.let { items ->
                val hasValidOrder = items.any { it.order != null }
                val sortedItems =
                    if (hasValidOrder) {
                        items.sortedBy { it.order ?: Int.MAX_VALUE }
                    } else {
                        items
                    }
                sortedItems.mapNotNull { it.imageHash }.takeIf { hashes -> hashes.isNotEmpty() }
            }

    val galleryTimes =
        imageGallery
            ?.sortedBy { it.order ?: Int.MAX_VALUE }
            ?.mapNotNull { item ->
                val displayTime = item.displayTime ?: return@mapNotNull null
                if (displayTime > 0) displayTime else null
            }
            ?.takeIf { it.isNotEmpty() }

    return Story(
        id = id?.toLong() ?: 0,
        entityId = entityId,
        postId = postId?.toLong(),
        imagesGalleryModels = galleryImages ?: imageGalleryIds,
        imagesGalleryTimes = galleryTimes,
        tags = null,
        timelineId = null,
        hasSubscription = true,
        audioFile = customFields?.audioFile?.value,
        audioTitle = customFields?.audioTitle?.value,
        collectionPersianName = null,
        coverImage = customFields?.coverImage?.value,
        displayMode = customFields?.displayMode?.value,
        englishName = customFields?.englishName?.value,
        narrators = customFields?.narrators?.value,
        aboutStory = customFields?.aboutStory?.value,
        author = customFields?.author?.value,
        editor = customFields?.author?.value,
        translator = customFields?.translator?.value,
        illustrator = customFields?.illustrator?.value,
        soundDesigner = customFields?.soundDesigner?.value,
        persianName = customFields?.persianName?.value,
        previewImage = customFields?.previewImage?.value,
        price = customFields?.price?.value,
        studio = customFields?.studio?.value,
        summaryFile = customFields?.summaryFile?.value,
        text = customFields?.text?.value,
        isFaved = userPostInfo?.favorite ?: false,
        durationTime = customFields?.durationTime?.value,
        episode = null,
        downloadState = null,
        isRated = false,
        submitted = false,
        rate = rate?.rate ?: 0F,
        rateCount = rate?.rateCount ?: 0,
    )
}

internal fun StoryDTO.toSuggestedStoryDomain(imageBaseUrl: String): Story =
    toDomain().copy(
        persianName = customFields?.persianName?.value?.takeIf(String::isNotBlank) ?: name,
        previewImage = customFields?.previewImage?.value.toImageUrl(imageBaseUrl),
    )

private fun String?.toImageUrl(imageBaseUrl: String): String? =
    takeUnless { it.isNullOrBlank() }?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) path else imageBaseUrl + path
    }

typealias IsSearched = Boolean

typealias SearchedStoryState = Pair<IsSearched, Story>

internal fun StoryDTO.toDomain(
    isSearched: IsSearched,
    imageBaseUrl: String,
): SearchedStoryState = isSearched to toSuggestedStoryDomain(imageBaseUrl)
