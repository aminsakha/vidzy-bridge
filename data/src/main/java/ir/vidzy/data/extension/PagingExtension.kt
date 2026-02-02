package ir.vidzy.data.extension

import androidx.paging.PagingSource
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.model.response.adapter.ResponseErrorDto
import ir.vidzy.domain.base.Error

/**
 * Converts a NetworkResponse into a PagingSource.LoadResult for pagination,
 * handling empty data, errors, and end-of-list detection.
 * @param currentPage The current page index being loaded.
 * @param transform A function to map the response body to a list of items for the PagingSource.
 */
fun <T : Any, R : Any> NetworkResponse<T, *>.toLoadResult(
    currentPage: Int,
    pageSize: Int,
    transform: (T) -> List<R>
): PagingSource.LoadResult<Int, R> {
    return when (this) {
        is NetworkResponse.Success -> {
            val data = transform(body)

            if (data.isEmpty()) {
                return if (currentPage == 1) {
                    PagingSource.LoadResult.Error(Error.EmptyResult)
                } else {
                    PagingSource.LoadResult.Page(
                        data = emptyList(),
                        prevKey = if (currentPage == 1) null else currentPage - 1,
                        nextKey = null
                    )
                }
            }

            PagingSource.LoadResult.Page(
                data = data,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (data.size < pageSize) null else currentPage + 1
            )
        }

        is NetworkResponse.NetworkError -> PagingSource.LoadResult.Error(Error.Internet)
        is NetworkResponse.ApiError -> {
            val errorMessage =
                (this.body as? ResponseErrorDto)?.getErrorMessage() ?: "Unknown error"
            PagingSource.LoadResult.Error(Error.ServerError(errorMessage))
        }

        is NetworkResponse.UnknownError -> PagingSource.LoadResult.Error(Error.Unknown)
        is NetworkResponse.AuthenticationError -> PagingSource.LoadResult.Error(Error.TokenExpired)
        is NetworkResponse.SuccessWithOutBody -> PagingSource.LoadResult.Error(Error.EmptyResult)
    }
}

fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
    return if (page - 1 == 0) {
        0
    } else {
        (page - 1) * pageSize
    }
}
