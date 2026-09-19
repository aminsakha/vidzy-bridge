package ir.kidzyland.story.feature.home

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() :
    MviViewModel<HomeContract.State, HomeContract.Action, HomeContract.Effect>(
        initialUiState = HomeContract.State(),
    ) {
    override fun onAction(action: HomeContract.Action) {
    }
}
