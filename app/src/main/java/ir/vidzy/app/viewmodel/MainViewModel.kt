package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.UpdateInfoModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.model.VideoGroupModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch

class MainViewModel @ViewModelInject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    //serials
    val serialsLoading: MutableLiveData<Boolean> = MutableLiveData()
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    private var serialPageNum = 1
    private var hasMoreSerials = true

    //videos
    val newQueryVideos: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()
    val newTagsVideos: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()
    val videoGroups: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()

    var updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()

    init {
        // set initial value
        profileUpdated.value = UserModel(0, null, null, 0)

        serials.value = arrayListOf()
        videoGroups.value = arrayListOf()
    }


    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }

    /**
     * Get main menu's items
     */

    fun getAllSerials() {
        serialsLoading.value?.let {
            if (it)
                return
        }

        if (!hasMoreSerials)
            return

        serialsLoading.value = true
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getAllSerials(page = serialPageNum).also { serialsLoading.value = false }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreSerials = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        serials.value?.addAll(result)
                        serialsUpdated.value = result.toMutableList()
                        serialPageNum += 1
                    }
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    /**
     * Get home page lists
     */

    fun loadHomeVideos() {
        if (videoGroups.value.isNullOrEmpty()){
            getAllQueryVideos()
            getAllTagsVideos()
        }
    }

    private fun getAllQueryVideos() {
        viewModelScope.launch {
            when(val result = videoRepositoryUseCase.getMainPageQueryVideos()) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        val newVideos = result.data.map { it.toPresentation() }.toMutableList()
                        newQueryVideos.value = newVideos
                        videoGroups.value!!.addAll(0, newVideos)
                    }
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun getAllTagsVideos() {
        viewModelScope.launch {
            when(val result = videoRepositoryUseCase.getMainPageTagsVideos()) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        val newVideos = result.data.map { it.toPresentation() }.toMutableList()
                        newTagsVideos.value = newVideos
                        videoGroups.value!!.addAll(result.data.map { it.toPresentation() })
                    }
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }

    /**
     * Check For Update
     */

    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(BuildConfig.VERSION_CODE)) {
                is Result.Success -> {
                    updateReady.value = result.data.toPresentation()
                }
            }
        }
    }


}