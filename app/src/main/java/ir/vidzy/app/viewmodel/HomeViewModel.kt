package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toHome
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.usecase.character.GetCollectionCharacterUseCase
import ir.vidzy.domain.usecase.search.SearchVideoUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val searchVideoUseCase: SearchVideoUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val getCollectionCharacterUseCase: GetCollectionCharacterUseCase,
    private val eventManager: EventManager,
) : BaseViewModel() {


    //videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<HomeGroupModel>> = MutableLiveData()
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

    fun isSearchedState() = this.pageState.value == PageState.SEARCHED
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

    private fun getHomeData() {
        if (!hasMoreVideos)
            return

        startLoading()
        videoEmptyState.postValue(EmptyStateCause.None)

        viewModelScope.launch {
            when (val response = videoRepositoryUseCase.getHomeData(1)) {
                is Result.Success -> {
                    if (response.data.isNotEmpty()) {
                        Logger.d(
                            "HomeViewModel",
                            "Home groups from API: ${
                                response.data.joinToString { group ->
                                    "${group.title}:${group.type}"
                                }
                            }"
                        )
                        val videoList = response.data.map { it.toPresentation() }.toMutableList()
                        val characterListResult = async {
                            getCollectionCharacterUseCase(1, 50)
                        }.await()
                        when (characterListResult) {
                            is Result.Success -> {
                                if (characterListResult.data.isNotEmpty()) {
                                    val characterList = characterListResult.data
                                    videoList.add(
                                        3,
                                        HomeGroupModel(
                                            "کاراکترها",
                                            categoryImageHash = null,
                                            items =
                                                characterList.map { item -> item.toHome() }
                                                    .toMutableList(),
                                            type = HomeProductType.Characters,
                                            englishTagName = "",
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
            stopLoading()
        }
    }

    private fun handleNoVideo(error: Error? = null) {
        when (error) {
            is Error.Internet -> {
                videoEmptyState.postValue(EmptyStateCause.Internet)
            }

            else -> videoEmptyState.postValue(EmptyStateCause.Server)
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
                clickOnSearchBoxHomePage(keyword)
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                voiceSearchHomePage(keyword)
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
                searchVideoUseCase(
                    page = pageNumSearch,
                    searchText = keyword,
                    type = SearchType.Home
                )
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

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    result.data?.let {
                        hasPremiumService.value = result.data - System.currentTimeMillis() > 0
                    }
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }


    /**
     * Firebase send events methods
     */

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    fun clickOnPremiumIconHomePage() {
        eventManager.clickOnPremiumIconHomePage()
    }

    fun sendClickOnFilmIconHomePage() {
        eventManager.clickOnFilmIconHomePage()
    }

    fun sendClickOnCollectionIconHomePage() {
        eventManager.clickOnCollectionIconHomePage()
    }

    fun sendClickOnTagGroupHomePage(tag: String) {
        eventManager.clickOnTagHomePage(tag)
    }

    fun clickOnSerialSearchedHomeEvent(name: String) {
        eventManager.clickOnSerialSearchedHomeEvent(name)
    }

    fun clickOnMovieSearchedHomeEvent(name: String) {
        eventManager.clickOnMovieSearchedHomeEvent(name)
    }

    fun clickOnSerialHomeEvent(name: String) {
        eventManager.clickOnSerialHomeEvent(name)
    }

    fun clickOnMovieHomeEvent(name: String) {
        eventManager.clickOnMovieHomeEvent(name)
    }

    fun sendHomeScreenEndListEvent() {
        if (canSendHomeListEvent) {
            eventManager.homeScreenEndList()
            canSendHomeListEvent = false
        }
    }

    fun sendClickOnHomeBanner(parameter: String) {
        eventManager.clickOnHomeBannerEvent(parameter)
    }

    fun clickOnSearchBoxHomePage(name: String) {
        eventManager.clickOnSearchBoxHomePage(name)
    }

    fun voiceSearchHomePage(name: String) {
        eventManager.voiceSearchHomePage(name)
    }


}
