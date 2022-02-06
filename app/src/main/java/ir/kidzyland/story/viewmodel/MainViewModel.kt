package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val storyRepositoryUseCase: StoryRepositoryUseCase) :
    BaseViewModel() {

    val widthOfBgInDp: MutableLiveData<Int> = MutableLiveData()
    var heightOfBgInDp: MutableLiveData<Int> = MutableLiveData()


    val stories: MutableLiveData<List<StoryModel>> = MutableLiveData()
    val positions: MutableList<StoryPosition> = mutableListOf()

    fun isStoriesLoaded() = !stories.value.isNullOrEmpty()

    init {
        stories.value = mutableListOf()
        getAllAudioStoriesOfMainPage()

    }


    private fun getAllAudioStoriesOfMainPage() {
        if (!hasConnection())
            return
        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getAllAudioStories(1, 35, null, null)) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        stories.value = result.data.map { it.toPresentation() }
                    }
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
            stopLoading()
        }
    }


}