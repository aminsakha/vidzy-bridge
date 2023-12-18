package ir.vidzy.app.viewmodel

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()

    enum class SearchButtonMode {
        VOICE_READY,
        SEARCH_READY,
        CLEAR_READY
    }

    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()


    private var pageNum = 1
    private var hasMoreVideos = true
    private var searchKeyword: String = ""

    init {
        stopLoading()
        noVideosFound.value = false
        videos.value = arrayListOf()
        searchButtonMode.value = SearchButtonMode.VOICE_READY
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
                    .also {
                        stopLoading()
                        searchButtonMode.value = SearchButtonMode.CLEAR_READY
                    }) {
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

    fun searchTheWord(keyword: String, searchType: String) {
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

        when (searchType) {
            "keyboard" -> {
                sendClickOnSearchBoxSearchPage(keyword)
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                sendVoiceSearchKeyWord(keyword)
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        searchForVideos()
    }

    /**
     * firebase events
     */

    fun clickOnVideoSearchPage(title: String, type: ProductType) {
        eventManager.clickOnVideoSearchPage(title, type)
    }

    fun enterSearchActivity() {
        eventManager.enterSearchActivity()
    }

    private fun sendClickOnSearchBoxSearchPage(name: String) {
        eventManager.clickOnSearchBoxSearchPage(name)
    }

    private fun sendVoiceSearchKeyWord(name: String) {
        eventManager.sendVoiceSearchKeyWord(name)
    }


}