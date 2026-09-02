package ir.vidzy.tv.common.component.toast

import ir.kidzyland.core.ui.components.toast.VidzyToastState

data class VidzyToastModel(
    val text: String? = null,
    val textRes: Int? = null,
    val state: VidzyToastState = VidzyToastState.Default,
)
