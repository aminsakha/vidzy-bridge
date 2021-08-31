package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.util.initOnce
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import kotlinx.coroutines.launch

class SeasonViewModel @ViewModelInject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase
) : BaseViewModel() {

    private var serialId: Long by initOnce()
    val seasons: MutableLiveData<MutableList<SeasonModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()


    fun setSerialIdAndLoadSeasons(serialId: Long) {
        this.serialId = serialId
        getAllSeasonsAndEpisodes()
    }

    private fun getAllSeasonsAndEpisodes() {
        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getSeasonsOfSerialWithEpisodes(serialId).also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        noVideosFound.value = true
                    } else {
                        seasons.value = response.data.map { it.toPresentation() }.toMutableList()
                    }
                }
                is Result.Error -> {
                    when(response.error) {
                        is Error.NotFound -> noVideosFound.value = true
                        else -> handleError(response.error)
                    }
                }
            }
        }

    }


}