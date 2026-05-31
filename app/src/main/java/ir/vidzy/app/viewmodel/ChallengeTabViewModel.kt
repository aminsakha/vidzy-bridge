package ir.vidzy.app.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.model.ChallengeBannerUiModel
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.challenge.GetAllChallengesUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeBannerUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class ChallengeTabViewModel
@Inject
constructor(
    private val getAllChallengesUseCase: GetAllChallengesUseCase,
    private val getChallengeBannerUseCase: GetChallengeBannerUseCase,
) : BaseViewModel() {

    val challengesList = MutableStateFlow<PagingData<ChallengeUiModel>>(PagingData.empty())

    private val _challengeBanner = MutableStateFlow<ChallengeBannerUiModel?>(null)
    val challengeBanner = _challengeBanner.asStateFlow()

    private var challengesJob: Job? = null

    init {
        onLaunch()
    }

    fun onLaunch() {
        getChallengeBanner()
        getAllChallenges()
    }

    private fun getChallengeBanner() {
        viewModelScope.launch {
            when (val result = getChallengeBannerUseCase(BuildConfig.FLAVOR)) {
                is Result.Success -> {
                    _challengeBanner.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    _challengeBanner.value = null
                }
            }
        }
    }

    private fun getAllChallenges() {
        challengesJob?.cancel()
        challengesJob =
            viewModelScope.launch {
                getAllChallengesUseCase(pageSize = 50).cachedIn(viewModelScope).collectLatest {
                    pagingData ->
                    challengesList.emit(pagingData.map { it.toPresentation() })
                }
            }
    }
}
