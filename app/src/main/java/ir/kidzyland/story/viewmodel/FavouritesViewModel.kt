package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCases,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    private val stories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    private var storiesPageNum = 1
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

     val favesListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun isFavStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()


    init {
        isMute.value = isMusicMute()
        resetData()
    }


    fun resetData() {
        stories.value = arrayListOf()
        storiesUpdated.value = arrayListOf()
        storiesPageNum = 1

        getFavouritesList()
    }

    fun getFavouritesList() {
        if (isLoading())
            return

        favesListEmptyStateCause.postValue(EmptyStateCause.None)
        startLoading()
        viewModelScope.launch {
            when (val response = favouriteRepositoryUseCase.getFavourites()
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        favesListEmptyStateCause.postValue(EmptyStateCause.Data)
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        storiesUpdated.value = result.toMutableList()
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.Internet -> favesListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        is Error.Unknown -> favesListEmptyStateCause.postValue(EmptyStateCause.Server)
                        is Error.NotFound -> favesListEmptyStateCause.postValue(EmptyStateCause.Data)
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
        clickOnMuteUnMuteButtonEvent()
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            setMusicMute(true)
        } else {
            MusicManager.getInstance().unMuteMusic()
            setMusicMute(false)
        }
    }


    private fun clickOnMuteUnMuteButtonEvent (){
        eventManager.clickOnMuteUnMuteButtonEvent()
    }

    fun openStoryFromFavoritePage(entityId: Long, title: String) {
        eventManager.openStoryFromFavoritePage(entityId, title)
    }

    private fun setMusicMute(mute: Boolean) {
        isMute.value = mute
        profileRepositoryUseCase.setMusicMute(mute)
    }

    private fun isMusicMute(): Boolean =
        profileRepositoryUseCase.isMusicMute()
}