package ir.vidzy.data.extension

import androidx.paging.PagingSource
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.model.response.adapter.ResponseErrorDto
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result

/**
 * Converts a NetworkResponse into a PagingSource.LoadResult for pagination, handling empty data,
 * errors, and end-of-list detection.
 *
 * @param currentPage The current page index being loaded.
 * @param transform A function to map the response body to a list of items for the PagingSource.
 */
fun <T : Any, R : Any> NetworkResponse<T, *>.toLoadResult(
    currentPage: Int,
    pageSize: Int,
    transform: (T) -> List<R>,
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
                        nextKey = null,
                    )
                }
            }

            PagingSource.LoadResult.Page(
                data = data,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (data.size < pageSize) null else currentPage + 1,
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

fun <DOMAIN : Any> Result<List<DOMAIN>>.mapPagingResultOrError(
    page: Int,
    pageSize: Int,
): PagingSource.LoadResult<Int, DOMAIN> {
    return when (val response = this) {
        is Result.Success -> {
            if (response.data.isEmpty() && page == 1)
                return PagingSource.LoadResult.Error(Error.EmptyResult)

            if (response.data.isEmpty())
                return PagingSource.LoadResult.Page(
                    data = emptyList(),
                    prevKey = page - 1,
                    nextKey = null,
                )

            PagingSource.LoadResult.Page(
                data = data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (data.size < pageSize) null else page + 1,
            )
        }

        is Result.Error -> {
            return when (response.error) {
                is Error.Internet -> PagingSource.LoadResult.Error(Error.Internet)
                is Error.Unknown -> PagingSource.LoadResult.Error(Error.Unknown)
                is Error.ServerError ->
                    PagingSource.LoadResult.Error(Error.ServerError(response.error.message))

                is Error.EmptyResult,
                Error.NotFound ->
                    if (page == 1) {
                        PagingSource.LoadResult.Error(Error.EmptyResult)
                    } else {
                        PagingSource.LoadResult.Page(
                            data = emptyList(),
                            prevKey = page - 1,
                            nextKey = null,
                        )
                    }

                is Error.TokenExpired,
                Error.NotLoggedIn -> PagingSource.LoadResult.Error(Error.TokenExpired)
                else -> PagingSource.LoadResult.Error(Error.Unknown)
            }
        }
    }
}

fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int = (page - 1) * pageSize
