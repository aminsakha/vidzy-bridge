package ir.vidzy.app.model

import ir.vidzy.domain.model.ChallengeBanner

data class ChallengeBannerUiModel(val imageHash: String?, val jsonAnimationHash: String?)

internal fun ChallengeBanner.toPresentation(): ChallengeBannerUiModel =
    ChallengeBannerUiModel(imageHash = imageHash, jsonAnimationHash = jsonAnimationHash)
