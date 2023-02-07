package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.FilmBannerModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilmsViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel() {

    val filmBanners: MutableLiveData<MutableList<FilmBannerModel>> = MutableLiveData()
    private var filmPageNum = 1
    private var hasMoreFilms = true
    private val filmItemsSize = 100

    val films: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()

    init {
        resetData()
    }

    private fun resetData() {

        filmPageNum = 1
        hasMoreFilms = true
        films.value = arrayListOf()

        getFilmBanners()

        getAllFilms("")

    }

    fun getFilmBanners() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = videoRepositoryUseCase.getFilmsBanners()) {
                is ir.vidzy.domain.base.Result.Success -> {

                    result.data[0].let {
                        filmBanners.postValue(
                            arrayListOf(it.toPresentation())
                                .toMutableList()
                        )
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
                    val list = result.data.map { item -> item.toPresentation() }.toMutableList()
                    films.postValue(list)
                }
                is ir.vidzy.domain.base.Result.Error -> {

                }
            }
        }
    }

}