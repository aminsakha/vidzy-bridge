package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.CharacterRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterVideosViewModel @Inject constructor(
    private val characterRepositoryUseCase: CharacterRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val title: MutableLiveData<String> = MutableLiveData()

    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    private var videosPageNum = 1
    private var characterVideosItemsSize = 1
    private var hasMoreVideos = true


    init {
        resetData()
    }


    private fun resetData() {
        videos.value = arrayListOf()
        videosUpdated.value = arrayListOf()
        noVideosFound.value = false
        videosPageNum = 1
        hasMoreVideos = true

    }


    fun getCharacterDataList() {

        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response =
                characterRepositoryUseCase.getCharacterDataList(title.value!!, videosPageNum).also {
                    stopLoading()
                }) {

                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()

                        if (result.size < characterVideosItemsSize)
                            hasMoreVideos = false

                        videosPageNum += 1
                    }
                }

                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (videosPageNum == 1)
                                noVideosFound.value = true
                            else
                                hasMoreVideos = false

                        }
                        else -> handleError(response.error)
                    }
                }

            }
        }
    }
}