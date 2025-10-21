package ir.kidzyland.story.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCases,
    private val eventManager: EventManager
) : BaseViewModel() {


    val allStoriesPaging = MutableStateFlow<PagingData<StoryModel>>(PagingData.empty())

    init {
        getAllFavouritesStories()
    }

    fun getAllFavouritesStories() {
        viewModelScope.launch {
            favouriteRepositoryUseCase.getAllFavouritesStories()
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    allStoriesPaging.emit(pagingData.map { it.toPresentation() })
                }
        }
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}