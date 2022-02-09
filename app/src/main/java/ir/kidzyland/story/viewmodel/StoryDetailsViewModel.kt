package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.story.model.StoryModel
import javax.inject.Inject

@HiltViewModel
class StoryDetailsViewModel @Inject constructor() : BaseViewModel() {

    val story: MutableLiveData<StoryModel> = MutableLiveData()


    init {

    }


}