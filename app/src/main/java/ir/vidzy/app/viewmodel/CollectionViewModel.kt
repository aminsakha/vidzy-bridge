package ir.vidzy.app.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val serialEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var serialPageNum = 1
    private var hasMoreSerials = true
    private val itemsSize = 100

    var canSendCollectionListEvent = true


    init {
        resetData()
    }


    private fun resetData() {
        serials.value = arrayListOf()
        serialsUpdated.value = arrayListOf()
        noVideosFound.value = false
        serialPageNum = 1
        hasMoreSerials = true

        getAllSerials()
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
            serialEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreSerials = false
        }
    }

    fun enterCollectionActivity() {
        eventManager.enterCollectionActivity()
    }

    fun sendCollectionScreenEndListEvent() {
        if (canSendCollectionListEvent) {
            eventManager.collectionScreenEndList()
            canSendCollectionListEvent = false
        }
    }
}