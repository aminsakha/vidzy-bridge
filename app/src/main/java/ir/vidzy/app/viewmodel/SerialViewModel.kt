package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.R
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.SeasonUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.serial.GetSeasonsOfSerialWithEpisodesUseCase
import ir.vidzy.domain.usecase.video.DislikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.LikeProductToggleActionUseCase
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class SerialViewModel
@Inject
constructor(
    private val getSeasonsOfSerialWithEpisodesUseCase: GetSeasonsOfSerialWithEpisodesUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val likeProductToggleActionUseCase: LikeProductToggleActionUseCase,
    private val dislikeProductToggleActionUseCase: DislikeProductToggleActionUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    private var serialId: Long? = null
    val seasons: MutableLiveData<MutableList<SeasonUiModel>> = MutableLiveData()
    val videosEmptyState: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()
    val serial: MutableLiveData<VideoUiModel> = MutableLiveData()

    val activityInfoUiModel: MutableLiveData<ActivityInfoUiModel> = MutableLiveData()
    val isActivityInfoIsLoading: MutableLiveData<Boolean> = MutableLiveData()

    fun isDataLoaded() = !seasons.value.isNullOrEmpty()

    fun getSerialId() = this.serialId

    fun isUserActivityDataLoaded() = this.activityInfoUiModel.value != null

    fun getEntityId() = serial.value?.entityId

    init {
        seasons.value = arrayListOf()
    }

    fun setSerialIdAndLoadSeasons(serialId: Long) {
        this.serialId = serialId
        getAllSeasonsAndEpisodes()
    }

    fun reloadData() {
        getAllSeasonsAndEpisodes()
    }

    private fun getAllSeasonsAndEpisodes() {
        if (isLoading()) return
        serialId?.let {
            startLoading()
            videosEmptyState.postValue(EmptyStateCauseUiModel.None)
            viewModelScope.launch {
                delay(2000)
                when (
                    val response = getSeasonsOfSerialWithEpisodesUseCase(it).also { stopLoading() }
                ) {
                    is Result.Success -> {
                        seasons.value = response.data.map { it.toPresentation() }.toMutableList()

                        getActivityInfo()
                    }

                    is Result.Error -> {
                        when (response.error) {
                            is Error.Internet ->
                                videosEmptyState.postValue(EmptyStateCauseUiModel.Internet)
                            is Error.Unknown ->
                                videosEmptyState.postValue(EmptyStateCauseUiModel.Server)
                            is Error.NotFound ->
                                videosEmptyState.postValue(EmptyStateCauseUiModel.Data)
                            else -> handleError(response.error)
                        }
                    }
                }
            }
        } ?: run { errorEvent.value = ErrorEvent("", R.string.season_there_is_problem) }
    }

    fun getTitle(entityId: Long) {
        viewModelScope.launch {
            when (val result = getVideoUseCase(entityId)) {
                is Result.Success -> {
                    serial.value = result.data.toPresentation()
                    sendContentSeasonViewEvent(serial.value?.title ?: "")
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    /** send firebase events */
    private fun sendContentSeasonViewEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.ContentSeasonView(
                contentTitle = contentTitle,
                sourceScreen = SourceScreens.DEEPLINK,
            )
        )
    }

    /** activity info */
    fun getActivityInfo() {
        isActivityInfoIsLoading.value = true
        serial.value?.let {
            viewModelScope.launch {
                when (val result = getUserProductInfoUseCase(it.entityId)) {
                    is Result.Success -> {
                        activityInfoUiModel.value = result.data.toPresentation()
                        isActivityInfoIsLoading.value = false
                    }

                    else -> {
                        isActivityInfoIsLoading.value = false
                    }
                }
            }
        }
    }

    fun likeOrRemoveProduct() {
        activityInfoUiModel.value?.let { activityInfoModel ->
            viewModelScope.launch {
                when (
                    val result =
                        likeProductToggleActionUseCase(
                                postId = activityInfoModel.postId,
                                isLiked = activityInfoModel.liked,
                            )
                            .also { isActivityInfoIsLoading.value = false }
                ) {
                    is Result.Success -> {
                        if (activityInfoModel.liked) activityInfoModel.removeLike()
                        else activityInfoModel.like()

                        this@SerialViewModel.activityInfoUiModel.value = activityInfoModel
                    }

                    is Result.Error -> {
                        likeDislikeHandelError(result.error)
                    }
                }
            }
        }
    }

    fun dislikeOrRemoveProduct() {
        activityInfoUiModel.value?.let { activityInfoModel ->
            viewModelScope.launch {
                when (
                    val result =
                        dislikeProductToggleActionUseCase(
                                postId = activityInfoModel.postId,
                                isDisliked = activityInfoModel.disliked,
                            )
                            .also { isActivityInfoIsLoading.value = false }
                ) {
                    is Result.Success -> {
                        if (activityInfoModel.disliked) activityInfoModel.removeDisLike()
                        else activityInfoModel.disLike()

                        this@SerialViewModel.activityInfoUiModel.value = activityInfoModel
                    }

                    is Result.Error -> {
                        likeDislikeHandelError(result.error)
                    }
                }
            }
        }
    }

    private fun likeDislikeHandelError(e: Error) {
        if (e == Error.NotLoggedIn)
            errorEvent.value = ErrorEvent(textRes = R.string.serial_must_login)
        else errorEvent.value = e.toEvent()
    }
}
