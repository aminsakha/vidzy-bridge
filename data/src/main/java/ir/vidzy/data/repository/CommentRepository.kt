package ir.vidzy.data.repository

import ir.vidzy.data.source.remote.CommentDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Comment
import ir.vidzy.domain.repository.ICommentRepository
import javax.inject.Inject

class CommentRepository @Inject constructor(private val commentDataSource: CommentDataSource) :
    ICommentRepository {
    override suspend fun getAllComments(
        entityId: Long,
        page: Int,
        pageSize: Int
    ): Result<List<Comment>> {
        return commentDataSource.getAllComments(entityId, page, pageSize)
    }

    override suspend fun comment(
        entityId: Long,
        postId: Long,
        description: String
    ): Result<Comment> {
        return commentDataSource.comment(entityId, postId, description)
    }

    override suspend fun deleteComment(commentId: Long): Result<String> {
        return commentDataSource.deleteComment(commentId)
    }

    override suspend fun disLikeComment(commentId: Long): Result<String> {
        return commentDataSource.disLikeComment(commentId)
    }

    override suspend fun removeDisLikeComment(commentId: Long): Result<String> {
        return commentDataSource.removeDisLikeComment(commentId)
    }

    override suspend fun likeComment(commentId: Long): Result<String> {
        return commentDataSource.likeComment(commentId)
    }

    override suspend fun removeLikeComment(commentId: Long): Result<String> {
        return commentDataSource.removeLikeComment(commentId)
    }


}