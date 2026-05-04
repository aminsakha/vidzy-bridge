package ir.kidzyland.core.ui.events.usecase

import ir.kidzyland.core.ui.events.AnalyticsEventModel

interface ISendEventUseCase {
    operator fun invoke(
        event: AnalyticsEventModel,
        sendFirebase: Boolean = true,
        sendAdTrace: Boolean = true,
    )
}
