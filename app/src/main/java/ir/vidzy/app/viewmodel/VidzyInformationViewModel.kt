package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.TimerModel
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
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


    fun getAboutText(): String? = aboutUsText.value

    private fun getAboutUsText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getAboutUsText()) {
                is Result.Success -> aboutUsText.value = result.data
                else->{}
            }
        }
    }

    fun isPrivacyTextEmpty(): Boolean = TextUtils.isEmpty(privacyText.value)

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