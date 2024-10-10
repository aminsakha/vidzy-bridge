package ir.vidzy.data.source.remote

import com.google.android.gms.common.api.Api
import ir.vidzy.data.api.CommentApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.CommentBody
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Comment
import javax.inject.Inject

class CommentDataSource @Inject constructor(
    private val commentApiService: CommentApiService
) {


    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }

    suspend fun getAllComments(
        entityId: Long,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Comment>> {
        return when (val response =
            commentApiService.getAllComments(
                entityId,
                calculateOffsetFromPageNum(page,pageSize),
                pageSize
            )) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    Result.Success(it.map { item -> item.toDomain() })
                } ?: run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun comment(entityId: Long, postId: Long, description: String): Result<String> {
        return when (val response =
            commentApiService.comment(CommentBody(description, entityId, postId))) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun deleteComment(commentId: Long): Result<String> {
        return when (val response = commentApiService.deleteComment(commentId)) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun disLikeComment(commentId: Long): Result<String> {
        return when (val response = commentApiService.disLikeComment(commentId)) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun removeDisLikeComment(commentId: Long): Result<String> {
        return when (val response = commentApiService.removeDisLikeComment(commentId)) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun likeComment(commentId: Long): Result<String> {
        return when (val response = commentApiService.likeComment(commentId)) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun removeLikeComment(commentId: Long): Result<String> {
        return when (val response = commentApiService.removeLikeComment(commentId)) {
            is NetworkResponse.Success -> {
                if (!response.body.message.isNullOrEmpty()) {
                    Result.Success(response.body.message.toString())
                } else {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

}