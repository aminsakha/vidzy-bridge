package ir.kidzyland.story.model

import android.content.Context
import android.os.Parcelable
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Status
import ir.kidzyland.domain.models.story.DownloadState
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.util.downloader.DownloadForegroundService
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StoryUiModel(
    val id: Long,
    val entityId: Long,
    val postId: Long?,
    val imagesGallery: List<String>?,
    val imagesGalleryTimes: List<Int>?,
    val storyCollectionId: Long?,
    val tags: List<String>?,
    val timelineId: Long?,
    val hasSubscription: Boolean,
    val audioFile: String?,
    val audioTitle: String?,
    val collectionPersianName: String?,
    val coverImage: String?,
    val displayMode: String?,
    val englishName: String?,
    val narrators: String?,
    val aboutStory: String?,
    val author: String?,
    val editor: String?,
    val translator: String?,
    val illustrator: String?,
    val soundDesigner: String?,
    val persianName: String?,
    val previewImage: String?,
    val price: String?,
    val studio: String?,
    val summaryFile: String?,
    val text: String?,
    var isFaved: Boolean = false,
    val durationTime: String?,
    val category: String?,
    val episode: String?,
    var size: Long? = 0,
    var downloadLink: String? = null,
    var downloadedBytes: Long = 0,
    var downloadState: DownloadState?,
    var nightMode: Boolean = false,
    var isRated: Boolean = false,
    var submitted: Boolean? = false,
    val rate: Float,
    val rateCount: Int,
    var downloadId: Int? = 0
) : Parcelable {

    fun isStoryDownloaded(): Boolean = downloadState == DownloadState.DOWNLOAD_COMPLETED

    fun getStoryInfo(context: Context): String {
        val infoBuilder = StringBuilder().apply {
            if (author.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_author_name))
                appendLine(author)
            }
            if (editor.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_editor_name))
                appendLine(editor)
            }
            if (translator.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_translator_name))
                appendLine(translator)
            }
            if (illustrator.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_illustrator))
                appendLine(illustrator)
            }
            if (soundDesigner.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_soundDesigner))
                appendLine(soundDesigner)
            }
            if (narrators.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_narrators))
                appendLine(narrators)
            }
            if (aboutStory.isNullOrBlank().not()) {
                append(context.getString(R.string.single_activity_about_story))
                appendLine(aboutStory)
            }

        }
        return infoBuilder.toString()
    }
}

typealias IsSearched = Boolean
typealias SearchedStoryStateModel = Pair<IsSearched, StoryUiModel>

internal fun SearchedStoryState.toPresentation(): SearchedStoryStateModel {
    return SearchedStoryStateModel(first, second.toPresentation())
}

internal fun Download.toPresentation(): StoryUiModel {
    val extras = this.extras
    val state = when (this.status) {
        Status.DOWNLOADING, Status.QUEUED -> {
            DownloadState.IS_DOWNLOADING
        }

        Status.COMPLETED -> {
            DownloadState.DOWNLOAD_COMPLETED
        }

        Status.PAUSED -> {
            DownloadState.IS_PAUSED
        }

        Status.FAILED -> {
            DownloadState.HAS_ERROR
        }

        else -> {
            DownloadState.IS_PAUSED
        }
    }

    return StoryUiModel(
        id = 0L,
        entityId = extras.getString(DownloadForegroundService.ENTITY_ID, "1").toLong(),
        postId = null,
        imagesGallery = listOf(),
        imagesGalleryTimes = listOf(),
        storyCollectionId = null,
        tags = listOf(),
        timelineId = null,
        hasSubscription = false,
        audioFile = extras.getString(DownloadForegroundService.STORY_HASH, ""),
        audioTitle = null,
        collectionPersianName = null,
        coverImage = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        displayMode = null,
        englishName = null,
        narrators = null,
        aboutStory = null,
        author = null,
        editor = null,
        translator = null,
        illustrator = null,
        soundDesigner = null,
        persianName = tag,
        previewImage = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        price = null,
        studio = null,
        summaryFile = null,
        text = null,
        isFaved = false,
        durationTime = null,
        category = null,
        episode = null,
        size = total,
        downloadLink = url,
        downloadedBytes = downloaded,
        downloadState = state,
        nightMode = false,
        isRated = false,
        submitted = false,
        rate = 0f,
        rateCount = 0,
        downloadId = extras.getString(DownloadForegroundService.DOWNLOAD_ID, "0").toInt()
    )

}


internal fun Story.toPresentation(): StoryUiModel {
    val imagesGallery = imagesGalleryModels?.toList()
    val galleryTimes = imagesGalleryTimes?.toList()

    return StoryUiModel(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGallery = imagesGallery,
        imagesGalleryTimes = galleryTimes,
        storyCollectionId = storyCollectionId,
        tags = tags,
        timelineId = timelineId,
        hasSubscription = true,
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
        category = category,
        episode = episode,
        size = size,
        downloadLink = downloadLink,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState,
        isRated = isRated,
        submitted = submitted,
        rate = rate,
        rateCount = rateCount
    )
}

fun StoryUiModel.toDomain(): Story {

    return Story(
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
