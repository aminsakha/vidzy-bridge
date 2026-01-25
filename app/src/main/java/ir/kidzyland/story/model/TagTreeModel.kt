package ir.kidzyland.story.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class TagTreeModel(
    val id: Long,
    val name: String?,
    val displayName: String?,
    val image: String?,
    val iconSquare: String?,
    val children: List<TagTreeModel>?,
    val level: Int?,
    val order: String?,
    var nightMode: Boolean = false,
    var selected: Boolean = false
) : Parcelable {
    constructor(tagTreeCode: Long, categoryTitle: String?, imageHash: String?) : this(
        id = tagTreeCode,
        name = categoryTitle,
        displayName = "",
        image = imageHash,
        children = listOf(),
        iconSquare = imageHash,
        level = null,
        order = null
    )
}
