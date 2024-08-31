package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.containForbiddenNames
import ir.vidzy.app.util.extension.containPhoneNumber
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    // favourites
    val favouritesVideos: MutableLiveData<List<Video>> = MutableLiveData()



    // favourites
    fun getFavourites() {
        startLoading()
        viewModelScope.launch {
            when (val result = favouriteRepositoryUseCase.getFavourites(1).also { stopLoading() }) {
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
                favouriteRepositoryUseCase.removeFromFavourites(
                    entityId,
                    postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.deleteFav(postId)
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
     * event
     */
    fun sendOpenSubscriptionFromProfilePage() {
        eventManager.openSubscriptionFromProfilePage()
    }

    fun sendClickOnSetting() {
        eventManager.clickOnSettingIconProfilePage()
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