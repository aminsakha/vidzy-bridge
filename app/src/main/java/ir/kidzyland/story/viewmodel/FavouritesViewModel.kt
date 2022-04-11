package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCases
) : BaseViewModel() {


    private val stories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val noStoriesFound: MutableLiveData<Boolean> = MutableLiveData()
    private var storiesPageNum = 1
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    fun isFavStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()


    init {
        isMute.value = MusicManager.getInstance().isMute
        resetData()
    }


    fun resetData() {
        stories.value = arrayListOf()
        storiesUpdated.value = arrayListOf()
        noStoriesFound.value = false
        storiesPageNum = 1

        getFavouritesList()
    }

    fun getFavouritesList() {
        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val response = favouriteRepositoryUseCase.getFavourites()
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        noStoriesFound.value = true
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        storiesUpdated.value = result.toMutableList()
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                                noStoriesFound.value = true
                        }
                        else -> handleError(response.error)
                    }
                }
            }
        }
    }

    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            isMute.value = true
        } else {
            MusicManager.getInstance().unMuteMusic()
            isMute.value = false
        }
    }



}