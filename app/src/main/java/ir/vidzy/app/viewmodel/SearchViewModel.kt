package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch

class SearchViewModel @ViewModelInject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) :
    BaseViewModel() {

    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()

    private var pageNum = 1
    private var hasMoreVideos = true
    private var searchKeyword: String = ""

    init {
        stopLoading()
        noVideosFound.value = false
        videos.value = arrayListOf()
    }

    fun sendClickOnVideo(title: String) {
        firebaseEvent.clickOnVideo(title)
        metricsEvent.clickOnVideo(title)
    }

    fun searchTheWord(keyword: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
            clearAdapter.value = true
            errorEvent.value = ErrorEvent(textRes = R.string.search_text_empty_error)
            return
        }

        if (!isTheSameWord(keyword)) {
            // it's new keyword
            clearAdapter.value = true
            searchKeyword = keyword
            hasMoreVideos = true
            pageNum = 1
            videos.value?.clear()
            noVideosFound.value = false
        }

        searchForVideos()
    }

    private fun isTheSameWord(keyword: String): Boolean = searchKeyword == keyword

    fun loadNextPage() {
        if (TextUtils.isEmpty(searchKeyword)) {
            return
        }
        searchForVideos()
    }

    private fun searchForVideos() {
        if (isLoading())
            return
        if (!hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response =
                videoRepositoryUseCase.searchForVideo(page = pageNum, searchKeyword)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()
                        pageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (pageNum == 1)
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