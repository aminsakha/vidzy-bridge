package ir.kidzyland.story.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase
) :
    BaseViewModel() {

    companion object {
        const val MIN_RAM_REQUIRED = 1100
    }

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    val stories: MutableLiveData<List<StoryModel>> = MutableLiveData()
    val positions: MutableList<StoryPosition> = mutableListOf()
    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    fun isStoriesLoaded() = !stories.value.isNullOrEmpty()

    init {
        isMute.value = false
        stories.value = mutableListOf()
        getAllAudioStoriesOfMainPage()

    }

    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }

    fun getUserName(context: Context): String? = profileUpdated.value?.getDisplayName(context)

    fun getUserAge(): Int = profileUpdated.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = profileUpdated.value?.avatar


    private fun getAllAudioStoriesOfMainPage() {
        if (!hasConnection())
            return
        if (isLoading())
            return

        val tags = listOf("Homepage")
        startLoading()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getAllAudioStories(1, 35, null, tags)) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        stories.value = result.data.map { it.toPresentation() }
                    }
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
            stopLoading()
        }
    }


    /**
     * handle payment
     */
/*    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let { seconds ->
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(seconds.toInt() * 1000L)
                subscriptionTimeEnds = seconds.toLong()
            }
            subscriptionActivated.value = true
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
    }*/


    /**
     * start playing song
     */
    fun playMainIntro(context: Context) {
        viewModelScope.launch {
            if (MusicManager.getInstance().mediaPlayer == null) {
                delay(500)
                MusicManager.getInstance().play(context, R.raw.home_main_intro, true)
            }
        }
    }

    fun stopMainInto() {
        MusicManager.getInstance().stopMusic()
    }

    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            isMute.value = true
        } else {
            MusicManager.getInstance().unMuteMusic()
            isMute.value = false
        }
    }


}