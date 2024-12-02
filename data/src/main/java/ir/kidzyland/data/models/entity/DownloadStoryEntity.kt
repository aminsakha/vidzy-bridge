package ir.kidzyland.data.models.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import ir.kidzyland.data.util.ImageGalleryConvertor

@Entity(tableName = "DownloadStoryEntity")
class DownloadStoryEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "entityId")
    val entityId: Long,
    @ColumnInfo(name = "postId")
    val postId: Long?,

    @TypeConverters(ImageGalleryConvertor::class)
    @ColumnInfo(name = "imagesGallery")
    val imagesGallery: List<String>?,

    @TypeConverters(ImageGalleryConvertor::class)
    @ColumnInfo(name = "imagesGalleryTimes")
    val imagesGalleryTimes: List<String>?,

    @ColumnInfo(name = "has_subscription")
    var hasSubscription: Boolean?,
    @ColumnInfo(name = "audio_file")
    val audioFile: String?,
    @ColumnInfo(name = "audio_title")
    val audioTitle: String?,
    @ColumnInfo(name = "cover_image")
    val coverImage: String?,
    @ColumnInfo(name = "display_mode")
    val displayMode: String?,
    @ColumnInfo(name = "story_collection_id")
    val storyCollectionId: Long?,
    @ColumnInfo(name = "narrators")
    val narrators: String?,
    @ColumnInfo(name = "aboutStory")
    val aboutStory: String?,
    @ColumnInfo(name = "author")
    val author: String?,
    @ColumnInfo(name = "editor")
    val editor: String?,
    @ColumnInfo(name = "translator")
    val translator: String?,
    @ColumnInfo(name = "illustrator")
    val illustrator: String?,
    @ColumnInfo(name = "soundDesigner")
    val soundDesigner: String?,
    @ColumnInfo(name = "persian_name")
    val persianName: String?,
    @ColumnInfo(name = "preview_image")
    var previewImage: String?,
    @ColumnInfo(name = "is_faved")
    var isFaved: Boolean?,
    @ColumnInfo(name = "category")
    var category: String?,
    @ColumnInfo(name = "text")
    var text: String?,
    @ColumnInfo(name = "episode")
    var episode: String?,
    @ColumnInfo(name = "downloadLink")
    var downloadLink: String?,
    @ColumnInfo(name = "downloadState")
    val downloadState: Int,
    @ColumnInfo(name = "downloadedBytes")
    val downloadedBytes: Long,
    @ColumnInfo(name = "size")
    val size: Long?,
    @ColumnInfo(name = "submitted")
    var submitted: Boolean?,
)