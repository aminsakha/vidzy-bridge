package ir.kidzyland.data.models.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "FavEntity")
data class FavEntity(
    @PrimaryKey
    val postId: Long
)