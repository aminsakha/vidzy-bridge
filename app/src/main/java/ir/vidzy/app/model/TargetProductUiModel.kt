package ir.vidzy.app.model

import android.os.Parcelable
import ir.vidzy.domain.model.ChallengeVideo
import ir.vidzy.domain.runtime.RuntimeConfig
import kotlinx.parcelize.Parcelize
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

@Parcelize
data class TargetProductUiModel(val entityId: String, val name: String?, val imageHash: String?) :
    Parcelable

internal fun ChallengeVideo.toPresentation(): TargetProductUiModel =
    TargetProductUiModel(entityId = entityId, name = name, imageHash = imageHash)

internal fun TargetProductUiModel.toSlider(): CarouselItem =
    CarouselItem(imageUrl = RuntimeConfig.env.imageBaseUrl + imageHash, caption = entityId)
