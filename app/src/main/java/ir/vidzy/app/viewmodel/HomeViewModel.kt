package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.HomeGroupUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toHome
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.firstPageResult
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.usecase.character.GetCollectionCharacterUseCase
import ir.vidzy.domain.usecase.search.SearchVideoPagingUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import ir.vidzy.domain.usecase.video.GetHomeDataUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val getHomeDataUseCase: GetHomeDataUseCase,
    private val searchVideoPagingUseCase: SearchVideoPagingUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
    private val getCollectionCharacterUseCase: GetCollectionCharacterUseCase,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    // videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<HomeGroupUiModel>> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    private var canSendHomeListEvent = true
    private var canSendBannerListEvent = true

    /** search */
    val pageState: MutableLiveData<PageState> = MutableLiveData()
    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()
    private var searchKeyword: String = ""
    private var pageNumSearch = 1
    private var hasMoreSearchedVideos = true
    val updatedSearchedVideos: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    private val searchedFilms: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()

    enum class SearchButtonMode {
        SEARCH_READY,
        CLEAR_READY,
    }

    fun isSearchedState() = this.pageState.value == PageState.SEARCHED

    enum class PageState {
        SEARCHED,
        VIDEOS,
    }

    init {
        // set initial value
        homeVideos.value = arrayListOf()
        loadHomeData()
        updateActiveSubscriptionStatus()
        changePageState(PageState.VIDEOS)
        changeSearchButtonState(SearchButtonMode.SEARCH_READY)
    }

    /** search state */
    fun changeSearchButtonState(buttonState: SearchButtonMode) {
        this.searchButtonMode.value = buttonState
    }

    fun changePageState(pageState: PageState) {
        this.pageState.value = pageState
    }

    /** Get home page lists */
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
        if (!hasMoreVideos) return

        startLoading()
        videoEmptyState.postValue(EmptyStateCauseUiModel.None)

        viewModelScope.launch {
            when (val response = getHomeDataUseCase(1)) {
                is Result.Success -> {
                    if (response.data.isNotEmpty()) {
                        Logger.d(
                            "HomeViewModel",
                            "Home groups from API: ${
                                response.data.joinToString { group ->
                                    "${group.title}:${group.type}"
                                }
                            }",
                        )
                        val videoList = response.data.map { it.toPresentation() }.toMutableList()
                        val characterListResult =
                            async { getCollectionCharacterUseCase(1, 50) }.await()
                        when (characterListResult) {
                            is Result.Success -> {
                                if (characterListResult.data.isNotEmpty()) {
                                    val characterList = characterListResult.data
                                    videoList.add(
                                        3,
                                        HomeGroupUiModel(
                                            "کاراکترها",
                                            categoryImageHash = null,
                                            items =
                                                characterList
                                                    .map { item -> item.toHome() }
                                                    .toMutableList(),
                                            type = HomeProductType.Characters,
                                            englishTagName = "",
                                        ),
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
                videoEmptyState.postValue(EmptyStateCauseUiModel.Internet)
            }

            else -> videoEmptyState.postValue(EmptyStateCauseUiModel.Server)
        }
    }

    /** search video */
    fun searchTheWord(keyword: String, searchType: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
            errorEvent.value = ErrorEvent(textRes = R.string.search_text_empty_error)
            return
        }

        when (searchType) {
            "keyboard" -> {
                sendSearchQueryEnterEvent(searchType = "text", searchQuery = keyword)
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                sendSearchQueryEnterEvent(searchType = "voice", searchQuery = keyword)
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        resetSearchPaging(keyword)
        searchVideo(searchKeyword)
    }

    fun loadMoreSearchedVideos() {
        if (pageState.value != PageState.SEARCHED) return
        if (searchKeyword.isBlank()) return
        searchVideo(searchKeyword)
    }

    private fun searchVideo(keyword: String) {
        changePageState(PageState.SEARCHED)

        if (!hasMoreSearchedVideos) return

        if (isLoading()) return

        startLoading()
        viewModelScope.launch {
            when (
                val response =
                    searchVideoPagingUseCase(
                            pageSize = 50,
                            name = keyword,
                            searchType = SearchType.Home,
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
                            updatedSearchedVideos.value = arrayListOf()
                        }
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        val allItems = searchedFilms.value ?: arrayListOf()
                        allItems.addAll(result)
                        searchedFilms.value = allItems
                        updatedSearchedVideos.value = result.toMutableList()
                        pageNumSearch += 1
                    }
                }

                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            hasMoreSearchedVideos = false
                            if (pageNumSearch == 1) {
                                updatedSearchedVideos.value = arrayListOf()
                            }
                        }

                        else -> handleError(response.error)
                    }
                }
            }
        }
    }

    private fun resetSearchPaging(keyword: String) {
        searchKeyword = keyword
        pageNumSearch = 1
        hasMoreSearchedVideos = true
        searchedFilms.value = arrayListOf()
    }

    /** update subscription status each time main opens */
    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = updateSubscriptionStatusUseCase()) {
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

    /** Firebase send events methods */
    fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.HOME))
    }

    private fun sendSearchQueryEnterEvent(searchType: String, searchQuery: String) {
        sendEventUseCase(
            AppAnalyticsEvents.SearchQueryEnter(
                searchType = searchType,
                sourceScreen = SourceScreens.HOME,
                searchQuery = searchQuery,
            )
        )
    }

    fun sendCategoryMoreClickEvent(categoryTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.CategoryMoreClick(categoryTitle)
        )
    }

    fun sendContentSeasonViewEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.ContentSeasonView(
                contentTitle = contentTitle, sourceScreen = SourceScreens.HOME
            )
        )
    }

    fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = SourceScreens.HOME
            )
        )
    }

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    fun sendClickOnFilmIconHomePage() {
        eventManager.clickOnFilmIconHomePage()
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

    fun sendBannerClickEvent(parameter: String) {
        sendEventUseCase(
            AppAnalyticsEvents.BannerClick(
                bannerInfo = parameter,
                sourceScreen = SourceScreens.HOME,
            )
        )
    }

    fun clickOnSearchBoxHomePage(name: String) {
        eventManager.clickOnSearchBoxHomePage(name)
    }

    fun voiceSearchHomePage(name: String) {
        eventManager.voiceSearchHomePage(name)
    }
}
