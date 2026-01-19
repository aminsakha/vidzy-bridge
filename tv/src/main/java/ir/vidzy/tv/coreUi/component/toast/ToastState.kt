package ir.vidzy.tv.coreUi.component.toast

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

class ToastState {
    private val _toastData = mutableStateOf<KidzyToastModel?>(null)
    val toastData: State<KidzyToastModel?> = _toastData

    fun showToast(
        data: KidzyToastModel
    ) {
        _toastData.value = data
    }

    fun clearToast() {
        _toastData.value = null
    }
}
