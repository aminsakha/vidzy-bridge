package ir.vidzy.tv.common.component.toast

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

class ToastState {
    private val _toastData = mutableStateOf<VidzyToastModel?>(null)
    val toastData: State<VidzyToastModel?> = _toastData

    fun showToast(data: VidzyToastModel) {
        _toastData.value = data
    }

    fun clearToast() {
        _toastData.value = null
    }
}
