package ir.kidzyland.story.model

import android.os.Parcelable
import ir.kidzyland.domain.models.story.HomeTagTree
import kotlinx.android.parcel.Parcelize

@Parcelize
data class TagTreeUiModel(
    val id: Long,
    val name: String?,
    val displayName: String?,
    val image: String?,
    val iconSquare: String?,
    val children: List<TagTreeUiModel>?,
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

internal fun HomeTagTree.toPresentation(): TagTreeUiModel {
    return TagTreeUiModel(
        id,
        name ?: "", // Provide a default empty string for nullable fields
        displayName ?: "",
        image ?: "",
        iconSquare ?: "",
        children?.map { it.toPresentation() },
        level,
        order,
    )
}
