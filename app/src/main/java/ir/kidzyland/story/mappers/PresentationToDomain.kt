import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.story.model.StoryModel

fun StoryModel.toDomain(): SingleStory {

    return SingleStory(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGalleryModels = imagesGallery,
        imagesGalleryTimes = imagesGalleryTimes,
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
