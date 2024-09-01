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

    var nightMode: MutableLiveData<String> = MutableLiveData()


    fun updateNightMode() {
        updateNightMode(
            profileRepositoryUseCase.getNightMode(),
            profileRepositoryUseCase.getStartDay(),
            profileRepositoryUseCase.getEndDay()
        )
    }

    private fun updateNightMode(mode: String, startDay: String, endDay: String) {
        nightMode.value = if (mode == NightMode.AUTO.name) {
            val currentTimeSec = getDaySeconds(getCurrentTime())
            val startDaySec = getDaySeconds(startDay)
            val endDaySec = getDaySeconds(endDay)

            if (currentTimeSec < startDaySec || currentTimeSec > endDaySec) {
                NightMode.NIGHT.name
            } else {
                NightMode.DAY.name
            }
        } else {
            mode
        }
    }
}