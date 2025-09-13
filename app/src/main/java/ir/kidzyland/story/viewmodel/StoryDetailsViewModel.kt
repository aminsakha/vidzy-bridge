package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryDetailsViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val eventManager: EventManager,

) : BaseViewModel() {

    var storyStation: EventManager.StoryStationType = EventManager.StoryStationType.NOT_SET
    var submitted: Boolean = false
    var isCampaign: Boolean = false
    val story: MutableLiveData<StoryModel> = MutableLiveData()
    val storyRate: MutableLiveData<Float> = MutableLiveData()
    val totalStoryRate: MutableLiveData<Int> = MutableLiveData()
    val isFav: MutableLiveData<Boolean> = MutableLiveData()
    val isDownloaded: MutableLiveData<Boolean> = MutableLiveData()
    var storyId: Long? = null

    var isGuestClicked = false

    fun getProfile() {
        profileRepositoryUseCase.getProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn) {
                        notLoggedIn.value = true
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun getOneStory(entityId: Long) {
        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    storyRepositoryUseCase.getSingleStory(entityId).also { stopLoading() }
            ) {
                is Result.Success -> {
                    story.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun favStory(story: StoryModel) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    favouriteRepositoryUseCases.favPost(story.id).also { stopLoading() }
            ) {
                is Result.Success -> {
                    if (result.data.favorite) {
                        isFav.value = true
                        story.isFaved = true
                        messageEvent.value =
                            MessageEvent(
                                textRes = R.string.story_details_add_to_favourites,
                                iconRes = R.drawable.ic_fav_star
                            )
                        favouriteRepositoryUseCases.insertFav(story.id)
                        sendAddToFavoriteEvent(story.entityId, story.persianName)
                    } else {
                        isFav.value = false
                        story.isFaved = false
                        messageEvent.value =
                            MessageEvent(
                                textRes = R.string.story_details_remove_from_favourites,
                                iconRes = R.drawable.ic_fav
                            )
                        favouriteRepositoryUseCases.deleteFav(story.id)
                        sendRemoveFavoriteEvent(story.entityId, story.persianName)
                    }
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    fun getFavFromDb(postId: Long) {
        viewModelScope.launch {
            when (val result = favouriteRepositoryUseCases.isFav(postId)) {
                true -> {
                    isFav.value = true
                }

                false -> {
                    isFav.value = false
                }
            }
        }
    }

    fun getIsStoryDownloaded(entityId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            when (storyRepositoryUseCase.isStoryExist(entityId)) {
                true -> {
                    isDownloaded.postValue(true)
                }

                false -> {
                    isDownloaded.postValue(false)
                }
            }
        }
    }

    /*
    Rate report
     */
    private var canOneMoreTryForGetRating = true
    fun getStoryRateById(id: Long) {
        viewModelScope.launch {
            when (
                val result =
                    storyRepositoryUseCase.getRateStoryReport(id)
            ) {
                is Result.Success -> {
                    storyRate.value = result.data.averageRating
                    totalStoryRate.value = result.data.totalRatings
                    canOneMoreTryForGetRating = true
                }

                is Result.Error -> {
                    if (canOneMoreTryForGetRating) {
                        story.value?.entityId.let {
                            getStoryRateById(story.value!!.entityId)
                        }
                        canOneMoreTryForGetRating = false
                    }
                }
            }
        }
    }

    /**
     * send events
     */

    fun sendClickOnShare() {
        eventManager.clickOnShare(story.value?.persianName.toString(), story.value?.entityId!!)
    }

    fun isUserLoggedIn(): Boolean {
        return profileRepositoryUseCase.isLoggedIn()
    }

    fun sendGuestOpenLoginPageFromStoryEvent() {
        eventManager.guestOpenLoginPageFromStoryEvent(storyId ?: 0, story.value?.persianName ?: "")
    }

    fun prepareGuestClickEvent() {
        isGuestClicked = true
    }

    fun sendOpenStoryAsGuestEvent() {
        eventManager.openStoryAsGuestEvent(storyId ?: 0, story.value?.persianName ?: "")
        isGuestClicked = false
    }

    private fun sendAddToFavoriteEvent(entityId: Long, title: String?) {
        eventManager.addFavoriteStory(entityId, title, EventManager.DetailsPlace.DETAILS_ACTIVITY)
    }

    private fun sendRemoveFavoriteEvent(entityId: Long, title: String?) {
        eventManager.removeFavoriteStory(
            entityId,
            title,
            EventManager.DetailsPlace.DETAILS_ACTIVITY
        )
    }

    fun sendOpenStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.openStoryByStationEvent(title, stationType)
    }

    fun sendPlaySubmittedStoryEvent(title: String) {
        eventManager.playSubmittedStoryEvent(title)
    }

    fun sendOpenSubmittedStoryEvent(title: String) {
        eventManager.openSubmittedStoryEvent(title)
    }

    fun sendPlayStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.playStoryByStationEvent(title, stationType)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}
