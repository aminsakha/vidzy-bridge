package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.favorite.GetFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val sendEventUseCase: ISendEventUseCase
) : BaseViewModel() {


    // favourites
    val favouritesVideos: MutableLiveData<List<Video>> = MutableLiveData()


    // favourites
    fun getFavourites() {
        startLoading()
        viewModelScope.launch {
            when (val result = getFavoritesUseCase(1).also { stopLoading() }) {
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
                removeFromFavoritesUseCase(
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

    /** event */
    fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = AppAnalyticsEvents.SourceScreens.FAVORITE
            )
        )
    }

}
