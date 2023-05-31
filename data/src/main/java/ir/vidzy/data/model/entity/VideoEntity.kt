package ir.vidzy.data.model.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import ir.vidzy.domain.model.DownloadState


@Entity(tableName = "VideoEntity", indices = [Index(value = ["entityId"], unique = true)])
data class VideoEntity(
    val postId: Long,
    val entityId: Long,
    val name: String,
    val description: String?,
    val hasSubscription: Boolean,
    val thumbnail: String?,
    val videoHash: String?,
    val downloadState: DownloadState,
    val downloadedBytes: Long,
    val size: Long,
    val downloadLink: String?,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val phoneNumber: String?
)
