package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.FilmBannerModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.RateRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class FilmsViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val rateRepositoryUseCase: RateRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val filmBanners: MutableLiveData<MutableList<FilmBannerModel>> = MutableLiveData()
    private var filmPageNum = 1
    private var hasMoreFilms = true
    private val filmItemsSize = 50

    val films: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()

    val showRateDialog: MutableLiveData<Boolean> = MutableLiveData()

    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val filmEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()

    init {
        resetData()
        isUserAllowedToRate()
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
            when (val result = videoRepositoryUseCase.getFilmsBanners()) {
                is ir.vidzy.domain.base.Result.Success -> {

                    if (!result.data.isNullOrEmpty()) {
                        result.data[0].let {
                            filmBanners.postValue(
                                arrayListOf(it.toPresentation())
                                    .toMutableList()
                            )
                        }
                    }

                }

                is ir.vidzy.domain.base.Result.Error -> {

                }

            }
        }
    }

    fun getAllFilms(filmName: String) {

        if (isLoading())
            return

        if (!hasMoreFilms)
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                videoRepositoryUseCase.getAllFilms(filmName, filmPageNum, filmItemsSize)
                    .also { stopLoading() }) {
                is ir.vidzy.domain.base.Result.Success -> {
                    if (result.data.isNullOrEmpty()) {
                        if (filmPageNum != 1)
                            hasMoreFilms = false
                    } else {
                        val list = result.data.map { item -> item.toPresentation() }.toMutableList()
                        films.postValue(list)
                        filmPageNum += 1
                    }
                }

                is ir.vidzy.domain.base.Result.Error -> {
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
                else -> filmEmptyState.postValue(EmptyStateCause.Server)
            }

        } else {
            error?.let { handleError(it) }
            hasMoreFilms = false
        }
    }

    /**
     * film banner
     */

    fun sendClickOnFilmBanner() {
        eventManager.clickOnFilmBanner()
    }

    /**
     * Rate
     */

    private fun isUserAllowedToRate() {
        viewModelScope.launch {
            when (val result = rateRepositoryUseCase.isUserAllowedToRate(BuildConfig.FLAVOR)) {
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
        rateRepositoryUseCase.setDontShowDate(Calendar.getInstance().time)
    }

    fun setRememberMeDate() {
        rateRepositoryUseCase.setRememberMeDate(Calendar.getInstance().time)
    }


}