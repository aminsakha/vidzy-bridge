package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryDetailsViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases
) :
    BaseViewModel() {

    val story: MutableLiveData<StoryModel> = MutableLiveData()
    val isFav: MutableLiveData<Boolean> = MutableLiveData()


    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }


    fun favStory(storyId: Long) {
        if (!hasConnection())
            return

        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val result =
                favouriteRepositoryUseCases.favPost(storyId).also { stopLoading() }) {
                is Result.Success -> {
                    if (result.data.favorite) {
                        isFav.value = true
                        messageEvent.value =
                            MessageEvent(textRes = R.string.story_details_add_to_favourites)
                        favouriteRepositoryUseCases.insertFav(storyId)
                    } else {
                        isFav.value = false
                        messageEvent.value =
                            MessageEvent(textRes = R.string.story_details_remove_from_favourites)
                        favouriteRepositoryUseCases.deleteFav(storyId)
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





}