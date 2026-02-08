package ir.vidzy.tv.movie

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.usecase.general.SetRateDontShowDateUseCase
import ir.vidzy.domain.usecase.general.SetRateRememberMeDateUseCase
import ir.vidzy.domain.usecase.video.GetAllFilmsPagingUseCase
import ir.vidzy.domain.usecase.video.GetFilmsBannersUseCase
import ir.vidzy.tv.coreUi.component.model.BannerSliderModel
import ir.vidzy.tv.coreUi.component.model.toSliderModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MoviesListViewModel @Inject constructor(
    private val getAllFilmsPagingUseCase: GetAllFilmsPagingUseCase,
    private val getFilmsBannersUseCase: GetFilmsBannersUseCase,
    private val setRateDontShowDateUseCase: SetRateDontShowDateUseCase,
    private val setRateRememberMeDateUseCase: SetRateRememberMeDateUseCase,
) : BaseViewModel<MoviesListViewModel.State, MoviesListViewModel.Event>(State()) {

    data class State(
        val movies: MutableStateFlow<PagingData<VideoModel>> = MutableStateFlow(PagingData.empty()),
        val banner: ImmutableList<BannerSliderModel> = persistentListOf()
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun onLaunch() {
        getFilmBanners()
        getAllFilms()
    }

    private fun getFilmBanners() {
        loadResult(
            state = UiState.NotLoaded,
            call = { getFilmsBannersUseCase() },
            result = {
                it.onData { data ->
                    if (data.isNotEmpty()) {
                        setState {
                            copy(
                                banner = data.map { it -> it.toSliderModel() }.toImmutableList()
                            )
                        }
                    }
                }
                it.onError { e ->
                    if (e.error is Error.ServerError)
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    text = e.error.message,
                                    state = KidzyToastState.Error
                                )
                            )
                        )
                }
            }
        )
    }

    fun getAllFilms() {
        viewModelScope.launch {
            getAllFilmsPagingUseCase()
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(
                            movies = MutableStateFlow(
                                pagingData.map { it.toPresentation() }
                            )
                        )
                    }
                }
        }
    }


    /**
     * search video
     */

    /*fun searchTheWord(keyword: String, searchType: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
//            errorEvent.value = ErrorEvent(textRes = R.string.search_text_empty_error)
            return
        }

        searchFilm(keyword)
    }*/

    private fun searchFilm(keyword: String) {
        /*  changePageState(PageState.SEARCHED)


          if (!hasMoreSearchedVideos)
              return

          startLoading()
          viewModelScope.launch {
              when (val response =
                  videoRepositoryUseCase.searchFilm(page = pageNumSearch, keyword)
                      .also {
                          stopLoading()
                          searchButtonMode.value = SearchButtonMode.CLEAR_READY
                      }) {
                  is ir.vidzy.domain.base.Result.Success -> {
                      if (response.data.isNullOrEmpty()) {
                          hasMoreSearchedVideos = false
                          updatedSearchedFilms.value = arrayListOf()
                      } else {
                          val result = response.data.map { it.toPresentation() }
                          searchedFilms.value?.addAll(result)
                          updatedSearchedFilms.value = result.toMutableList()
  //                        pageNumSearch += 1
                      }
                  }

                  is Result.Error -> {
                      when (response.error) {
                          is Error.NotFound -> {
                              // show noData
                              updatedSearchedFilms.value = arrayListOf()

                          }

                          else -> handleError(response.error)
                      }
                  }
              }
          }*/
    }

    private fun isUserAllowedToRate() {
//        viewModelScope.launch {
//            when (val result = rateRepositoryUseCase.isUserAllowedToRate(BuildConfig.FLAVOR)) {
//                is Result.Success -> {
////                    showRateDialog.value = result.data
//                }
//
//                is Result.Error -> {
////                    showRateDialog.value = false
////                    Logger.d(result.error.toString())
//                }
//            }
//        }
    }

    fun setDontShowDate() {
        setRateDontShowDateUseCase(Calendar.getInstance().time)
    }

    fun setRememberMeDate() {
        setRateRememberMeDateUseCase(Calendar.getInstance().time)
    }

}