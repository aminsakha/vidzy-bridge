package ir.vidzy.tv.search

import android.text.TextUtils
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.usecase.search.SearchVideoPagingUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.model.VideoModel
import ir.vidzy.tv.common.model.toPresentation
import ir.vidzy.tv.common.viewModel.BaseViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel
@Inject
constructor(private val searchVideoPagingUseCase: SearchVideoPagingUseCase) :
    BaseViewModel<SearchViewModel.State, SearchViewModel.Event>(State()) {

    data class State(
        val searchText: String = "",
        val videoList: MutableStateFlow<PagingData<VideoModel>> =
            MutableStateFlow(PagingData.empty()),
    )

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event
    }

    fun searchTextHomeRoute(text: String) {
        setState { copy(searchText = text) }
        searchTheWord()
    }

    fun searchText(text: String) {
        setState { copy(searchText = text) }
    }

    /** search video */
    fun searchTheWord() {
        val keywordSearched = currentState.searchText
        if (TextUtils.isEmpty(keywordSearched)) {
            sendEvent(
                Event.Toast(
                    VidzyToastModel(
                        textRes = R.string.search_text_empty_error,
                        state = VidzyToastState.Error,
                    )
                )
            )
            return
        }

        searchVideo(keywordSearched)
    }

    private fun searchVideo(keyword: String) {
        viewModelScope.launch {
            searchVideoPagingUseCase(name = keyword, searchType = SearchType.Home)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(videoList = MutableStateFlow(pagingData.map { it.toPresentation() }))
                    }
                }
        }
    }
}
