package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.initOnce
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class SeasonViewModel @ViewModelInject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) : BaseViewModel() {

    private var serialId: Long by initOnce()
    private var seasonId: Long by initOnce()
    private var isSerial : Boolean = false
    private var isSeason : Boolean = false
    val seasons: MutableLiveData<MutableList<SeasonModel>> = MutableLiveData()
    val newSeasons: MutableLiveData<SeasonModel> = MutableLiveData()
    val episodes: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val title : MutableLiveData<String> = MutableLiveData()

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    fun isSeasonDataLoaded () = !seasons.value.isNullOrEmpty() || !episodes.value.isNullOrEmpty()

    init {
        seasons.value = arrayListOf()

        EventBus.getDefault().register(this)
    }

    fun sendClickOnVideo(title: String) {
        firebaseEvent.clickOnVideo(title)
        metricsEvent.clickOnVideo(title)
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

    fun reloadData (){
        if(isSerial){
            getAllSeasonsAndEpisodes()
        }
        else{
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

    fun isSubscriptionActivated() : Boolean = (subscriptionTimeEnds - System.currentTimeMillis() > 0)

    private fun getAllSeasonsAndEpisodes() {
        if (isLoading())
            return

        startLoading()
        noConnectionError.value = false
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getSeasonsOfSerialWithEpisodes(serialId).also { stopLoading() }) {
                is Result.Success -> {
                    title.value?.let {
                        sendOpenCollectionEvent(title = it)
                    }
                    if (response.data.isNullOrEmpty()) {
                        if (seasons.value.isNullOrEmpty())
                            noVideosFound.value = true
                    } else {
                        seasons.value = response.data.map { it.toPresentation() }.toMutableList()
                    }
                }
                is Result.Error -> {
                    when(response.error) {
                        is Error.Network -> {
                            noConnectionError.value = true
                        }
                        is Error.NotFound -> noVideosFound.value = true
                        else -> handleError(response.error)
                    }
                }
            }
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
        noConnectionError.value = false
        val seasonItem = season.toPresentation()
        newSeasons.value = seasonItem
        seasons.value?.add(seasonItem)
    }


    private fun getAllEpisodes() {
        if (isLoading())
            return

        startLoading()
        noConnectionError.value = false
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getEpisodesOfSeason(seasonId).also { stopLoading() }) {
                is Result.Success -> {
                    title.value?.let {
                        sendOpenSeasonEpisodesEvent(title = it)
                    }
                    if (response.data.isNullOrEmpty()) {
                        noVideosFound.value = true
                    } else {
                        episodes.value = response.data.map { it.toPresentation() }.toMutableList()
                    }
                }
                is Result.Error -> {
                    when(response.error) {
                        is Error.Network -> noConnectionError.value = true
                        is Error.NotFound -> noVideosFound.value = true
                        else -> handleError(response.error)
                    }
                }
            }
        }

    }

    override fun onCleared() {
        EventBus.getDefault().unregister(this)
        super.onCleared()
    }

    /**
     * send firebase events
     */
    private fun sendOpenCollectionEvent (title : String){
        firebaseEvent.openCollectionEvent(title)
        metricsEvent.openCollectionEvent(title)

    }

    private fun sendOpenSeasonEpisodesEvent (title : String){
        firebaseEvent.openSeasonEvent(title)
        metricsEvent.openSeasonEvent(title)
    }




}