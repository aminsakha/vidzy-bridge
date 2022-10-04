package ir.vidzy.data.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "VideoEntity")
data class VideoEntity(
    val postId: Long,
    val entityId: Long,
    val name: String,
    val description: String?,
    val hasSubscription: Boolean,
    val thumbnail: String?,
    val videoHash: String?,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
)
