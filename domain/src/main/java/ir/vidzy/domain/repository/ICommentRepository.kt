package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Comment
import ir.vidzy.domain.model.Video

interface ICommentRepository {

    suspend fun getAllComments(
        entityId: Long,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Comment>>

    suspend fun comment(entityId: Long, postId: Long, description: String): Result<Comment>

    suspend fun deleteComment(commentId: Long): Result<String>

    suspend fun disLikeComment(commentId: Long): Result<String>

    suspend fun removeDisLikeComment(commentId: Long): Result<String>

    suspend fun likeComment(commentId: Long): Result<String>

    suspend fun removeLikeComment(commentId: Long): Result<String>
}