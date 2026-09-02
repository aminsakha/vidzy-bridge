package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.ProductType
import kotlinx.parcelize.Parcelize

@Parcelize
data class HomeUiModel(
    val entityId: Long,
    val postId: Long,
    val type: ProductType,
    val title: String,
    val image: String?,
    var videoHash: String?,
    var isFaved: Boolean,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val ageRange: Int?,
    val description: String?,
) : Parcelable

fun HomeProduct.toPresentation(): HomeUiModel {
    return HomeUiModel(
        postId = postId,
        entityId = entityId,
        type = type!!,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        isFaved = isFaved,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        ageRange = ageRange,
        description = description,
    )
}

internal fun Character.toHome(): HomeUiModel {
    return HomeUiModel(
        entityId = 1,
        postId = 1,
        type = ProductType.Character,
        title = title,
        image = image,
        videoHash = null,
        isFaved = false,
        jsonAnimationHash = null,
        link = null,
        gifHash = null,
        ageRange = 1,
        description = null,
    )
}

internal fun HomeUiModel.toCharacter(): Character {
    return Character(title, image)
}
