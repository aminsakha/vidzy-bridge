package ir.kidzyland.data.models.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "StoryEntity")
class StoryEntity (
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "entityId")
    val entityId: Long,
    @ColumnInfo(name = "has_subscription")
    var hasSubscription: Boolean?,
    @ColumnInfo(name = "audio_title")
    val audioTitle: String?,
    @ColumnInfo(name = "cover_image")
    val coverImage: String?,
    @ColumnInfo(name = "narrators")
    val narrators: String?,
    @ColumnInfo(name = "persian_name")
    val persianName: String?,
    @ColumnInfo(name = "preview_image")
    var previewImage: String?,
    @ColumnInfo(name = "is_faved")
    var isFaved: Boolean?,
    @ColumnInfo(name = "category")
    var category: String?
)