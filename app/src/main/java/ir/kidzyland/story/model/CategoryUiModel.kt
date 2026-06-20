package ir.kidzyland.story.model

import android.os.Parcelable
import ir.kidzyland.domain.models.story.Category
import kotlinx.android.parcel.Parcelize

@Parcelize
data class CategoryUiModel(
    val id: Long,
    val name: String?,
    val displayName: String?,
    val image: String?,
    val iconSquare: String?,
    val children: List<CategoryUiModel>?,
    val level: Int?,
    val order: String?,
    var nightMode: Boolean = false,
    var selected: Boolean = false,
) : Parcelable {
    constructor(
        id: Long,
        categoryTitle: String?,
        imageHash: String?,
    ) : this(
        id = id,
        name = categoryTitle,
        displayName = "",
        image = imageHash,
        children = listOf(),
        iconSquare = imageHash,
        level = null,
        order = null,
    )
}

internal fun Category.toPresentation(): CategoryUiModel {
    return CategoryUiModel(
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
