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
    val children: List<TagModel>?,
    val code: String?,
    val level: Int?,
    val order: String?,
    var nightMode : Boolean = false,
    var selected : Boolean = false
) : Parcelable

@Parcelize
data class TagModel(
    val id: Int,
    val code: String?,
    val displayName: String?,
    val level: Int?,
    val name: String?,
    val order: String?,
    var selected : Boolean = false
): Parcelable