package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.util.getCurrentTime
import ir.kidzyland.story.util.getDaySeconds
import javax.inject.Inject

@HiltViewModel
class NightModeViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase
) : ViewModel() {

    var isNightMode: MutableLiveData<Boolean> = MutableLiveData()
    private var current: Boolean = false

    fun updateNightMode() {
        checkIsNightMode(
            profileRepositoryUseCase.getNightMode(),
            profileRepositoryUseCase.getStartDay(),
            profileRepositoryUseCase.getEndDay()
        )
    }

    private fun checkIsNightMode(mode: String, startDay: String, endDay: String) {

        current = if (mode == NightMode.AUTO.name) {
            val currentTimeSec = getDaySeconds(getCurrentTime())
            val startDaySec = getDaySeconds(startDay)
            val endDaySec = getDaySeconds(endDay)

            currentTimeSec < startDaySec || currentTimeSec > endDaySec

        } else {
            mode == NightMode.NIGHT.name
        }

        if (current != isNightMode.value) {
            isNightMode.value = current
        }
    }
}