package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.initOnce
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@HiltViewModel
class SeasonViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    private var serialId: Long? = null
    private var seasonId: Long? = null
    private var isSerial: Boolean = false
    private var isSeason: Boolean = false
    val seasons: MutableLiveData<MutableList<SeasonModel>> = MutableLiveData()
    val newSeasons: MutableLiveData<SeasonModel> = MutableLiveData()
    val episodes: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val title: MutableLiveData<String> = MutableLiveData()

    val needToCloseActivity: MutableLiveData<Boolean> = MutableLiveData()

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    fun isDataLoaded() = !seasons.value.isNullOrEmpty() || !episodes.value.isNullOrEmpty()

    init {
        seasons.value = arrayListOf()
        needToCloseActivity.value = false
        EventBus.getDefault().register(this)
    }

    fun setSerialIdAndLoadSeasons(serialId: Long) {
        this.serialId = serialId
        this.isSerial = true
        this.isSeason = false
        getAllSeasonsAndEpisodes()
    }

    fun setSeasonIdAndLoadSeasons(seasonId: Long) {
        this.seasonId = seasonId
        this.isSeason = true
        this.isSerial = false
        getAllEpisodes()
    }

    fun reloadData() {
        if (isSerial) {
            getAllSeasonsAndEpisodes()
        } else {
            getAllEpisodes()
        }
    }

    /**
     * get subscription time ends onResume
     */

    fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()
        if (subscriptionTimeEnds - System.currentTimeMillis() > 0)
            subscriptionActivated.value = true
    }

    fun isSubscriptionActivated(): Boolean = (subscriptionTimeEnds - System.currentTimeMillis() > 0)

    private fun getAllSeasonsAndEpisodes() {
        if (isLoading())
            return
        serialId?.let {
            startLoading()
            videosEmptyState.postValue(EmptyStateCause.None)
            viewModelScope.launch {
                when (val response =
                    serialRepositoryUseCase.getSeasonsOfSerialWithEpisodes(it)
                        .also { stopLoading() }) {
                    is Result.Success -> {
                        title.value?.let {
                            sendOpenCollectionEvent(title = it)
                        }
                        if (response.data.isNullOrEmpty()) {
                            if (seasons.value.isNullOrEmpty())
                                videosEmptyState.postValue(EmptyStateCause.Data)
                        } else {
                            seasons.value =
                                response.data.map { it.toPresentation() }.toMutableList()
                        }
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
            needToCloseActivity.value = true
        }
    }

    fun getTitle(entityId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(entityId)) {
                is Result.Success -> {
                    title.value = result.data.name
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onOneSeasonDataReceived(season: Season) {
        if (isLoading())
            stopLoading()
        videosEmptyState.postValue(EmptyStateCause.None)
        val seasonItem = season.toPresentation()
        newSeasons.value = seasonItem
        seasons.value?.add(seasonItem)
    }


    private fun getAllEpisodes() {
        if (isLoading())
            return
        if (seasonId != null) {
            startLoading()
            videosEmptyState.postValue(EmptyStateCause.None)
            viewModelScope.launch {
                when (val response =
                    serialRepositoryUseCase.getEpisodesOfSeason(seasonId!!)
                        .also { stopLoading() }) {
                    is Result.Success -> {
                        title.value?.let {
                            sendOpenSeasonEpisodesEvent(title = it)
                        }
                        if (response.data.isNullOrEmpty()) {
                            videosEmptyState.postValue(EmptyStateCause.Data)
                        } else {
                            episodes.value =
                                response.data.map { it.toPresentation() }.toMutableList()
                        }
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
        } else {
            errorEvent.value = ErrorEvent("", R.string.season_there_is_problem)
            needToCloseActivity.value = true
        }

    }

    override fun onCleared() {
        EventBus.getDefault().unregister(this)
        super.onCleared()
    }

    /**
     * send firebase events
     */
    fun sendClickOnVideo(title: String , type:ProductType) {
        eventManager.clickOnVideo(title,type)
    }

    private fun sendOpenCollectionEvent(title: String) {
        eventManager.openCollectionEvent(title)
    }

    private fun sendOpenSeasonEpisodesEvent(title: String) {
        eventManager.openSeasonEvent(title)
    }


}