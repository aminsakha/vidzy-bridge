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
import ir.vidzy.app.model.FilmBannerUiModel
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
import ir.vidzy.domain.usecase.video.GetAllFilmsUseCase
import ir.vidzy.domain.usecase.video.GetFilmsBannersUseCase
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltViewModel
class FilmsViewModel
@Inject
constructor(
    private val getAllFilmsUseCase: GetAllFilmsUseCase,
    private val getFilmsBannersUseCase: GetFilmsBannersUseCase,
    private val searchVideoPagingUseCase: SearchVideoPagingUseCase,
    private val isUserAllowedToRateUseCase: IsUserAllowedToRateUseCase,
    private val setRateDontShowDateUseCase: SetRateDontShowDateUseCase,
    private val setRateRememberMeDateUseCase: SetRateRememberMeDateUseCase,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val filmBanners: MutableLiveData<List<FilmBannerUiModel>> = MutableLiveData()
    private var filmPageNum = 1
    private var hasMoreFilms = true
    private val filmItemsSize = 50

    val films: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()

    val showRateDialog: MutableLiveData<Boolean> = MutableLiveData()

    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val filmEmptyState: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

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
        FILMS,
    }

    val pageState: MutableLiveData<PageState> = MutableLiveData()
    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()
    private val searchedFilms: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    val updatedSearchedFilms: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()

    init {
        resetData()
        isUserAllowedToRate()
        changePageState(PageState.FILMS)
        changeSearchButtonState(SearchButtonMode.SEARCH_READY)
    }

    fun firstPageIsLoaded() = filmPageNum == 2

    fun changePageState(pageState: PageState) {
        this.pageState.value = pageState
    }

    fun changeSearchButtonState(buttonState: SearchButtonMode) {
        this.searchButtonMode.value = buttonState
    }

    private fun resetData() {

        filmPageNum = 1
        hasMoreFilms = true
        films.value = arrayListOf()

        getFilmBanners()

        getAllFilms("")
    }

    private fun getFilmBanners() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = getFilmsBannersUseCase()) {
                is ir.vidzy.domain.base.Result.Success -> {

                    if (!result.data.isNullOrEmpty()) {
                        val list = result.data
                        filmBanners.postValue(list.map { it -> it.toPresentation() })
                    }
                }

                is ir.vidzy.domain.base.Result.Error -> {}
            }
        }
    }

    fun getAllFilms(filmName: String) {

        if (isLoading()) return

        if (!hasMoreFilms) return

        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    getAllFilmsUseCase(filmName, filmPageNum, filmItemsSize).also { stopLoading() }
            ) {
                is Result.Success -> {
                    if (result.data.isNullOrEmpty()) {
                        if (filmPageNum != 1) hasMoreFilms = false
                    } else {
                        val list = result.data.map { item -> item.toPresentation() }.toMutableList()
                        films.postValue(list)
                        filmPageNum += 1
                    }
                }

                is Result.Error -> {
                    handleNoSerials(result.error)
                }
            }
        }
    }

    private fun handleNoSerials(error: Error? = null) {
        if (filmPageNum == 1) {
            noVideosFound.value = true
            when (error) {
                is Error.Internet -> setNoInternet()
                else -> filmEmptyState.postValue(EmptyStateCauseUiModel.Server)
            }
        } else {
            error?.let { handleError(it) }
            hasMoreFilms = false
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
                clickOnSearchBoxMovies(keyword)
                sendSearchQueryEnterEvent(searchType = "text", searchQuery = keyword)
                Logger.d("searchButtonMode", "SEARCH_READY: ")
            }

            "voice" -> {
                voiceSearchMoviesPage(keyword)
                sendSearchQueryEnterEvent(searchType = "voice", searchQuery = keyword)
                Logger.d("searchButtonMode", "VOICE_READY: ")
            }
        }

        resetSearchPaging(keyword)
        searchFilm(searchKeyword)
    }

    fun loadMoreSearchedVideos() {
        if (!canTriggerSearchLoadMore()) return
        searchFilm(searchKeyword)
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

    private fun searchFilm(keyword: String) {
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
                                searchType = SearchType.Film,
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
                                updatedSearchedFilms.value = arrayListOf()
                            }
                        } else {
                            val result = response.data.map { it.toPresentation() }
                            val allItems = searchedFilms.value ?: arrayListOf()
                            allItems.addAll(result)
                            searchedFilms.value = allItems
                            updatedSearchedFilms.value = result.toMutableList()
                            if (pageNumSearch == 1) {
                                isFirstSearchPageRendered = true
                            }
                            pageNumSearch += 1
                        }
                    }

                    is Result.Error -> {
                        when (response.error) {
                            is Error.NotFound -> {
                                hasMoreSearchedVideos = false
                                if (pageNumSearch == 1) {
                                    isFirstSearchPageRendered = true
                                    updatedSearchedFilms.value = arrayListOf()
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
        searchedFilms.value = arrayListOf()
        isSearchRequestInFlight = false
        isFirstSearchPageRendered = false
    }

    private fun isTheSameWord(keyword: String): Boolean = searchKeyword == keyword

    /** event */
    private fun sendSearchQueryEnterEvent(searchType: String, searchQuery: String) {
        sendEventUseCase(
            AppAnalyticsEvents.SearchQueryEnter(
                searchType = searchType,
                sourceScreen = SourceScreens.FILM_LIST,
                searchQuery = searchQuery,
            )
        )
    }

    fun sendClickOnFilmBanner(parameter: String) {
        sendEventUseCase(
            AppAnalyticsEvents.BannerClick(
                bannerInfo = parameter,
                sourceScreen = SourceScreens.HOME,
            )
        )
    }

    fun clickOnSearchBoxMovies(name: String) {
        eventManager.clickOnSearchBoxMoviesPage(name)
    }

    fun voiceSearchMoviesPage(name: String) {
        eventManager.voiceSearchMoviesPage(name)
    }

    fun clickOnMovieMoviesPage(name: String) {
        eventManager.clickOnMovieMoviesPage(name)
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
