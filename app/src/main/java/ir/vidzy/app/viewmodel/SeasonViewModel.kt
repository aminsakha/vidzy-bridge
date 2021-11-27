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
    val seasons: MutableLiveData<MutableList<SeasonModel>> = MutableLiveData()
    val newSeasons: MutableLiveData<SeasonModel> = MutableLiveData()
    val episodes: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val title : MutableLiveData<String> = MutableLiveData()

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    init {
        seasons.value = arrayListOf()

        EventBus.getDefault().register(this)
    }

    fun setSerialIdAndLoadSeasons(serialId: Long) {
        this.serialId = serialId
        getAllSeasonsAndEpisodes()
    }

    fun setSeasonIdAndLoadSeasons(seasonId: Long) {
        this.seasonId = seasonId
        getAllEpisodes()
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
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getSeasonsOfSerialWithEpisodes(serialId).also { stopLoading() }) {
                is Result.Success -> {
                    title.value?.let {
                        sendOpenCollectionEvent(title = it)
                        sendMetrixOpenCollectionEvent(title = it)
                    }
                    if (response.data.isNullOrEmpty()) {
                        if (seasons.value.isNullOrEmpty())
                            noVideosFound.value = true
                    } else {
                        seasons.value = response.data.map { it.toPresentation() }.toMutableList()
                    }
                }
                is Result.Error -> {
                    title.value?.let {
                        sendNotLoadingCollectionSeasonsEvent(title = it)
                        sendMetrixNotLoadingCollectionSeasonsEvent(title = it)
                    }

                    when(response.error) {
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
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getEpisodesOfSeason(seasonId).also { stopLoading() }) {
                is Result.Success -> {
                    title.value?.let {
                        sendOpenSeasonEpisodesEvent(title = it)
                        sendMetrixOpenSeasonEpisodesEvent(title = it)
                    }
                    if (response.data.isNullOrEmpty()) {
                        noVideosFound.value = true
                    } else {
                        episodes.value = response.data.map { it.toPresentation() }.toMutableList()
                    }
                }
                is Result.Error -> {
                    title.value?.let {
                        sendNotLoadingSeasonEpisodesEvent(title = it)
                        sendMetrixNotLoadingSeasonEpisodesEvent(title = it)
                    }
                    when(response.error) {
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
        Logger.d("firebase sendOpenCollectionEvent : collectionTitle = $title")
        firebaseEvent.openCollectionEvent(title)
    }

    private fun sendNotLoadingCollectionSeasonsEvent (title : String){
        Logger.d("firebase sendNotLoadingCollectionSeasonsEvent : collectionTitle = $title")
        firebaseEvent.notLoadingCollectionSeasonsEvent(title)
    }

    private fun sendOpenSeasonEpisodesEvent (title : String){
        Logger.d("firebase sendOpenSeasonEpisodesEvent : seasonTitle = $title")
        firebaseEvent.openSeasonEvent(title)
    }

    private fun sendNotLoadingSeasonEpisodesEvent (title : String){
        Logger.d("firebase sendNotLoadingSeasonEpisodesEvent : seasonTitle = $title")
        firebaseEvent.notLoadingSeasonEpisodesEvent(title)
    }

    /**
     * send metrix events
     */
    private fun sendMetrixOpenCollectionEvent (title : String){
        Logger.d("Metrix sendOpenCollectionEvent : collectionTitle = $title")
        metricsEvent.openCollectionEvent(title)
    }

    private fun sendMetrixNotLoadingCollectionSeasonsEvent (title : String){
        Logger.d("Metrix sendNotLoadingCollectionSeasonsEvent : collectionTitle = $title")
        metricsEvent.notLoadingCollectionSeasonsEvent(title)
    }

    private fun sendMetrixOpenSeasonEpisodesEvent (title : String){
        Logger.d("Metrix sendOpenSeasonEpisodesEvent : seasonTitle = $title")
        metricsEvent.openSeasonEvent(title)
    }

    private fun sendMetrixNotLoadingSeasonEpisodesEvent (title : String){
        Logger.d("Metrix sendNotLoadingSeasonEpisodesEvent : seasonTitle = $title")
        metricsEvent.notLoadingSeasonEpisodesEvent(title)
    }



}