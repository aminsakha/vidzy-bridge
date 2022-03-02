package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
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
    private var hasMoreStories = true

    init {
        resetData()
    }


    fun resetData() {
        stories.value = arrayListOf()
        storiesUpdated.value = arrayListOf()
        noStoriesFound.value = false
        storiesPageNum = 1
        hasMoreStories = true

        getFavouritesList()
    }

    fun getFavouritesList() {
        if (isLoading() || !hasMoreStories)
            return

        startLoading()
        viewModelScope.launch {
            when (val response = favouriteRepositoryUseCase.getFavourites(pageNum = storiesPageNum)
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreStories = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        storiesUpdated.value = result.toMutableList()
                        storiesPageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (storiesPageNum == 1)
                                noStoriesFound.value = true
                            else
                                hasMoreStories = false

                        }
                        else -> handleError(response.error)
                    }
                }
            }
        }
    }

}