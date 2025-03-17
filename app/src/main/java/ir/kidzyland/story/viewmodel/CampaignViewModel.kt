package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.CampaignRepositoryUseCases
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CampaignViewModel @Inject constructor(
    private val campaignRepositoryUseCases: CampaignRepositoryUseCases,
    private val eventManager: EventManager,
) : BaseViewModel() {

    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val campaignEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    val currentState: MutableLiveData<CampaignState> = MutableLiveData()
    val campaignDescription: MutableLiveData<String?> = MutableLiveData()
    val campaignButtonTitle: MutableLiveData<String?> = MutableLiveData()
    val campaignTitle: MutableLiveData<String> = MutableLiveData()
    val userStoryDoneCount: MutableLiveData<Int> = MutableLiveData()
    val userStoryDoneListIds: MutableLiveData<MutableList<Long?>> = MutableLiveData()
    val doneStoryEntityId: MutableLiveData<Long> = MutableLiveData()
    private var _userStoryDoneListIds: MutableList<Long?> = mutableListOf()
    var storyDoubleDialogShowedList: MutableLiveData<MutableList<Long>> = MutableLiveData()
    val campaignStories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()

    var campaignTagTreeId: String? = null
    private var campaignTagTreeName: String? = null
    private var hasMoreStories = true
    private var pageNum = 1
    private var getStoriesJob: Job? = null
    var campaignDoneShowed : Boolean = false

    fun isUserLogin() = campaignRepositoryUseCases.isUserLogin()


    enum class CampaignState {
        GUID,
        LIST,
    }

    init {
        isMute.value = MusicManager.getInstance().isMute
        storyDoubleDialogShowedList.value = mutableListOf()
        showGuid()
    }

    fun showGuid() {
        changeState(CampaignState.GUID)
    }

    fun showList() {
        getUserStoryStatics(campaignTagTreeId)
        changeState(CampaignState.LIST)
    }

    fun isLisState() = currentState.value == CampaignState.LIST

    private fun changeState(newState: CampaignState) {
        if (currentState.value == newState) {
            return
        }
        currentState.value = newState
    }


    fun getGuid() {
        startLoading()
        viewModelScope.launch {

            when (val result =
                campaignRepositoryUseCases.getGuid().also { stopLoading() }) {
                is Result.Success -> {
                    result.data[0]?.let {
                        campaignTitle.value = it.title
                        campaignDescription.value = it.guidDescription
                        campaignButtonTitle.value = it.buttonTitle
                        campaignTagTreeId = it.tagTreeId
                        campaignTagTreeName = it.tagTreeName
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> campaignEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> campaignEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> campaignEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }
            }
        }
    }

    fun getUserStoryStatics(tagTreeId: String?) {
        startLoading()
        viewModelScope.launch {

            when (val result =
                campaignRepositoryUseCases.getUserStoryStatics(tagTreeId).also { stopLoading() }) {
                is Result.Success -> {
                    userStoryDoneCount.value = result.data.totalReadCount
                    userStoryDoneListIds.value = result.data.storyIds
                    _userStoryDoneListIds.clear()
                    _userStoryDoneListIds.addAll(result.data.storyIds)
                    checkCampaignDoneList(_userStoryDoneListIds)
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> campaignEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> campaignEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> campaignEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }

                else -> {}
            }
        }
    }

    private fun checkCampaignDoneList(doneListIds: MutableList<Long?>) {
        if (campaignStories.value.isNullOrEmpty()) {
            getAllCampaignStories()
        } else if (doneListIds.size > 0){
            campaignStories.value?.map {
                if (doneListIds.contains(it.entityId)){
                    it.isDoneInCampaign = true
                    doneStoryEntityId.value = it.entityId
                }
            }
        }
    }

    fun getAllCampaignStories() {
        if (isLoading()) {
            return
        }

        if (!hasMoreStories) {
            return
        }

        campaignEmptyStateCause.postValue(EmptyStateCause.None)

        startLoading()
        getStoriesJob = campaignRepositoryUseCases.getAllCampaignStories(
            page = pageNum,
            pageSize = 20,
            campaignTagTreeName.toString()

        ).onEach { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        if (pageNum == 1) {
                            campaignStories.value = mutableListOf()
                            campaignEmptyStateCause.postValue(EmptyStateCause.Data)
                        } else {
                            hasMoreStories = false
                        }
                    } else {

                        val items = result.data.map {
                            it.toPresentation()
                        }

                        items.map {
                            it.isDoneInCampaign =
                                (_userStoryDoneListIds.contains(element = it.entityId))
                        }

                        campaignStories.value = items.toMutableList()
                        pageNum += 1
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (pageNum == 1) {
                                campaignEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
                                hasMoreStories = false
                            }
                        }

                        is Error.Internet -> campaignEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> {
                            campaignEmptyStateCause.postValue(EmptyStateCause.Server)
                        }
                    }
                }
            }
            stopLoading()
        }.launchIn(viewModelScope)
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

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}
