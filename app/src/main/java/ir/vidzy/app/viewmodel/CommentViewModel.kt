package ir.vidzy.app.viewmodel


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.CommentModel
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.CommentRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val commentRepositoryUseCase: CommentRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    val comments: MutableLiveData<MutableList<CommentModel>> = MutableLiveData()

    var page: Int = 1
    var hasMoreComments = true
    var isShortCommentState = true
    var pageSize = 10

    val updatedCommentModel: MutableLiveData<CommentModel> = MutableLiveData()
    val newCommentModel: MutableLiveData<CommentModel> = MutableLiveData()

    init {
        hasMoreComments = true
    }

    fun isFirstPage(): Boolean = page == 1

    /**
     * Comments
     */

    fun getAllComments(entityId: Long) {

        if (!hasMoreComments)
            return

        viewModelScope.launch {
            when (val result = commentRepositoryUseCase.getAllComments(entityId, page, pageSize)) {
                is Result.Success -> {
                    Logger.d("getAllComments", "comments size is : ${result.data.size}")
                    val commentsList = result.data

                    if (!commentsList.isNullOrEmpty()) {

                        if (commentsList.size < pageSize)
                            hasMoreComments = false
                        page = page + 1
                        comments.value =
                            commentsList.map { item -> item.toPresentation() }.toMutableList()
                    } else {
                        hasMoreComments = false

                    }
                }

                else -> {

                }
            }
        }
    }

    fun comment(entityId: Long, postId: Long, description: String) {
        startLoading()
        sendComment()
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = commentRepositoryUseCase.comment(entityId, postId, description)
                .also {
                    withContext(Dispatchers.Main) {
                        stopLoading()
                    }
                }) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) {
                        newCommentModel.value = result.data.toPresentation()
                        messageEvent.value = MessageEvent(text = "نظرت با موفقیت ثبت شد. ")
                    }
                }

                is Result.Error -> {
                    withContext(Dispatchers.Main) {
                        errorEvent.value = result.error.toEvent()
                    }
                }
            }
        }
    }

    fun disLikeOrRemoveDisLikeComment(comment: CommentModel) {
        viewModelScope.launch {

            if (!comment.isConfirm()) {
                messageEvent.value = MessageEvent("این نظر هنوز منتشر نشده !")
                return@launch
            }

            startLoading()
            when (val result =
                if (comment.disliked) {
                    removeDislikeComment()
                    commentRepositoryUseCase.removeDisLikeComment(commentId = comment.id)
                } else {
                    dislikeComment()
                    commentRepositoryUseCase.disLikeComment(
                        commentId = comment.id
                    )
                }) {

                is Result.Success -> {
                    messageEvent.value = MessageEvent(text = result.data)

                    val disliked = !comment.disliked
                    comment.numOfDislikes =
                        if (disliked) comment.numOfDislikes + 1 else comment.numOfDislikes - 1
                    comment.disliked = disliked
                    if (disliked) {
                        if (comment.liked)
                            comment.numOfLikes = comment.numOfLikes - 1
                        comment.liked = false
                    }

                    updatedCommentModel.value = comment
                    stopLoading()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                    stopLoading()
                }

                else -> {}
            }
        }
    }

    fun likeOrRemoveLikeComment(comment: CommentModel) {
        viewModelScope.launch {

            if (!comment.isConfirm()) {
                messageEvent.value = MessageEvent("این نظر هنوز منتشر نشده !")
                return@launch
            }

            startLoading()
            when (val result =
                if (comment.liked) {
                    removeLikeComment()
                    commentRepositoryUseCase.removeLikeComment(commentId = comment.id)
                } else {
                    likeComment()
                    commentRepositoryUseCase.likeComment(
                        commentId = comment.id
                    )
                }) {

                is Result.Success -> {
                    messageEvent.value = MessageEvent(text = result.data)

                    val liked = !comment.liked
                    comment.numOfLikes =
                        if (liked) comment.numOfLikes + 1 else comment.numOfLikes - 1
                    comment.liked = liked
                    if (liked) {
                        if (comment.disliked)
                            comment.numOfDislikes = comment.numOfDislikes - 1
                        comment.disliked = false
                    }

                    updatedCommentModel.value = comment
                    stopLoading()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                    stopLoading()
                }
            }
        }
    }


    /**
     * send firebase events
     */

    fun sendComment() {
        eventManager.sendComment()
    }

    fun clickOnCommentNotLogin() {
        eventManager.clickOnCommentNotLogin()
    }

    fun likeComment() {
        eventManager.likeComment()
    }

    fun removeLikeComment() {
        eventManager.removeLikeComment()
    }

    fun dislikeComment() {
        eventManager.dislikeComment()
    }

    fun removeDislikeComment() {
        eventManager.removeDislikeComment()
    }

    fun commentActionNotLogin() {
        eventManager.commentActionNotLogin()
    }

    fun clickOnShowMoreComments() {
        eventManager.clickOnShowMoreComments()
    }


}

