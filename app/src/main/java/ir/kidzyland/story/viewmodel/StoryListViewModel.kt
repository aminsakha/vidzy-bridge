package ir.kidzyland.story.viewmodel

import android.util.Log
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
import ir.kidzyland.story.model.CollectionModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.UserModel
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
    val category: MutableLiveData<TagTreeModel> = MutableLiveData()
    val categories: MutableLiveData<List<TagTreeModel>> = MutableLiveData()
    private val _categories: MutableList<TagTreeModel> = mutableListOf()
    val collections: MutableLiveData<List<CollectionModel>> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()
    var noDataIsNotVisible = true

    private var pageNum = 1
    private var hasMoreStories = true
    var selectedCategory: String = ""
    var categoryCode: String = ""
    var showLoading = false
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    private val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    private var getStoriesJob: Job? = null
    private var getCollectionJob: Job? = null
    private var getAllCollectionCounter = 0
    var selectedCollectionId: Long? = null

    fun isStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()

    fun isFirstPage() = pageNum == 1

    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenListPageEvent()
    }

    fun getStories(
        categoryName: String,
        collectionId: Long? = null,
    ) {
        selectedCollectionId = collectionId
        if (categoryName == selectedCategory && noDataIsNotVisible) {
            return
        }

        hasMoreStories = true
        pageNum = 1
        clearAdapter.value = true
        selectedCategory = categoryName
        storiesUpdated.value = mutableListOf()
        loadStories()
    }

    fun loadStories() {
        getStoriesJob?.cancel()
        stopLoading()

        Log.d("PAGE", "-----> $pageNum")
        getAllProductsOfCategory()
    }

    private fun getAllProductsOfCategory() {
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllProductsOfCategory(
            categoryName = selectedCategory,pageNum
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

                        // Query Stories have no Paging so add this two lines here
                        sendArriveEndOfStoriesListEvent(selectedCategory)
                        hasMoreStories = true
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> {
                            sendOpenListPageErrorEvent()
                            // show noData
                            if (isFirstPage()) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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
                    if (getAllCollectionCounter < 5) {
                        getAllCollections()
                    } else {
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
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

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

                        // Query Stories have no Paging so add this two lines here
                        sendArriveEndOfStoriesListEvent(selectedCategory)
                        hasMoreStories = false
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> {
                            sendOpenListPageErrorEvent()
                            // show noData
                            if (isFirstPage()) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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

    private fun getAllSubmittedStories() {
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllSubmittedStories(
            page = pageNum,
            pageSize = 15,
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
                            if (pageNum == 1) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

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

                        // Query Stories have no Paging so add this two lines here
                        sendArriveEndOfStoriesListEvent(selectedCategory)
                        hasMoreStories = false
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> {
                            sendOpenListPageErrorEvent()
                            // show noData
                            if (pageNum == 1) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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

    private fun getAllAudioStories() {
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllAudioStories(

            page = pageNum,
            pageSize = 15,
            null,
            null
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
                            if (isFirstPage()) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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

    private fun getStoriesByCategory() {
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        showLoading = true
        startLoading()
        getStoriesJob = storyRepositoryUseCase.getAllProducts(
            name = null,
            page = pageNum,
            pageSize = 15,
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
                            if (pageNum == 1) {
                                storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                            } else {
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

    fun getCategories() {
        startLoading()
        viewModelScope.launch {
            when (
                val result = storyRepositoryUseCase.getAllStoryDynamicTagTree(
                    // remove submitted story category bu commenting this line
//                    listOf(BuildConfig.LIST_TAG_SUBMISSION_CAT_ID)
                ).also {
                    stopLoading()
                }
            ) {
                is Result.Success -> {
                    if (result.data.isNotEmpty()) {
                        val items = result.data.map { it.toPresentation() }
                        _categories.addAll(items)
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

    fun getProfile() {
        profileRepositoryUseCase.getProfile(true).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn) {
                        notLoggedIn.value = true
                    }
                }
            }
        }.launchIn(viewModelScope)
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

    fun sendSelectSubCategoryEvent(subCategory: String) {
        eventManager.selectSubCategoryEvent(subCategory)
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
