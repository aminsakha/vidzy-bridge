package ir.vidzy.app.feature.search

import androidx.paging.LoadState
import androidx.paging.PagingData
import ir.kidzyland.core.ui.components.other.EmptyStateType
import ir.kidzyland.core.ui.events.AnalyticsEventModel
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.feature.search.SearchContract.Action
import ir.vidzy.app.feature.search.SearchContract.SearchContentState
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import ir.vidzy.domain.usecase.search.SearchVideoPagingUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `debounced normalized latest Persian query cancels the previous paging flow`() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository = RecordingSearchRepository()
            val viewModel =
                SearchViewModel(
                    searchVideoPagingUseCase = SearchVideoPagingUseCase(repository),
                    sendEventUseCase = NoOpSendEventUseCase,
                )
            val collection = viewModel.searchResults.launchIn(backgroundScope)

            viewModel.onAction(Action.QueryChanged("  پسر   دلفینی  "))
            advanceTimeBy(1_199)
            runCurrent()
            assertEquals(emptyList<String>(), repository.startedQueries)
            advanceTimeBy(1)
            runCurrent()
            viewModel.onAction(Action.QueryChanged("مهمونی"))
            advanceTimeBy(1_200)
            runCurrent()

            assertEquals(listOf("پسر دلفینی", "مهمونی"), repository.startedQueries)
            assertEquals(listOf("پسر دلفینی"), repository.cancelledQueries)
            assertEquals(listOf(15, 15), repository.pageSizes)

            viewModel.onAction(Action.QueryChanged("  شکرستان  "))
            viewModel.onAction(Action.SearchClicked)
            runCurrent()
            assertEquals(listOf("پسر دلفینی", "مهمونی", "شکرستان"), repository.startedQueries)
            assertEquals(listOf("پسر دلفینی", "مهمونی"), repository.cancelledQueries)

            advanceTimeBy(1_200)
            runCurrent()
            assertEquals(listOf("پسر دلفینی", "مهمونی", "شکرستان"), repository.startedQueries)

            viewModel.onAction(Action.QueryChanged(" پ "))
            viewModel.onAction(Action.SearchClicked)
            runCurrent()
            advanceTimeBy(1_200)
            runCurrent()
            assertEquals(listOf("پسر دلفینی", "مهمونی", "شکرستان"), repository.startedQueries)
            assertEquals(
                listOf("پسر دلفینی", "مهمونی", "شکرستان"),
                repository.cancelledQueries,
            )
            collection.cancel()
        }

    @Test
    fun `paging state is reduced to renderable Search content state`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel =
                SearchViewModel(
                    searchVideoPagingUseCase = SearchVideoPagingUseCase(RecordingSearchRepository()),
                    sendEventUseCase = NoOpSendEventUseCase,
                )

            viewModel.onAction(Action.QueryChanged("خ"))
            viewModel.onAction(
                Action.PagingStateChanged(
                    LoadState.NotLoading(endOfPaginationReached = true),
                    itemCount = 0,
                ),
            )
            assertEquals(SearchContentState.Idle, viewModel.uiState.value.contentState)

            viewModel.onAction(Action.QueryChanged("خر"))
            assertEquals(SearchContentState.Loading, viewModel.uiState.value.contentState)
            viewModel.onAction(
                Action.PagingStateChanged(
                    LoadState.NotLoading(endOfPaginationReached = true),
                    itemCount = 0,
                ),
            )
            assertEquals(SearchContentState.Loading, viewModel.uiState.value.contentState)

            viewModel.onAction(Action.PagingStateChanged(LoadState.Loading, itemCount = 0))
            assertEquals(SearchContentState.Loading, viewModel.uiState.value.contentState)
            viewModel.onAction(
                Action.PagingStateChanged(
                    LoadState.NotLoading(endOfPaginationReached = true),
                    itemCount = 0,
                ),
            )
            assertEquals(SearchContentState.Empty, viewModel.uiState.value.contentState)

            viewModel.onAction(
                Action.PagingStateChanged(LoadState.Error(Error.EmptyResult), itemCount = 0),
            )
            assertEquals(SearchContentState.Empty, viewModel.uiState.value.contentState)

            viewModel.onAction(
                Action.PagingStateChanged(LoadState.Error(Error.Internet), itemCount = 0),
            )
            assertEquals(
                SearchContentState.Error(EmptyStateType.INTERNET),
                viewModel.uiState.value.contentState,
            )

            viewModel.onAction(
                Action.PagingStateChanged(
                    LoadState.NotLoading(endOfPaginationReached = false),
                    itemCount = 3,
                ),
            )
            assertEquals(SearchContentState.Success, viewModel.uiState.value.contentState)

            viewModel.onAction(Action.QueryChanged("خ"))
            assertEquals(SearchContentState.Idle, viewModel.uiState.value.contentState)
        }

    private class RecordingSearchRepository : ISearchVideoRepository {
        val startedQueries = mutableListOf<String>()
        val cancelledQueries = mutableListOf<String>()
        val pageSizes = mutableListOf<Int>()

        override fun searchForVideoPaging(
            pageSize: Int,
            name: String,
            searchType: SearchType,
            stopAfterFirstPage: Boolean,
            initialPage: Int,
        ): Flow<PagingData<Video>> =
            flow {
                startedQueries += name
                pageSizes += pageSize
                try {
                    emit(PagingData.empty())
                    awaitCancellation()
                } finally {
                    cancelledQueries += name
                }
            }
    }

    private object NoOpSendEventUseCase : ISendEventUseCase {
        override fun invoke(
            event: AnalyticsEventModel,
            sendFirebase: Boolean,
            sendAdTrace: Boolean,
        ) = Unit
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)

    override fun finished(description: Description) = Dispatchers.resetMain()
}
