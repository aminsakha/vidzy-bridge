package ir.kidzyland.story.viewmodel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.upstream.HttpDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase
) : BaseViewModel() {

    private var userToken: String? = ""

    lateinit var storyModel: StoryModel
    val story: MutableLiveData<StoryModel> = MutableLiveData()

    fun videoModelIsInitialized() = ::storyModel.isInitialized

    private var storyPlayer: SimpleExoPlayer? = null
    val storyIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val storyIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val newStoryIsPlaying: MutableLiveData<String> = MutableLiveData()
    val needSubscription: MutableLiveData<Boolean> = MutableLiveData()
    var sliders: MutableLiveData<List<String>> = MutableLiveData()


    private var readyForFirstTime = true


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()

    fun getStoryTitle(): String = storyModel.storyInfo?.persianName.toString()

    fun getStoryImage(): String? = storyModel.storyInfo?.previewImage

    fun getStorySliders() : List<String>? = storyModel.imagesGallery

    fun isStoryLocked(): Boolean = storyModel.storyInfo?.audioFile.isNullOrBlank()

    //fun isVStoryFaved(): Boolean = storyModel.isFaved

    fun isUserLoggedIn(): Boolean = profileRepositoryUseCase.isLoggedIn()


    init {
        //userToken = videoRepositoryUseCase.getToken()
    }

    /**
     * Video player
     */
    fun isStoryReady(): Boolean = !storyModel.storyInfo?.audioFile.isNullOrBlank()

    fun getPlayer(): SimpleExoPlayer? = storyPlayer

    fun setStory(storyModel: StoryModel) {
        storyPlayer?.apply {
            clearMediaItems()
            stop()
            stopLoading()
        }

        this.storyModel = storyModel

        newStoryIsPlaying.value = storyModel.storyInfo?.persianName
        storyIsLoading.value = true
        readyForFirstTime = true

    }


    fun getOneStory(storyId: Int) {
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSingleStory(storyId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.storyInfo?.audioFile.isNullOrEmpty()
                    //favedStateSwitched.value = result.data.isFaved
                    story.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }


    private fun updateStory(storyModel: StoryModel) {
        this.storyModel = storyModel

        newStoryIsPlaying.value = storyModel.storyInfo?.audioFile

        storyPlayer?.clearMediaItems()
        addVideoToPlayer(storyModel)
    }

    fun initialPlayer(context: Context) {
        if (storyPlayer == null) {
            storyPlayer = SimpleExoPlayer.Builder(context).build()
            storyPlayer?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    super.onPlaybackStateChanged(state)
                    Logger.d("player state changed to : $state")
                    when (state) {
                        Player.STATE_READY -> {
                            storyIsLoading.value = false
                        }
                        Player.STATE_BUFFERING -> storyIsLoading.value = true
                        Player.STATE_ENDED -> storyIsPlaying.value = false
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    super.onIsPlayingChanged(isPlaying)
                    storyIsPlaying.value = isPlaying
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    super.onMediaItemTransition(mediaItem, reason)
                    Logger.d("onMedia item transition ${mediaItem?.mediaMetadata?.title} , reason : $reason")
                    mediaItem?.mediaMetadata?.title.toString().let {
                        if (it.isNotEmpty() && it != "null" && reason != MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED)
                            newStoryIsPlaying.value = it
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)
                    storyIsLoading.value = false
                    error.cause?.let { it ->
                        if (it is HttpDataSource.InvalidResponseCodeException) {
                            when (it.responseCode) {
                                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                                    refreshTokenAndSetMediaSource()
                                }
                                HttpURLConnection.HTTP_NOT_FOUND -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                                }
                                HttpURLConnection.HTTP_FORBIDDEN -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error_forbidden)
                                }
                                else -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error)
                                    storyPlayer?.let { player ->
                                        player.retry()
                                    }
                                }
                            }
                        } else {
                            errorEvent.value =
                                ErrorEvent(textRes = R.string.story_play_source_error)
                            storyPlayer?.let { player ->
                                player.retry()
                            }
                        }
                    } ?: kotlin.run {
                        errorEvent.value = ErrorEvent(textRes = R.string.story_play_unknown_error)
                    }
                }
            })
        }
    }

    private fun refreshTokenAndSetMediaSource() {
        viewModelScope.launch {
            storyIsLoading.value = true
            when (val result = storyRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    userToken = result.data
                    addVideoToPlayer(storyModel)
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun createStoryUrlFromHash(storyHash: String): String =
        BuildConfig.STORY_BASE_URL + storyHash

    private fun addVideoToPlayer(storyModel: StoryModel) {
        createMediaSource(storyModel)?.let { mediaItem ->
            storyPlayer?.apply {
                clearMediaItems()
                stop(true)
                setMediaSource(mediaItem)
                playWhenReady = true
                storyIsLoading.value = true
                prepare()
            }
        }
    }


    private fun createMediaSource(storyModel: StoryModel): MediaSource? {
        storyModel.storyInfo?.audioFile?.let { hash ->
            val dataSourceFactory: DataSource.Factory = DefaultHttpDataSource.Factory()
                .setUserAgent("ExoPlayer_Story")
                .setDefaultRequestProperties(hashMapOf("Authorization" to "Bearer $userToken"))
            return ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(
                    MediaItem.Builder()
                        .setUri(createStoryUrlFromHash(hash))
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(storyModel.storyInfo.persianName)
                                .build()
                        )
                        .build()
                )

        }

        return null
    }

    fun playStory() {
        storyPlayer?.apply {
            play()
        }
    }

    fun pausePlayer() {
        storyPlayer?.apply { pause() }
    }

    fun releasePlayer() {
        storyPlayer?.apply {
            release()
            storyPlayer = null
        }
    }

    fun isVideoLoading(): Boolean = storyIsLoading.value == true

    /**
     * Get video's hash
     */

    fun getStory() {
        viewModelScope.launch {
            storyIsLoading.value = true
            Logger.d("SingleVideoViewModel" , "entityId = ${storyModel.entityId}")
            when (val result = storyRepositoryUseCase.getSingleStory(storyModel.entityId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.storyInfo?.audioFile.isNullOrEmpty()

                    if (storyModel.storyInfo?.audioFile.isNullOrBlank())
                        updateStory(result.data.toPresentation())
                }
                is Result.Error -> {
                    storyIsLoading.value = false
                    handleError(result.error)
                }
            }
        }
    }

    /**
     * handle payment
     */
/*    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        if (!paid.isNullOrEmpty() && paid == "True") {
            secondsLeft?.let {
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
            }
            setVideo(videoModel)
            getVideo()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)

    }*/

}