package ir.vidzy.data.datasource.paging

import androidx.paging.PagingSource
import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource
import ir.vidzy.data.model.response.adapter.*
import ir.vidzy.data.model.response.search.SearchResultDto
import ir.vidzy.domain.base.Error
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchVideoPagingDataSourceTest {
    @Test
    fun `initial load requests exactly fifteen Persian search results`() = runBlocking {
        val api =
            FakeSearchApiService {
                success(List(15) { index -> searchResult(index, "پسر دلفینی ${index + 1}") })
            }
        val pagingSource = pagingSource(api, query = "پسر دلفینی")

        val result =
            pagingSource.load(
                PagingSource.LoadParams.Refresh(
                    key = null,
                    loadSize = 45,
                    placeholdersEnabled = false,
                ),
            ) as PagingSource.LoadResult.Page

        assertEquals(Request(0, 15, "پسر دلفینی", null), api.requests.single())
        assertEquals(15, result.data.size)
        assertEquals("پسر دلفینی 1", result.data.first().name)
        assertNull(result.prevKey)
        assertEquals(2, result.nextKey)
    }

    @Test
    fun `next page uses local offset and stops after a short response`() = runBlocking {
        val api =
            FakeSearchApiService { request ->
                if (request.offset == 0) {
                    success(List(15) { index -> searchResult(index, "مهمونی ${index + 1}") })
                } else {
                    success(List(4) { index -> searchResult(15 + index, "مهمونی قسمت ${index + 16}") })
                }
            }
        val pagingSource = pagingSource(api, query = "مهمونی")

        pagingSource.load(refreshParams())
        val secondPage =
            pagingSource.load(
                PagingSource.LoadParams.Append(
                    key = 2,
                    loadSize = 30,
                    placeholdersEnabled = false,
                ),
            ) as PagingSource.LoadResult.Page

        assertEquals(
            listOf(
                Request(0, 15, "مهمونی", null),
                Request(15, 15, "مهمونی", null),
            ),
            api.requests,
        )
        assertEquals("مهمونی قسمت 16", secondPage.data.first().name)
        assertEquals(1, secondPage.prevKey)
        assertNull(secondPage.nextKey)
    }

    @Test
    fun `empty first page becomes the existing empty result error`() = runBlocking {
        val pagingSource = pagingSource(FakeSearchApiService { success(emptyList()) }, "شهر موش‌ها")

        val result = pagingSource.load(refreshParams())

        assertTrue(result is PagingSource.LoadResult.Error)
        assertSame(Error.EmptyResult, (result as PagingSource.LoadResult.Error).throwable)
    }

    @Test
    fun `empty next page ends pagination without an append error`() = runBlocking {
        val api =
            FakeSearchApiService { request ->
                if (request.offset == 0) {
                    success(List(15) { index -> searchResult(index, "کلاه قرمزی ${index + 1}") })
                } else {
                    success(emptyList())
                }
            }
        val pagingSource = pagingSource(api, query = "کلاه قرمزی")

        pagingSource.load(refreshParams())
        val result =
            pagingSource.load(
                PagingSource.LoadParams.Append(
                    key = 2,
                    loadSize = 15,
                    placeholdersEnabled = false,
                ),
            ) as PagingSource.LoadResult.Page

        assertTrue(result.data.isEmpty())
        assertEquals(1, result.prevKey)
        assertNull(result.nextKey)
    }

    @Test
    fun `network failure is exposed without credentials or login state`() = runBlocking {
        val pagingSource =
            pagingSource(
                FakeSearchApiService {
                    NetworkResponse.NetworkError(IllegalStateException("شبکه در دسترس نیست"))
                },
                query = "قصه‌های مجید",
            )

        val result = pagingSource.load(refreshParams())

        assertTrue(result is PagingSource.LoadResult.Error)
        assertSame(Error.Internet, (result as PagingSource.LoadResult.Error).throwable)
    }

    private fun pagingSource(api: SearchApiService, query: String) =
        SearchVideoPagingDataSource(
            dataSource = SearchVideoRemoteDataSource(api),
            name = query,
            pageSize = 15,
        )

    private fun refreshParams() =
        PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 15,
            placeholdersEnabled = false,
        )

    private fun success(items: List<SearchResultDto>): GenericResponse<SearchResultDto> =
        NetworkResponse.Success(
            ResponseDto(
                result = items,
                singleResult = null,
                message = null,
            ),
        )

    private fun searchResult(id: Int, title: String) =
        SearchResultDto(
            entityId = id.toLong(),
            type = "film",
            title = title,
            thumbnailHash = "تصویر-$id",
        )

    private data class Request(
        val offset: Int,
        val size: Int,
        val name: String,
        val productType: String?,
    )

    private class FakeSearchApiService(
        private val response: (Request) -> GenericResponse<SearchResultDto>,
    ) : SearchApiService {
        val requests = mutableListOf<Request>()

        override suspend fun search(
            offset: Int,
            size: Int,
            name: String,
            productType: String?,
        ): GenericResponse<SearchResultDto> {
            val request = Request(offset, size, name, productType)
            requests += request
            return response(request)
        }
    }
}
