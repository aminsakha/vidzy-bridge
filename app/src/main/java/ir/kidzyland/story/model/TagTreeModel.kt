package ir.kidzyland.story.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class TagTreeModel(
    val id: Int,
    val name: String?,
    val displayName: String?,
    val image : String?,
    val iconSquare : String?,
    val children: List<TagTreeModel>?,
    val code: String?,
    val level: Int?,
    val order: String?,
    var nightMode : Boolean = false,
    var selected : Boolean = false
) : Parcelable

