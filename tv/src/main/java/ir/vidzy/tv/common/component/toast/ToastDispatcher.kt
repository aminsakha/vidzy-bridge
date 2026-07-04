package ir.vidzy.tv.common.component.toast

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class ToastDispatcher @Inject constructor() {

    private val _events = MutableSharedFlow<VidzyToastModel>()
    val events = _events.asSharedFlow()

    suspend fun showToast(model: VidzyToastModel) {
        _events.emit(model)
    }
}
