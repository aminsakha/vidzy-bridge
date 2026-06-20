package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.general.GetAboutUsUseCase
import ir.vidzy.domain.usecase.general.GetPrivacyUseCase
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class VidzyInformationViewModel
@Inject
constructor(
    private val getAboutUsUseCase: GetAboutUsUseCase,
    private val getPrivacyUseCase: GetPrivacyUseCase,
) : BaseViewModel() {

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    val pageType: MutableLiveData<VidzyInformationPageType> = MutableLiveData()

    enum class VidzyInformationPageType {
        ABOUT_US,
        PRIVACY,
    }

    fun changePageType(pageType: VidzyInformationPageType) {
        this.pageType.value = pageType
        getPageData()
    }

    private fun getPageData() {
        when (pageType.value) {
            VidzyInformationPageType.PRIVACY -> {
                getPrivacyPolicyText()
            }

            VidzyInformationPageType.ABOUT_US -> {
                getAboutUsText()
            }
            else -> {}
        }
    }

    private fun getAboutUsText() {
        viewModelScope.launch {
            when (val result = getAboutUsUseCase()) {
                is Result.Success -> aboutUsText.value = result.data
                else -> {}
            }
        }
    }

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = getPrivacyUseCase()) {
                is Result.Success -> privacyText.value = result.data
                else -> {}
            }
        }
    }
}
