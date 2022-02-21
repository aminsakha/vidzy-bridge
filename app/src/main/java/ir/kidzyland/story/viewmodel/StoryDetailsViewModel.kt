package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryDetailsViewModel @Inject constructor(private val profileRepositoryUseCase: ProfileRepositoryUseCase) :
    BaseViewModel() {

    val story: MutableLiveData<StoryModel> = MutableLiveData()


    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }

}