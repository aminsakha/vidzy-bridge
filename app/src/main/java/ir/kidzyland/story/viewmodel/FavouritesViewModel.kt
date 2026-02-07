package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.favorite.DeleteFavoriteUseCase
import ir.kidzyland.domain.usecases.favorite.GetAllFavoritesUseCase
import ir.kidzyland.domain.usecases.favorite.UnFavoritePostUseCase
import ir.kidzyland.story.R

import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val getAllFavoritesUseCase: GetAllFavoritesUseCase,
    private val unFavoritePostUseCase: UnFavoritePostUseCase,
    private val deleteFavoriteUseCase: DeleteFavoriteUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    val allStoriesPaging = MutableStateFlow<PagingData<StoryUiModel>>(PagingData.empty())
    val unFavSuccess = MutableLiveData<StoryUiModel>()

    init {
        getAllFavouritesStories()
    }

    fun getAllFavouritesStories() {
        viewModelScope.launch {
            getAllFavoritesUseCase()
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    allStoriesPaging.emit(pagingData.map { it.toPresentation() })
                }
        }
    }

    fun unFaveStory(story: StoryUiModel) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoadingMore()
        viewModelScope.launch {
            when (
                val result =
                    unFavoritePostUseCase(story.id).also { stopLoading() }
            ) {
                is Result.Success -> {
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav
                        )
                    deleteFavoriteUseCase(story.id)
                    sendRemoveFavoriteEvent(story.entityId, story.persianName)
                    allStoriesPaging.value =
                        allStoriesPaging.value.filter { it.entityId != story.entityId }
                    unFavSuccess.value = story
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun sendRemoveFavoriteEvent(entityId: Long, title: String?) {
        eventManager.removeFavoriteStory(
            entityId,
            title,
            EventManager.DetailsPlace.DETAILS_ACTIVITY
        )
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}
