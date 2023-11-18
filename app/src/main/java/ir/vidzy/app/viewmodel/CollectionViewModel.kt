package ir.vidzy.app.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.CharacterModel
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SerialModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.CharacterRepositoryUseCase
import ir.vidzy.domain.usecase.RateRepositoryUseCase
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val eventManager: EventManager,
    private val characterRepositoryUseCase: CharacterRepositoryUseCase,
    private val rateRepositoryUseCase: RateRepositoryUseCase,

    ) : BaseViewModel() {
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val serialEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var serialPageNum = 0
    private var hasMoreSerials = true
    private val itemsSize = 50

    private var canSendCollectionListEvent = true
    private var canSendCharactersListEvent = true

    private val characters: MutableLiveData<MutableList<CharacterModel>> = MutableLiveData()
    val charactersUpdated: MutableLiveData<MutableList<CharacterModel>> = MutableLiveData()
    val hasAnyCharacter: MutableLiveData<Boolean> = MutableLiveData()
    private var characterPageNum = 0
    private var hasMoreCharacters = true
    private val characterItemsSize = 50

    val showRateDialog: MutableLiveData<Boolean> = MutableLiveData()



    init {
        resetData()
        isUserAllowedToRate()
    }


    private fun resetData() {
        serials.value = arrayListOf()
        serialsUpdated.value = arrayListOf()
        noVideosFound.value = false
        serialPageNum = 1
        hasMoreSerials = true

        characters.value = arrayListOf()
        charactersUpdated.value = arrayListOf()
        hasAnyCharacter.value = false
        characterPageNum = 1
        hasMoreCharacters = true

        getAllSerials()

        getAllCharacters()
    }

    private fun getAllCharacters() {

        if (!hasMoreCharacters)
            return

        viewModelScope.launch {
            when (val response = characterRepositoryUseCase.getCollectionCharacter(
                page = characterPageNum,
                characterItemsSize
            )) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        handleNoCharacters()
                    } else {
                        val result = response.data.map { it.toPresentation() }

                        if (result.size < characterItemsSize)
                            hasMoreCharacters = false

                        hasAnyCharacter.value = true
                        characters.value?.addAll(result)
                        charactersUpdated.value = result.toMutableList()
                        characterPageNum += 1
                    }
                }
                is Result.Error -> {
                    Logger.d("Error in getting All Characters")
                }
            }
        }
    }

    private fun handleNoCharacters() {
        hasAnyCharacter.value = false
    }

    fun getAllSerials() {
        loading.value?.let {
            if (it)
                return
        }

        if (!hasMoreSerials)
            return

        loading.value = true
        viewModelScope.launch {
            when (val response =
                serialRepositoryUseCase.getAllSerials(page = serialPageNum, pageSize = itemsSize)
                    .also { loading.value = false }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        handleNoSerials()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        if (result.size < itemsSize)
                            hasMoreSerials = false

                        serials.value?.addAll(result)
                        serialsUpdated.value = result.toMutableList()
                        serialPageNum += 1
                    }
                }
                is Result.Error -> handleNoSerials(response.error)
            }
        }
    }

    private fun handleNoSerials(error: Error? = null) {
        if (serialPageNum == 1) {
            noVideosFound.value = true
            when (error) {
                is Error.Internet -> setNoInternet()
                else -> serialEmptyState.postValue(EmptyStateCause.Server)
            }
        } else {
            error?.let { handleError(it) }
            hasMoreSerials = false
        }
    }

    /**
     * Firebase events
     */

    fun enterCollectionActivity() {
        eventManager.enterCollectionActivity()
    }

    fun enterCollectionActivityBanner() {
        eventManager.enterCollectionActivityBanner()
    }

    fun enterCollectionActivityNotBanner() {
        eventManager.enterCollectionActivityNotBanner()
    }

    fun clickCollectionAgeRangeBannerEvent(ageRange:String){
        eventManager.clickCollectionAgeRangeBannerEvent(ageRange)
    }

    fun clickCollectionAgeRangeNotBannerEvent(ageRange:String){
        eventManager.clickCollectionAgeRangeNotBannerEvent(ageRange)
    }

    fun sendCollectionScreenEndListEvent() {
        if (canSendCollectionListEvent) {
            eventManager.collectionScreenEndList()
            canSendCollectionListEvent = false
        }
    }

    fun sendCharactersScreenEndListEvent() {
        if (canSendCharactersListEvent) {
            eventManager.charactersListEndList()
            canSendCharactersListEvent = false
        }
    }

    /**
     * Rate
     */

    private fun isUserAllowedToRate() {
        viewModelScope.launch {
            when (val result = rateRepositoryUseCase.isUserAllowedToRate(BuildConfig.FLAVOR)) {
                is Result.Success -> {
                    showRateDialog.value = result.data
                }

                is Result.Error -> {
                    showRateDialog.value = false
                    Logger.d(result.error.toString())
                }
            }
        }
    }

    fun setDontShowDate(){
        rateRepositoryUseCase.setDontShowDate(Calendar.getInstance().time)
    }

    fun setRememberMeDate(){
        rateRepositoryUseCase.setRememberMeDate(Calendar.getInstance().time)
    }
}