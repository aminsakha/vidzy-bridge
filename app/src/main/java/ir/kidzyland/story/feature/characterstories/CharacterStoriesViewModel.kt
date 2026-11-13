package ir.kidzyland.story.feature.characterstories

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetCharactersUseCase
import ir.kidzyland.domain.usecases.story.GetProductsByCharacterUseCase
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = CharacterStoriesViewModel.Factory::class)
class CharacterStoriesViewModel @AssistedInject constructor(
    @Assisted private val characterId: Long,
    @Assisted characterName: String,
    private val getProductsByCharacter: GetProductsByCharacterUseCase,
    getCharacters: GetCharactersUseCase,
) : MviViewModel<CharacterStoriesContract.State, CharacterStoriesContract.Action, CharacterStoriesContract.Effect>(
    CharacterStoriesContract.State(characterName),
) {
    val stories = flow {
        emitAll(getProductsByCharacter(characterId, pageSize = 15))
    }.cachedIn(viewModelScope)

    init {
        if (characterName.isBlank()) {
            viewModelScope.launch {
                val result = getCharacters()
                if (result is Result.Success) {
                    val name = result.data.firstOrNull { it.entityId == characterId }?.name
                    if (name != null) updateUiState { copy(characterName = name) }
                }
            }
        }
    }

    override fun onAction(action: CharacterStoriesContract.Action) {
        when (action) {
            CharacterStoriesContract.Action.BackClicked ->
                emitSideEffect(CharacterStoriesContract.Effect.NavigateBack)

            is CharacterStoriesContract.Action.StoryClicked ->
                emitSideEffect(CharacterStoriesContract.Effect.NavigateToPlayer(action.storyId))
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(characterId: Long, characterName: String): CharacterStoriesViewModel
    }
}
