package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.firstPageResult
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.usecase.general.IsUserAllowedToRateUseCase
import ir.vidzy.domain.usecase.general.SetRateDontShowDateUseCase
import ir.vidzy.domain.usecase.general.SetRateRememberMeDateUseCase
import ir.vidzy.domain.usecase.search.SearchVideoPagingUseCase
import ir.vidzy.domain.usecase.serial.GetAllSerialsUseCase
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CollectionViewModel
@Inject
constructor(
    private val getAllSerialsUseCase: GetAllSerialsUseCase,
    private val searchVideoPagingUseCase: SearchVideoPagingUseCase,
    private val eventManager: EventManager,
    private val isUserAllowedToRateUseCase: IsUserAllowedToRateUseCase,
    private val setRateDontShowDateUseCase: SetRateDontShowDateUseCase,
    private val setRateRememberMeDateUseCase: SetRateRememberMeDateUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {
    val serialsUpdated: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val serialEmptyState: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()
    private var serialPageNum = 0
    private var hasMoreSerials = true
    private val itemsSize = 50

    private var canSendCollectionListEvent = true

    val showRateDialog: MutableLiveData<Boolean> = MutableLiveData()

    // search
    private var searchKeyword: String = ""
    private var pageNumSearch = 1
    private var hasMoreSearchedVideos = true
    private var isSearchRequestInFlight = false
    private var isFirstSearchPageRendered = false

    enum class SearchButtonMode {
        SEARCH_READY,
        CLEAR_READY,
    }

    enum class PageState {
        SEARCHED,
        SERIALS,
    }

    fun isSearchedMode() = this.pageState.value == PageState.SEARCHED

    val pageState: MutableLiveData<PageState> = MutableLiveData()
    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()
    val updatedSearchedSerials: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()

    init {
        resetData()
        isUserAllowedToRate()
        changePageState(PageState.SERIALS)
        changeSearchButtonState(SearchButtonMode.SEARCH_READY)
    }

    fun changePageState(pageState: PageState) {
        this.pageState.value = pageState
    }

    fun changeSearchButtonState(buttonState: SearchButtonMode) {
        this.searchButtonMode.value = buttonState
    }

    private fun resetData() {
        serialsUpdated.value = arrayListOf()
        noVideosFound.value = false
        serialPageNum = 1
        hasMoreSerials = true

        getAllSerials()
    }

    fun firstPageIsLoaded() = serialPageNum == 1

    fun getAllSerials() {
        loading.value?.let { if (it) return }

        if (!hasMoreSerials) return

        loading.value = true
        viewModelScope.launch {
            when (
                val response =
                    getAllSerialsUseCase(page = serialPageNum, pageSize = itemsSize).also {
                        loading.value = false
                    }
            ) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        handleNoSerials()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        if (result.size < itemsSize) hasMoreSerials = false

                        serialsUpdated.value = result.toMutableList()
                        serialPageNum += 1
                    }
                }

                is Result.Error -> handleNoSerials(response.error)
            }
        }
    }

    private fun handleNoSerials(error: Error? = null) {
        if (serialPageNum == 1) {
            noVideosFound.value = true
            when (error) {
                is Error.Internet -> setNoInternet()
                else -> serialEmptyState.postValue(EmptyStateCauseUiModel.Server)
            }
        } else {
            error?.let { handleError(it) }
            hasMoreSerials = false
        }
    }

    fun searchTheWord(keyword: String, searchType: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
            errorEvent.value = ErrorEvent(textRes = R.string.search_text_empty_error)
            return
        }

        when (searchType) {
            "keyboard" -> {
                clickOnSearchBoxSerialsPage(keyword)
                sendSearchQueryEnterEvent(searchType = "text", searchQuery = keyword)
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                voiceSearchSerialsPageEvent(keyword)
                sendSearchQueryEnterEvent(searchType = "voice", searchQuery = keyword)
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        resetSearchPaging(keyword)
        searchSerials(searchKeyword)
    }

    fun loadMoreSearchedVideos() {
        if (!canTriggerSearchLoadMore()) return
        searchSerials(searchKeyword)
    }

    fun canTriggerSearchLoadMore(): Boolean {
        if (pageState.value != PageState.SEARCHED) return false
        if (searchKeyword.isBlank()) return false
        if (!hasMoreSearchedVideos) return false
        if (isLoading()) return false
        if (isSearchRequestInFlight) return false
        if (!isFirstSearchPageRendered) return false
        return true
    }

    private fun searchSerials(keyword: String) {
        changePageState(PageState.SEARCHED)

        if (!hasMoreSearchedVideos) return

        if (isLoading()) return

        isSearchRequestInFlight = true
        startLoading()
        viewModelScope.launch {
            try {
                when (
                    val response =
                        searchVideoPagingUseCase(
                                pageSize = 50,
                                name = keyword,
                                searchType = SearchType.Serial,
                                stopAfterFirstPage = true,
                                initialPage = pageNumSearch,
                            )
                            .firstPageResult()
                            .also {
                                stopLoading()
                                searchButtonMode.value = SearchButtonMode.CLEAR_READY
                            }
                ) {
                    is Result.Success -> {
                        if (response.data.isNullOrEmpty()) {
                            hasMoreSearchedVideos = false
                            if (pageNumSearch == 1) {
                                isFirstSearchPageRendered = true
                            }
                            if (pageNumSearch == 1) {
                                updatedSearchedSerials.value = arrayListOf()
                            }
                        } else {
                            val result = response.data.map { it.toPresentation() }
                            if (pageNumSearch == 1) {
                                isFirstSearchPageRendered = true
                            }
                            updatedSearchedSerials.value = result.toMutableList()
                            pageNumSearch += 1
                        }
                    }

                    is Result.Error -> {
                        when (response.error) {
                            is Error.NotFound -> {
                                hasMoreSearchedVideos = false
                                if (pageNumSearch == 1) {
                                    isFirstSearchPageRendered = true
                                }
                                if (pageNumSearch == 1) {
                                    updatedSearchedSerials.value = arrayListOf()
                                }
                            }

                            else -> handleError(response.error)
                        }
                    }
                }
            } finally {
                isSearchRequestInFlight = false
            }
        }
    }

    private fun resetSearchPaging(keyword: String) {
        searchKeyword = keyword
        pageNumSearch = 1
        hasMoreSearchedVideos = true
        isSearchRequestInFlight = false
        isFirstSearchPageRendered = false
    }

    /** Firebase events */
    private fun sendSearchQueryEnterEvent(searchType: String, searchQuery: String) {
        sendEventUseCase(
            AppAnalyticsEvents.SearchQueryEnter(
                searchType = searchType,
                sourceScreen = SourceScreens.SERIAL_LIST,
                searchQuery = searchQuery,
            )
        )
    }

    fun enterCollectionActivity() {
        eventManager.enterCollectionActivity()
    }

    fun sendCollectionScreenEndListEvent() {
        if (canSendCollectionListEvent) {
            eventManager.collectionScreenEndList()
            canSendCollectionListEvent = false
        }
    }

    fun clickOnSerialSearchedSerialsEvent(name: String) {
        eventManager.clickOnSerialSearchedSerialPageEvent(name)
    }

    fun clickOnSerialSerialsPageEvent(name: String) {
        eventManager.clickOnSerialSerialsPageEvent(name)
    }

    fun clickOnSearchBoxSerialsPage(keyword: String) {
        eventManager.clickOnSearchBoxSerialsPage(keyword)
    }

    fun voiceSearchSerialsPageEvent(keyword: String) {
        eventManager.voiceSearchSerialsPage(keyword)
    }

    /** Rate */
    private fun isUserAllowedToRate() {
        viewModelScope.launch {
            when (val result = isUserAllowedToRateUseCase(BuildConfig.FLAVOR)) {
                is Result.Success -> {
                    showRateDialog.value = result.data
                }

                is Result.Error -> {
                    showRateDialog.value = false
                    Logger.d(result.error.toString())
                }
            }
        }
    }

    fun setDontShowDate() {
        setRateDontShowDateUseCase(Calendar.getInstance().time)
    }

    fun setRememberMeDate() {
        setRateRememberMeDateUseCase(Calendar.getInstance().time)
    }
}
