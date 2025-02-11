package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Comment
import ir.vidzy.domain.repository.ICommentRepository
import javax.inject.Inject

class CommentRepositoryUseCase @Inject constructor(private val iCommentRepository: ICommentRepository) {

    suspend fun getAllComments(
        entityId: Long,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Comment>> = iCommentRepository.getAllComments(entityId, page, pageSize)

    suspend fun comment(entityId: Long, postId: Long, description: String): Result<Comment> =
        iCommentRepository.comment(entityId, postId, description)

    suspend fun deleteComment(commentId: Long): Result<String> =
        iCommentRepository.deleteComment(commentId)

    suspend fun disLikeComment(commentId: Long): Result<String> =
        iCommentRepository.disLikeComment(commentId)

    suspend fun removeDisLikeComment(commentId: Long): Result<String> =
        iCommentRepository.removeDisLikeComment(commentId)

    suspend fun likeComment(commentId: Long): Result<String> =
        iCommentRepository.likeComment(commentId)

    suspend fun removeLikeComment(commentId: Long): Result<String> =
        iCommentRepository.removeLikeComment(commentId)

}