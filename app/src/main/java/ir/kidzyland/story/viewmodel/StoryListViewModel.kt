package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.*
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val storyListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val categories: MutableLiveData<List<TagTreeModel>> = MutableLiveData()
    val collections: MutableLiveData<List<CollectionModel>> = MutableLiveData()

    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()
    private val _categories: MutableList<TagTreeModel> = mutableListOf()
    val sliders: MutableLiveData<List<BannerModel>> = MutableLiveData()
    var noDataIsNotVisible = true


    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    private var pageNum = 1
    private var hasMoreStories = true
    var selectedCategory: String = ""
    var selectedParentHash: String = ""
    var showLoading = true
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    private var getStoriesJob: Job? = null
    private var getCollectionJob: Job? = null

    private var getAllCollectionCounter = 0


    fun isStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()
    fun isSlidersLoaded() = !sliders.value.isNullOrEmpty()
    fun isCategoriesLoaded() = !categories.value.isNullOrEmpty()
    fun isCollectionLoaded() = !collections.value.isNullOrEmpty()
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
                    if (result.data.isNotEmpty()) {
                        val items = result.data.map { it.toPresentation() }
                        _categories.addAll(items)
                        _categories[0].selected = true
                        categories.value = _categories
                        selectNewCategories(_categories[0].name.toString(), _categories[0])
                    }
                }

                is Result.Error -> {
                    sendOpenListPageErrorEvent()
                    when (result.error) {
                        is Error.NotFound -> storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }
            }
        }
    }

    fun selectNewCategories(
        categoryName: String,
        categoryModel: TagTreeModel? = null,
        collectionId: Long? = null
    ) {

        if (categoryName == selectedCategory && noDataIsNotVisible)
            return
        sendSelectCategoryEvent(categoryName)
        getStoriesJob?.cancel()
        stopLoading()

        hasMoreStories = true
        pageNum = 1
        clearAdapter.value = true
        selectedCategory = categoryName
        storiesUpdated.value = mutableListOf()
        when (categoryModel?.code) {
            BuildConfig.SLIDERS_TAG_UNIQUE_ID -> getSliders()
            BuildConfig.LIST_TAG_NEW_CAT_ID, BuildConfig.LIST_TAG_FAV_CAT_ID -> getStoriesByQuery(
                categoryModel.code,
                selectedCategory
            )

            else -> {
                if (collectionId != null) {
                    getAllCollectionAudioStories(collectionId)
                } else
                    getStoriesByCategory()
            }
        }
    }

    fun getAllCollections() {
        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        getCollectionJob = storyRepositoryUseCase.getAllCollections().onEach { result ->
            when (result) {
                is Result.Success -> {
                    getAllCollectionCounter = 0
                    collections.value = result.data.map { it.toPresentation() }
                }

                is Result.Error -> {
                    getAllCollectionCounter += 1
                    if (getAllCollectionCounter < 5)
                        getAllCollections()
                    else {
                        when (result.error) {
                            is Error.Internet -> storyListEmptyStateCause.postValue(EmptyStateCause.Internet)
                            else -> storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                        }
                    }
                }
            }

        }.launchIn(viewModelScope)
    }

    private fun getAllCollectionAudioStories(collectionId: Long) {
        if (isLoading())
            return
        if (!hasMoreStories)
            return

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllCollectionAudioStories(
            collectionId = collectionId
        ).onEach { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        if (isFirstPage()) {
                            storiesUpdated.value = mutableListOf()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        } else {
                            sendArriveEndOfStoriesListEvent(selectedCategory)
                            hasMoreStories = false
                        }
                    } else {
                        val items = result.data.map { it.toPresentation() }
                        storiesUpdated.value = items.toMutableList()
                        pageNum += 1
                    }
                }

                is Result.Error -> {
                    when (result.error) {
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
            stopLoading()
        }.launchIn(viewModelScope)
    }

    private fun getStoriesByQuery(code: String, category: String) {
        if (isLoading())
            return
        if (!hasMoreStories)
            return

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getQueryStories(
            code = code,
            category
        ).onEach { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        if (isFirstPage()) {
                            storiesUpdated.value = mutableListOf()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        } else {
                            sendArriveEndOfStoriesListEvent(selectedCategory)
                            hasMoreStories = false
                        }
                    } else {
                        val items = result.data.map { it.toPresentation() }
                        storiesUpdated.value = items.toMutableList()
                        pageNum += 1
                    }
                }

                is Result.Error -> {
                    when (result.error) {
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
            stopLoading()
        }.launchIn(viewModelScope)
    }

    fun getSliders() {
        showLoading = true
        startLoading()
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

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllProducts(
            name = null,
            page = pageNum,
            pageSize = 9,
            tags = null,
            tagTrees = listOf(selectedCategory)
        ).onEach { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        if (isFirstPage()) {
                            storiesUpdated.value = mutableListOf()
                            storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                        } else {
                            sendArriveEndOfStoriesListEvent(selectedCategory)
                            hasMoreStories = false
                        }
                    } else {
                        val items = result.data.map { it.toPresentation() }
                        storiesUpdated.value = items.toMutableList()
                        pageNum += 1
                    }
                }

                is Result.Error -> {
                    when (result.error) {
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
            stopLoading()
        }.launchIn(viewModelScope)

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
            return it[position]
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

    fun sendSearchFromCategoryEvent() {
        eventManager.searchFromCategory()
    }

    private fun sendArriveEndOfStoriesListEvent(category: String) {
        eventManager.arriveEndOfStoriesListEvent(category)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}