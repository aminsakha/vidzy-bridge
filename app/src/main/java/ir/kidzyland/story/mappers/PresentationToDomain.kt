import ir.kidzyland.domain.models.ProductType
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.story.model.StoryModel

fun StoryModel.toDomain(): SingleStory {
    return SingleStory(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGallery = imagesGallery,
        imagesGalleryModels = null,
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
        category = category,
        downloadState = downloadState
    )
}