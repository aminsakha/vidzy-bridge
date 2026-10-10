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
    val imageGalleryIds: List<String>?,
    val imageGallery: List<ImageGalleryDto>?,
)

internal fun StoryDTO.toDomain(): Story {
    val galleryItems =
        imageGallery
            ?.takeIf { it.isNotEmpty() }
            ?.let { items ->
                val hasValidOrder = items.all { it.order != null && it.order >= 0 } &&
                    items.map { it.order }.distinct().size == items.size
                if (hasValidOrder) items.sortedBy { it.order } else items
            }
            ?.filter { !it.imageHash.isNullOrBlank() }
            ?.takeIf { it.isNotEmpty() }

    val galleryImages = galleryItems?.map { requireNotNull(it.imageHash) }

    val galleryTimes =
        galleryItems
            ?.takeIf { items ->
                items.size == imageGallery.size &&
                    items.all { it.displayTime != null && it.displayTime > 0 }
            }
            ?.map { requireNotNull(it.displayTime) }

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
        aboutStory = customFields?.aboutStory?.value?.takeIf(String::isNotBlank) ?: description,
        author = customFields?.author?.value,
        editor = customFields?.author?.value,
        translator = customFields?.translator?.value,
        illustrator = customFields?.illustrator?.value,
        soundDesigner = customFields?.soundDesigner?.value,
        persianName = name.ifBlank { customFields?.persianName?.value },
        previewImage = galleryImages?.firstOrNull()
            ?: imageGalleryIds?.firstOrNull()
            ?: customFields?.previewImage?.value
            ?: customFields?.coverImage?.value,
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

internal fun StoryDTO.toDomain(imageBaseUrl: String): Story {
    val story = toDomain()
    return story.copy(
        imagesGalleryModels = story.imagesGalleryModels?.mapNotNull { it.toImageUrl(imageBaseUrl) },
        coverImage = customFields?.coverImage?.value.toImageUrl(imageBaseUrl),
        previewImage = customFields?.previewImage?.value.toImageUrl(imageBaseUrl),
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
