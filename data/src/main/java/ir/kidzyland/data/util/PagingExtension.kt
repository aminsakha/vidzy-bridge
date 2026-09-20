package ir.kidzyland.data.util

import androidx.paging.PagingSource
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.adapter.ResponseError
import ir.kidzyland.domain.base.Error

/**
 * Converts a NetworkResponse into a PagingSource.LoadResult for pagination, handling empty data,
 * errors, and end-of-list detection.
 *
 * @param offset The raw backend offset being loaded.
 * @param transform A function to map the response body to a list of items for the PagingSource.
 */
fun <T : Any, R : Any> NetworkResponse<T, *>.toLoadResult(
    offset: Int,
    pageSize: Int,
    transform: (T) -> List<R>,
): PagingSource.LoadResult<Int, R> {
    return when (this) {
        is NetworkResponse.Success -> {
            val data = transform(body)

            if (data.isEmpty()) {
                return PagingSource.LoadResult.Page(
                    data = emptyList(),
                    prevKey = if (offset == 0) null else (offset - pageSize).coerceAtLeast(0),
                    nextKey = null,
                )
            }

            PagingSource.LoadResult.Page(
                data = data,
                prevKey = if (offset == 0) null else (offset - pageSize).coerceAtLeast(0),
                nextKey = if (data.size < pageSize) null else offset + data.size,
            )
        }

        is NetworkResponse.NetworkError -> PagingSource.LoadResult.Error(Error.Internet)
        is NetworkResponse.ApiError -> {
            val errorMessage = (this.body as? ResponseError)?.getErrorMessage() ?: "Unknown error"
            PagingSource.LoadResult.Error(Error.ServerError(errorMessage))
        }

        is NetworkResponse.UnknownError -> PagingSource.LoadResult.Error(Error.Unknown)
        is NetworkResponse.AuthenticationError -> PagingSource.LoadResult.Error(Error.TokenExpired)
        is NetworkResponse.SuccessWithOutBody -> PagingSource.LoadResult.Error(Error.EmptyResult)
    }
}
