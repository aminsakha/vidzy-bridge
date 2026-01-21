package ir.vidzy.tv.home

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.usecase.character.GetCollectionCharacterUseCase
import ir.vidzy.tv.coreUi.component.model.BannerSliderModel
import ir.vidzy.tv.coreUi.component.model.toSliderModel
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.HomeGroupModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val getCollectionCharacterUseCase: GetCollectionCharacterUseCase,
) : BaseViewModel<HomeViewModel.State, HomeViewModel.Event>(State()) {

    data class State(
        val searchText: String = "",
        val videosListState: UiState<List<HomeSection>> = UiState.NotLoaded,
        val videoList: UiState<List<HomeGroupModel>> = UiState.NotLoaded,
        val banners: ImmutableList<BannerSliderModel> = persistentListOf(),
        var pageNumber: Int = 1,
        val hasMoreItem: Boolean = true,
        val hasPremiumService: Boolean = false,
        val isServerError: Boolean = false,
        val isInternetError: Boolean = false,
        val isNoData: Boolean = false
    )

    fun clearErrorState() {
        setState {
            copy(
                isServerError = false,
                isInternetError = false,
                isNoData = false
            )
        }
    }

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun searchText(text: String) {
        setState {
            copy(searchText = text)
        }
    }

    fun onLaunch() {
        clearErrorState()
        loadHomeData()
        updateActiveSubscriptionStatus()
    }


    /**
     * Get home page lists
     */

    fun loadHomeData() {
        viewModelScope.launch {
            getHomeData()
            if (currentState.videoList.data.isNullOrEmpty()) {
                setState {
                    copy(
                        hasMoreItem = true,
                        pageNumber = 1,
                        isNoData = false
                    )
                }
                getHomeData()
            }
        }
    }

    private fun getHomeData() {
        loadResult(
            state = currentState.videosListState,
            call = { videoRepositoryUseCase.getHomeData(page = 1) },
            result = {
                setState { copy(videosListState = it) }

                it.onData { data ->
                    handleVideoSuccess(data.map { item -> item.toPresentation() })
                }

                it.onError { e ->
                    handleNoVideo(e.error)
                }
            }
        )
    }

    private fun handleVideoSuccess(data: List<HomeGroupModel>) {
        if (data.isEmpty()) {
            handleNoVideo()
            return
        }

        val videoList = data.toMutableList()

        loadResult(
            state = UiState.NotLoaded,
            call = { getCollectionCharacterUseCase(1, 50) },
            result = {
                it.onData { characters ->
                    val updatedList = addCharactersToVideoList(videoList, characters)
                    setState { copy(videoList = UiState.Data(updatedList)) }
                    getAllBanners()
                }
            }
        )
    }

    private fun addCharactersToVideoList(
        videoList: List<HomeGroupModel>,
        characters: List<Character>
    ): List<HomeGroupModel> {
        if (characters.isEmpty()) return videoList

        val mutable = videoList.toMutableList()

        val index = minOf(3, mutable.size)

        mutable.add(
            index,
            HomeGroupModel(
                title = "کاراکترها",
                categoryImageHash = null,
                items = characters.map { it.toVideoItemModel() }.toImmutableList(),
                type = HomeProductType.Characters,
                englishTagName = "Characters"
            )
        )

        return mutable.toList()
    }

    private fun getAllBanners() {
        val bannerList = mutableListOf<BannerSliderModel>()

        val videoData = currentState.videoList.data?.firstOrNull()?.items ?: return

        videoData.forEach {
            bannerList.add(it.toSliderModel())
        }

        setState { copy(banners = bannerList.toImmutableList()) }
    }

    /**
     * update subscription status each time main opens
     */
    fun updateActiveSubscriptionStatus() {
        loadResult(
            state = UiState.NotLoaded,
            call = {
                subscriptionRepositoryUseCase.updateSubscriptionStatus()
            },
            result = {
                it.onData { data ->
                    setState { copy(hasPremiumService = data - System.currentTimeMillis() > 0) }
                }
                it.onError {
                    setState { copy(hasPremiumService = false) }
                }
            }
        )
    }

    /**
     * handle error
     */
    private fun handleNoVideo(error: Error? = null) {
        when (error) {
            is Error.Internet -> setState { copy(isInternetError = true) }
            is Error.NotFound -> setState { copy(isNoData = true) }
            is Error.EmptyResult -> setState { copy(isNoData = true) }
            is Error.ServerError -> {
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            text = error.message,
                            state = KidzyToastState.Error
                        )
                    )
                )
                setState { copy(isServerError = true) }
            }

            else -> setState { copy(isServerError = true) }
        }
    }

}