package ir.kidzyland.story.feature.characterstories

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.usecases.story.GetProductsByCharacterUseCase
import ir.kidzyland.story.feature.categorystories.model.toPresentation
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

@HiltViewModel(assistedFactory = CharacterStoriesViewModel.Factory::class)
class CharacterStoriesViewModel @AssistedInject constructor(
    @Assisted private val characterId: Long,
    @Assisted characterName: String,
    private val getProductsByCharacter: GetProductsByCharacterUseCase,
) : MviViewModel<CharacterStoriesContract.State, CharacterStoriesContract.Action, CharacterStoriesContract.Effect>(
    CharacterStoriesContract.State(characterName),
) {
    val stories = flow {
        emitAll(getProductsByCharacter(characterId, pageSize = 15))
    }.map { pagingData -> pagingData.map { it.toPresentation() } }.cachedIn(viewModelScope)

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
