import ir.kidzyland.domain.models.ImageGalleryModel
import ir.kidzyland.domain.models.ProductType
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.story.model.StoryModel

fun StoryModel.toDomain(): SingleStory {

    var imagesGalleryModels: List<ImageGalleryModel>? = null
    imagesGalleryTimes?.let {
        imagesGalleryModels = mutableListOf()
        imagesGalleryTimes.forEachIndexed { index, time ->
            (imagesGalleryModels as MutableList<ImageGalleryModel>).add(
                ImageGalleryModel(
                    imagesGallery!![index],
                    imagesGalleryTimes[index]
                )
            )
        }
    }

    return SingleStory(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGalleryModels = imagesGallery,
        storyCollectionId = storyCollectionId,
        episode = episode,
        tags = tags,
        timelineId = timelineId,
        hasSubscription = hasSubscription,
        audioFile = audioFile,
        audioTitle = audioTitle,
        collectionPersianName = collectionPersianName,
        coverImage = coverImage,
        displayMode = displayMode,
        englishName = englishName,
        narrators = narrators,
        aboutStory = aboutStory,
        author = author,
        editor = editor,
        translator = translator,
        illustrator = illustrator,
        soundDesigner = soundDesigner,
        persianName = persianName,
        previewImage = previewImage,
        price = price,
        studio = studio,
        summaryFile = summaryFile,
        text = text,
        type = ProductType.SingleStory,
        isFaved = isFaved,
        durationTime = durationTime,
        downloadedBytes = downloadedBytes,
        size = size,
        downloadLink = downloadLink,
        category = category,
        downloadState = downloadState,
        isRated = isRated,
        submitted = submitted,
        rate = rate, rateCount = rateCount
    )
}