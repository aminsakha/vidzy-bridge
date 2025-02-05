package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SerialViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    private var serialId: Long? = null
    val seasons: MutableLiveData<MutableList<SeasonModel>> = MutableLiveData()
    val videosEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val serial: MutableLiveData<VideoModel> = MutableLiveData()

    val activityInfoModel: MutableLiveData<ActivityInfoModel> = MutableLiveData()
    val isActivityInfoIsLoading: MutableLiveData<Boolean> = MutableLiveData()


    fun isDataLoaded() = !seasons.value.isNullOrEmpty()

    fun getSerialId() = this.serialId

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

    fun isLoggedIn() = profileRepositoryUseCase.isLoggedIn()


    private fun getAllSeasonsAndEpisodes() {
        if (isLoading())
            return
        serialId?.let {
            startLoading()
            videosEmptyState.postValue(EmptyStateCause.None)
            viewModelScope.launch {
                delay(2000)
                when (val response =
                    serialRepositoryUseCase.getSeasonsOfSerialWithEpisodes(it)
                        .also { stopLoading() }) {
                    is Result.Success -> {
                        seasons.value =
                            response.data.map { it.toPresentation() }.toMutableList()

                        getActivityInfo()
                    }

                    is Result.Error -> {
                        when (response.error) {
                            is Error.Internet -> videosEmptyState.postValue(EmptyStateCause.Internet)
                            is Error.Unknown -> videosEmptyState.postValue(EmptyStateCause.Server)
                            is Error.NotFound -> videosEmptyState.postValue(EmptyStateCause.Data)
                            else -> handleError(response.error)
                        }
                    }
                }
            }
        } ?: run {
            errorEvent.value = ErrorEvent("", R.string.season_there_is_problem)
        }
    }

    fun getTitle(entityId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(entityId)) {
                is Result.Success -> {
                    serial.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }


    fun isLoggedIn(): Boolean {
        return profileRepositoryUseCase.isLoggedIn()
    }


    /**
     * send firebase events
     */
    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    private fun sendOpenCollectionEvent(title: String) {
        eventManager.openCollectionEvent(title)
    }

    fun clickOnSeasonDetail(name: String) {
        eventManager.clickOnSeasonDetail(name)
    }

    fun autoPlayTeaser(name: String) {
        eventManager.autoPlayTeaser(name)
    }


    /**
     * activity info
     */

    fun getActivityInfo() {
        isActivityInfoIsLoading.value = true
        serial.value?.let {
            viewModelScope.launch {
                when (val result = videoRepositoryUseCase.getUserActivityInfo(it.entityId)
                    .also { isActivityInfoIsLoading.value = false }) {
                    is Result.Success -> {
                        activityInfoModel.value = result.data.toPresentation()
                    }

                    else -> {

                    }
                }
            }

        }
    }


    fun likeOrRemoveProduct() {
        if (isLoggedIn()) {
            activityInfoModel.value?.let { activityInfoModel ->
                viewModelScope.launch {
                    when (val result =
                        if (activityInfoModel.liked) videoRepositoryUseCase.removeLikeProduct(
                            activityInfoModel.postId,
                            activityInfoModel.entityId
                        ) else videoRepositoryUseCase.likeProduct(
                            activityInfoModel.postId,
                            activityInfoModel.entityId
                        ).also { isActivityInfoIsLoading.value = false }) {
                        is Result.Success -> {
                            this@SerialViewModel.activityInfoModel.value =
                                result.data.toPresentation()
                        }

                        is Result.Error -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        } else {
            errorEvent.value = ErrorEvent("باید ورود یا ثبت نام کنی ):")
        }
    }


    fun dislikeOrRemoveProduct() {
        if (isLoggedIn()) {
            activityInfoModel.value?.let { activityInfoModel ->
                viewModelScope.launch {
                    when (val result =
                        if (activityInfoModel.disliked) videoRepositoryUseCase.removeDislikeProduct(
                            activityInfoModel.postId,
                            activityInfoModel.entityId
                        ) else videoRepositoryUseCase.dislikeProduct(
                            activityInfoModel.postId,
                            activityInfoModel.entityId
                        )
                            .also { isActivityInfoIsLoading.value = false }) {
                        is Result.Success -> {
                            this@SerialViewModel.activityInfoModel.value =
                                result.data.toPresentation()
                        }

                        is Result.Error -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        } else {
            errorEvent.value = ErrorEvent("باید ورود یا ثبت نام کنی ):")
        }
    }

}