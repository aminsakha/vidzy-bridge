package ir.vidzy.app.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.ChallengeModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.challenge.GetAllChallengesUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeBannerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeTabViewModel @Inject constructor(
    private val getAllChallengesUseCase: GetAllChallengesUseCase,
    private val getChallengeBannerUseCase: GetChallengeBannerUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val challengesList = MutableStateFlow<PagingData<ChallengeModel>>(PagingData.empty())

    private val _challengeBanner = MutableStateFlow<String?>(null)
    val challengeBanner = _challengeBanner.asStateFlow()

    fun onLaunch() {
        getChallengeBanner()
        getAllChallenges()
    }

    private fun getChallengeBanner() {
        viewModelScope.launch {
            when (val result = getChallengeBannerUseCase(BuildConfig.FLAVOR)) {
                is Result.Success -> {
                    _challengeBanner.value = result.data
                }

                is Result.Error -> {
                    _challengeBanner.value = null
                }
            }
        }
    }

    private fun getAllChallenges() {
        viewModelScope.launch {
            getAllChallengesUseCase()
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    challengesList.emit(pagingData.map { it.toPresentation() })
                }
        }
    }

    /**
     * event
     */

    fun clickOnChallengeBanner(bannerId: String) {
        eventManager.clickOnChallengeBannerEvent(bannerId)
    }

    fun clickOnChallengeItem(challengeId: String) {
        eventManager.clickOnChallengeItemEvent(challengeId)
    }

}