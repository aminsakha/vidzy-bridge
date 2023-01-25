package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.*
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    companion object {
        private const val SLIDERS_TAG_NAME = "بنرها"
        private const val SLIDERS_CATEGORY_HASH_SANDBOX = "9QXHKS9UA7GE43N3"
        private const val SLIDERS_CATEGORY_HASH_PRODUCTION = "TCA251EIEF8BJQCA"
    }

    val storyListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val categories: MutableLiveData<List<TagTreeModel>> = MutableLiveData()

    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()
    private val _categories: MutableList<TagTreeModel> = mutableListOf()
    val sliders: MutableLiveData<List<BannerModel>> = MutableLiveData()


    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    private var pageNum = 1
    private var hasMoreStories = true
    var selectedCategory: String = ""
    var showLoading = true
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()


    fun isStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()
    fun isSlidersLoaded() = !sliders.value.isNullOrEmpty()
    fun isCategoriesLoaded() = !categories.value.isNullOrEmpty()
    fun isFirstPage() = pageNum == 1


    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenListPageEvent()
    }


    fun getAllTags() {
        startLoading()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getAllStoryDynamicTagTree().also {
                stopLoading()
            }) {
                is Result.Success -> {
                    _categories.add(
                        TagTreeModel(
                            0,
                            SLIDERS_TAG_NAME,
                            SLIDERS_TAG_NAME,
                            if (BuildConfig.DEBUG) SLIDERS_CATEGORY_HASH_SANDBOX else SLIDERS_CATEGORY_HASH_PRODUCTION,
                            null,
                            null,
                            null,
                            "1",
                            true
                        )
                    )
                    if (result.data.isNotEmpty()) {
                        _categories.addAll(result.data.map { it.toPresentation() })
                        categories.value = _categories
                    }
                }
                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }
            }
        }
    }

    fun selectNewCategories(category: String) {
        sendSelectCategoryEvent(category)
        hasMoreStories = true
        pageNum = 1
        clearAdapter.value = true
        selectedCategory = category
        storiesUpdated.value = mutableListOf()
        if (category == SLIDERS_TAG_NAME)
            getSliders()
        else
            getStoriesByCategory()
    }


    fun getSliders() {
        startLoading()
        showLoading = true
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSliders().also { stopLoading() }) {
                is Result.Success -> {
                    if (result.data.isNotEmpty())
                        sliders.value = result.data.map { it.toPresentation() }
                }
                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }
            }
        }
    }

    fun getStoriesByCategory() {
        if (isLoading())
            return
        if (!hasMoreStories)
            return

        storyListEmptyStateCause.postValue(EmptyStateCause.None)
        startLoading()

        showLoading = isFirstPage()
        viewModelScope.launch {
            when (val response =
                storyRepositoryUseCase.getAllProducts(
                    name = null,
                    page = pageNum,
                    pageSize = 9,
                    tags = null,
                    tagTrees = listOf(selectedCategory)
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        if (isFirstPage()) {
                            storiesUpdated.value = mutableListOf()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        } else {
                            sendArriveEndOfStoriesListEvent(selectedCategory)
                            hasMoreStories = false
                        }
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        storiesUpdated.value = result.toMutableList()
                        pageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            sendOpenListPageErrorEvent()
                            // show noData
                            if (pageNum == 1)
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            else {
                                sendArriveEndOfStoriesListEvent(selectedCategory)
                                hasMoreStories = false
                            }

                        }
                        is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> {
                            sendOpenListPageErrorEvent()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                        }
                    }
                }
            }
        }

    }

    fun getListOfStories() {
        if (isLoading())
            return
        if (!hasMoreStories)
            return

        storyListEmptyStateCause.postValue(EmptyStateCause.None)
        startLoading()
        showLoading = false
        viewModelScope.launch {
            when (val response =
                storyRepositoryUseCase.getAllAudioStories(
                    page = pageNum,
                    pageSize = 9,
                    query = null,
                    tags = null
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreStories = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        storiesUpdated.value = result.toMutableList()
                        pageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            sendOpenListPageErrorEvent()
                            // show noData
                            if (pageNum == 1)
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            else
                                hasMoreStories = false

                        }
                        is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        is Error.Unknown -> {
                            sendOpenListPageErrorEvent()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                        }
                        else -> {
                            sendOpenListPageErrorEvent()
                            handleError(response.error)
                        }
                    }
                }
            }
        }
    }

    fun getSelectedSlider(position: Int): BannerModel? {
        sliders.value?.let {
            return when (position) {
                0 -> it.last()
                it.size + 1 -> it[0]
                else -> it[position - 1]
            }
        }
        return null
    }

    fun getProfile() {
        profileRepositoryUseCase.getProfile(true).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        notLoggedIn.value = true
                }
            }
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

    private fun sendOpenListPageEvent() {
        eventManager.openListPageEvent()
    }

    private fun sendOpenListPageErrorEvent() {
        eventManager.openListPageErrorEvent()
    }

    private fun sendSelectCategoryEvent(category: String) {
        eventManager.selectCategoryEvent(category)
    }

    private fun sendArriveEndOfStoriesListEvent(category: String) {
        eventManager.arriveEndOfStoriesListEvent(category)
    }


}