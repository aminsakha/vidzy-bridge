package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.favorite.GetFavouritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavouritesUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val removeFromFavouritesUseCase: RemoveFromFavouritesUseCase,
    private val getFavouritesUseCase: GetFavouritesUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    // favourites
    val favouritesVideos: MutableLiveData<List<Video>> = MutableLiveData()


    // favourites
    fun getFavourites() {
        startLoading()
        viewModelScope.launch {
            when (val result = getFavouritesUseCase(1).also { stopLoading() }) {
                is Result.Success -> {
                    val list = result.data
                    if (!list.isNullOrEmpty()) {
                        favouritesVideos.value =
                            list.toMutableList()
                    } else {
                        favouritesVideos.value = arrayListOf()
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        Error.EmptyResult -> {
                            favouritesVideos.value = arrayListOf()
                        }

                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        }
    }

    fun removeFromFavourites(entityId: Long, postId: Long) {
        viewModelScope.launch {
            startLoading()
            when (val result =
                removeFromFavouritesUseCase(
                    entityId,
                    postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {

                    // delete
                    messageEvent.value =
                        MessageEvent(textRes = R.string.video_remove_from_favourite)

                    getFavourites()
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }


    /**
     * setting
     */
    fun settingIconIsClicked(): Boolean {
        return profileRepositoryUseCase.settingIconIsClicked()
    }

    fun setSettingIconIsClicked() {
        profileRepositoryUseCase.setSettingIconIsClicked()
    }


}
