package ir.kidzyland.story.feature.home.component

import coil3.decode.DataSource
import coil3.request.SuccessResult
import coil3.transition.CrossfadeTransition
import coil3.transition.Transition

private val homeArtworkCrossfade = CrossfadeTransition.Factory(durationMillis = 400)

internal val HomeArtworkTransition = Transition.Factory { target, result ->
    val factory = if (result is SuccessResult && result.dataSource == DataSource.NETWORK) {
        homeArtworkCrossfade
    } else {
        Transition.Factory.NONE
    }
    factory.create(target, result)
}
