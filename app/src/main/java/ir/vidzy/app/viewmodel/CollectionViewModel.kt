package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.usecase.general.IsUserAllowedToRateUseCase
import ir.vidzy.domain.usecase.general.SetRateDontShowDateUseCase
import ir.vidzy.domain.usecase.general.SetRateRememberMeDateUseCase
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val eventManager: EventManager,
    private val isUserAllowedToRateUseCase: IsUserAllowedToRateUseCase,
    private val setRateDontShowDateUseCase: SetRateDontShowDateUseCase,
    private val setRateRememberMeDateUseCase: SetRateRememberMeDateUseCase,
) : BaseViewModel() {
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val serialEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var serialPageNum = 0
    private var hasMoreSerials = true
    private val itemsSize = 50

    private var canSendCollectionListEvent = true


    val showRateDialog: MutableLiveData<Boolean> = MutableLiveData()


    //search
    private var searchKeyword: String = ""
    private var pageNumSearch = 1
    private var hasMoreSearchedVideos = true

    enum class SearchButtonMode {
        SEARCH_READY,
        CLEAR_READY
    }

    enum class PageState {
        SEARCHED, SERIALS
    }

    fun isSearchedMode() = this.pageState.value == PageState.SEARCHED
    val pageState: MutableLiveData<PageState> = MutableLiveData()
    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()
    private val searchedSerials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val updatedSearchedSerials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()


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
        serials.value = arrayListOf()
        serialsUpdated.value = arrayListOf()
        noVideosFound.value = false
        serialPageNum = 1
        hasMoreSerials = true

        getAllSerials()

    }

    fun firstPageIsLoaded() = serialPageNum == 1


    fun getAllSerials() {
        loading.value?.let {
            if (it)
                return
        }

        if (!hasMoreSerials)
            return

        loading.value = true
        viewModelScope.launch {
            when (val response =
                serialRepositoryUseCase.getAllSerials(page = serialPageNum, pageSize = itemsSize)
                    .also { loading.value = false }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        handleNoSerials()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        if (result.size < itemsSize)
                            hasMoreSerials = false

                        serials.value?.addAll(result)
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
                else -> serialEmptyState.postValue(EmptyStateCause.Server)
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
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                voiceSearchSerialsPageEvent(keyword)
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        searchSerials(keyword)
    }

    private fun searchSerials(keyword: String) {
        changePageState(PageState.SEARCHED)


        if (!hasMoreSearchedVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response =
                serialRepositoryUseCase.searchSerial(page = pageNumSearch, keyword)
                    .also {
                        stopLoading()
                        searchButtonMode.value = SearchButtonMode.CLEAR_READY
                    }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreSearchedVideos = false
                        updatedSearchedSerials.value = arrayListOf()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        searchedSerials.value?.addAll(result)
                        updatedSearchedSerials.value = result.toMutableList()
                    }
                }

                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            updatedSearchedSerials.value = arrayListOf()

                        }

                        else -> handleError(response.error)
                    }
                }
            }
        }
    }

    /**
     * Firebase events
     */

    fun enterCollectionActivity() {
        eventManager.enterCollectionActivity()
    }

    fun enterCollectionActivityBanner() {
        eventManager.enterCollectionActivityBanner()
    }

    fun enterCollectionActivityNotBanner() {
        eventManager.enterCollectionActivityNotBanner()
    }

    fun clickCollectionAgeRangeBannerEvent(ageRange: String) {
        eventManager.clickCollectionAgeRangeBannerEvent(ageRange)
    }

    fun clickCollectionAgeRangeNotBannerEvent(ageRange: String) {
        eventManager.clickCollectionAgeRangeNotBannerEvent(ageRange)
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

    /**
     * Rate
     */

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
