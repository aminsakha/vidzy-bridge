package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.BannerModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager,

    ) : BaseViewModel() {
    val newsListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val banners: MutableLiveData<List<BannerModel>> = MutableLiveData()
    var noDataIsNotVisible = true
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    fun isBannersLoaded() = !banners.value.isNullOrEmpty()

    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenNewsPageEvent()
    }

    fun getBanners() {
        startLoading()
        viewModelScope.launch {
            val bannerItems: MutableList<BannerModel> = mutableListOf()
            when (val result = storyRepositoryUseCase.getSliders().also { stopLoading() }) {
                is Result.Success -> {
                    result.data.map { it.toPresentation() }.toMutableList().forEach { item ->
                        if (item.bannerType == BannerType.SLIDER) {
                            bannerItems.add(item)
                        }
                    }

                    if (bannerItems.isNotEmpty())
                        banners.value = bannerItems
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> newsListEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> newsListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> newsListEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }

                else -> {
                    newsListEmptyStateCause.postValue(EmptyStateCause.Server)
                }
            }
        }
    }

    fun getSelectedSlider(position: Int): BannerModel? {
        banners.value?.let {
            return it[position]
        }
        return null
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

    /**
     * send firebase events
     */

    private fun sendOpenNewsPageEvent() {
        eventManager.openNewsPageEvent()
    }

    fun sendBannerClickedEvent() {
        eventManager.bannerClickedEvent()
    }

    fun sendSearchFromNewsPage() {
        eventManager.searchFromNewsPage()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}