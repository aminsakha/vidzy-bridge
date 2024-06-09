package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toHome
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.*
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.*
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val characterRepositoryUseCase: CharacterRepositoryUseCase,
    private val eventManager: EventManager,
    private val preferences: VidzyPreferences,
) : BaseViewModel() {


    //videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<HomeGroupModel>> = MutableLiveData()
    val videosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()


    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    private var canSendHomeListEvent = true
    private var canSendBannerListEvent = true

    /**
     * search
     */
    val pageState: MutableLiveData<PageState> = MutableLiveData()
    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()
    private var searchKeyword: String = ""
    private var pageNumSearch = 1
    private var hasMoreSearchedVideos = true
    val updatedSearchedVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    private val searchedFilms: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()

    enum class SearchButtonMode {
        SEARCH_READY,
        CLEAR_READY
    }

    enum class PageState {
        SEARCHED, VIDEOS
    }


    init {
        // set initial value
        homeVideos.value = arrayListOf()
        loadHomeData()
        updateActiveSubscriptionStatus()
        changePageState(
            PageState.VIDEOS
        )
        changeSearchButtonState(SearchButtonMode.SEARCH_READY)

    }

    /**
     * search state
     */

    fun changeSearchButtonState(buttonState: SearchButtonMode) {
        this.searchButtonMode.value = buttonState
    }

    fun changePageState(pageState: PageState) {
        this.pageState.value = pageState
    }


    /**
     * Get home page lists
     */

    fun loadHomeData() {
        viewModelScope.launch {
            if (homeVideos.value.isNullOrEmpty()) {
                hasMoreVideos = true
                videosPageNumber = 1
                getHomeData()
            }
        }
    }

    fun isHomeDataLoaded(): Boolean = !homeVideos.value.isNullOrEmpty()

    private fun getHomeData() {

        if (!hasMoreVideos)
            return

        videosLoading.value = true
        videoEmptyState.postValue(EmptyStateCause.None)

        viewModelScope.launch {
            when (val response = videoRepositoryUseCase.getHomeData(1)) {
                is Result.Success -> {
                    if (!response.data.isNullOrEmpty()) {
                        val videoList = response.data.map { it.toPresentation() }.toMutableList()
                        val characterListResult = async {
                            characterRepositoryUseCase.getCollectionCharacter(1, 50)
                        }.await()
                        when (characterListResult) {
                            is Result.Success -> {
                                if (characterListResult.data.isNotEmpty()) {
                                    val characterList = characterListResult.data
                                    videoList.add(
                                        3,
                                        HomeGroupModel(
                                            "کاراکترها",
                                            characterList.map { item -> item.toHome() }
                                                .toMutableList(),
                                            HomeProductType.Characters
                                        )
                                    )

                                    homeVideos.value = videoList

                                }

                            }

                            is Result.Error -> {}
                        }
                        videosPageNumber += 1
                    } else {
                        handleNoVideo()
                    }
                }

                is Result.Error -> {
                    handleNoVideo(response.error)
                }
            }
            videosLoading.value = false
        }
    }

    private fun handleNoVideo(error: Error? = null) {
        if (videosPageNumber == 1) {
            when (error) {
                is Error.Internet -> {
                    setNoInternet()
                }

                else -> videoEmptyState.postValue(EmptyStateCause.Server)
            }

        } else {
            error?.let { handleError(it) }
            hasMoreVideos = false
        }
    }


    /**
     * search video
     */

    fun searchTheWord(keyword: String, searchType: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
            errorEvent.value = ErrorEvent(textRes = R.string.search_text_empty_error)
            return
        }

        when (searchType) {
            "keyboard" -> {
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        searchVideo(keyword)
    }

    private fun searchVideo(keyword: String) {
        changePageState(PageState.SEARCHED)

        if (!hasMoreSearchedVideos)
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val response =
                videoRepositoryUseCase.searchForVideo(page = pageNumSearch, keyword)
                    .also {
                        stopLoading()
                        searchButtonMode.value = SearchButtonMode.CLEAR_READY
                    }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreSearchedVideos = false
                        updatedSearchedVideos.value = arrayListOf()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        searchedFilms.value?.addAll(result)
                        updatedSearchedVideos.value = result.toMutableList()
//                        pageNumSearch += 1
                    }
                }

                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            updatedSearchedVideos.value = arrayListOf()

                        }

                        else -> handleError(response.error)
                    }
                }
            }
        }
    }


    /**
     * update subscription status each time main opens
     */

    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data - System.currentTimeMillis() > 0
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }

    fun sendBannerClickedEvent() {
        eventManager.clickOnBannerEvent()
    }

    fun seenThePromotion(id: String) = baseRepositoryUseCase.seeThePromotion(id)


    /**
     * Firebase send events methods
     */

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    fun clickOnPremiumIconHomePage() {
        eventManager.clickOnPremiumIconHomePage()
    }

    fun clickOnDownloadIconHomePage() {
        eventManager.clickOnDownloadIconHomePage()
    }

    fun sendClickOnFilmIconHomePage() {
        eventManager.clickOnFilmIconHomePage()
    }

    fun sendClickOnCollectionIconHomePage() {
        eventManager.clickOnCollectionIconHomePage()
    }

    fun sendClickOnSearchIconHomePage() {
        eventManager.clickOnSearchIconHomePage()
    }

    fun sendClickOnNoUpdateDialog() {
        eventManager.clickOnNoUpdateDialog()
    }

    fun sendClickOnYesUpdateDialog() {
        eventManager.clickOnYesUpdateDialog()
    }


    /**
     * Media player initialization
     */
    private fun initializeMediaPlayer(context: Context) {
        MusicManager.getInstance().initializeMediaPlayer(context, R.raw.home_audio, true)
    }

    /**
     * Background music initialization
     */


    fun isUserLoggedIn(): Boolean {
        return preferences.isUserLoggedIn()
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }


    /**
     * Firebase send events methods
     */
    fun sendHomeScreenEndListEvent() {
        if (canSendHomeListEvent) {
            eventManager.homeScreenEndList()
            canSendHomeListEvent = false
        }
    }

    /**
     * Firebase send events methods
     */
    fun sendClickOnHomeBanner(parameter: String) {
        eventManager.clickOnHomeBannerEvent(parameter)
    }

    /**
     * Firebase send events methods
     */
    fun sendHomeBannerEndList() {
        if (canSendBannerListEvent) {
            eventManager.scrolledToEndHomeEndList()
            canSendBannerListEvent = false
        }
    }


}