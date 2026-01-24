package ir.kidzyland.story.model

import android.content.Context
import android.os.Parcelable
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.story.R
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StoryModel(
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
typealias SearchedStoryStateModel = Pair<IsSearched, StoryModel>
