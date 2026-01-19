package ir.vidzy.tv.coreUi.component.toast

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToastDispatcher @Inject constructor() {

    private val _events = MutableSharedFlow<KidzyToastModel>()
    val events = _events.asSharedFlow()

    suspend fun showToast(model: KidzyToastModel) {
        _events.emit(model)
    }

}