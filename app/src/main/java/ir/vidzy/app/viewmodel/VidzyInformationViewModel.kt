package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VidzyInformationViewModel @Inject constructor(
    private val baseRepositoryUseCase: BaseRepositoryUseCase
) : BaseViewModel() {


    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    val pageType: MutableLiveData<VidzyInformationPageType> = MutableLiveData()

    enum class VidzyInformationPageType {
        ABOUT_US, PRIVACY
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
            else->{}
        }
    }

    private fun getAboutUsText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getAboutUsText()) {
                is Result.Success -> aboutUsText.value = result.data
                else->{}
            }
        }
    }

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getPrivacyText()) {
                is Result.Success -> privacyText.value = result.data
                else->{}
            }
        }
    }

}