package ir.vidzy.tv.characterList

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.character.GetCharacterDataListPagingUseCase
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.viewModel.BaseViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class CharacterListViewModel
@Inject
constructor(private val getCharacterDataListPagingUseCase: GetCharacterDataListPagingUseCase) :
    BaseViewModel<CharacterListViewModel.State, CharacterListViewModel.Event>(State()) {

    data class State(
        val videosList: MutableStateFlow<PagingData<VideoItemModel>> =
            MutableStateFlow(PagingData.empty()),
        val characterName: String? = null,
    )

    sealed interface Event

    fun setCharacterName(charName: String) {
        setState { copy(characterName = charName) }
        getCharacterVideoList()
    }

    private fun getCharacterVideoList() {
        viewModelScope.launch {
            getCharacterDataListPagingUseCase(uiState.value.characterName!!)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(
                            videosList = MutableStateFlow(pagingData.map { it.toVideoItemModel() })
                        )
                    }
                }
        }
    }
}
