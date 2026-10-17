package ir.kidzyland.story.feature.categorystories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.CategoryDetails
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.InteractiveStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.usecases.story.GetAllProductsOfCategoryUseCase
import ir.kidzyland.domain.usecases.story.GetCategoryByIdUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryStoriesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startedLoadsOnlyMinimalCategoryMetadata() =
        runTest(dispatcher) {
            val repository = FakeStoryRepository()
            val viewModel = repository.createViewModel()

            viewModel.onAction(CategoryStoriesContract.Action.Started(PARENT_ID))
            advanceUntilIdle()

            assertEquals(
                CategoryStoriesContract.CategoryDetailsLoadState.Success,
                viewModel.uiState.value.categoryDetailsLoadState,
            )
            assertEquals("گویش‌ها", viewModel.uiState.value.categoryName)
            assertEquals(PARENT_ID, viewModel.uiState.value.selectedCategoryId)
            assertEquals(listOf(CHILD_ID), viewModel.uiState.value.categoryFilters.map { it.id })
            assertEquals(emptyList<Pair<Long, Int>>(), repository.pagingRequests)
        }

    @Test
    fun pagingFlowsAreLazyCachedPerCategoryAndUseFifteenItems() =
        runTest(dispatcher) {
            val repository = FakeStoryRepository()
            val viewModel = repository.createViewModel()

            val parentFlow = viewModel.storiesFor(PARENT_ID)
            val sameParentFlow = viewModel.storiesFor(PARENT_ID)
            val childFlow = viewModel.storiesFor(CHILD_ID)

            assertSame(parentFlow, sameParentFlow)
            assertEquals(emptyList<Pair<Long, Int>>(), repository.pagingRequests)

            parentFlow.first()
            advanceUntilIdle()
            childFlow.first()
            advanceUntilIdle()
            sameParentFlow.first()
            advanceUntilIdle()

            assertEquals(
                listOf(PARENT_ID to 15, CHILD_ID to 15),
                repository.pagingRequests,
            )
        }

    @Test
    fun storyClickNavigatesWithSelectedStoryEntityId() =
        runTest(dispatcher) {
            val viewModel = FakeStoryRepository().createViewModel()
            val storyEntityId = 78301L

            viewModel.onAction(CategoryStoriesContract.Action.StoryClicked(storyEntityId))

            assertEquals(
                CategoryStoriesContract.Effect.NavigateToPlayer(storyEntityId),
                viewModel.sideEffect.first(),
            )
        }

    @Test
    fun retryOnlyReloadsFailedCategoryMetadata() =
        runTest(dispatcher) {
            val repository = FakeStoryRepository(categoryFailures = 1)
            val viewModel = repository.createViewModel()

            viewModel.onAction(CategoryStoriesContract.Action.Started(PARENT_ID))
            advanceUntilIdle()
            assertEquals(
                CategoryStoriesContract.CategoryDetailsLoadState.Error,
                viewModel.uiState.value.categoryDetailsLoadState,
            )

            viewModel.onAction(CategoryStoriesContract.Action.RetryClicked)
            advanceUntilIdle()

            assertEquals(2, repository.categoryRequests)
            assertEquals(
                CategoryStoriesContract.CategoryDetailsLoadState.Success,
                viewModel.uiState.value.categoryDetailsLoadState,
            )
            assertEquals(emptyList<Pair<Long, Int>>(), repository.pagingRequests)
        }

    private fun FakeStoryRepository.createViewModel() =
        CategoryStoriesViewModel(
            getCategoryByIdUseCase = GetCategoryByIdUseCase(this),
            getAllProductsOfCategoryUseCase = GetAllProductsOfCategoryUseCase(this),
        )

    private class FakeStoryRepository(
        private var categoryFailures: Int = 0,
    ) : IStoryRepository {
        var categoryRequests = 0
            private set

        val pagingRequests = mutableListOf<Pair<Long, Int>>()

        override suspend fun getCategoryById(categoryId: Long): Result<CategoryDetails> {
            categoryRequests += 1
            if (categoryFailures > 0) {
                categoryFailures -= 1
                return Result.Error(Error.Unknown)
            }
            return Result.Success(
                CategoryDetails(
                    name = "گویش‌ها",
                    categoryFilters = listOf(CategoryDetails.CategoryFilter(CHILD_ID, "گویش فلان")),
                ),
            )
        }

        override suspend fun getAllProductsOfCategory(
            categoryId: Long,
            pageSize: Int,
        ): Flow<PagingData<CategoryStory>> {
            pagingRequests += categoryId to pageSize
            return flowOf(
                PagingData.from(
                    listOf(
                        CategoryStory(
                            entityId = categoryId,
                            name = "داستان",
                            previewImageUrl = null,
                            rate = 4f,
                        ),
                    ),
                ),
            )
        }

        override suspend fun getSearchedStories(
            pageSize: Int,
            storyName: String,
        ): Flow<PagingData<Story>> = unsupported()

        override suspend fun getMostFavoriteStories(): Result<List<Story>> = unsupported()

        override suspend fun getSingleStory(entityId: Long): Result<Story> = unsupported()

        override suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> = unsupported()

        override suspend fun getSuggestedStories(storyId: Long): Result<List<Story>> = unsupported()

        override suspend fun sendListenProgress(
            entityId: Long,
            listenDurationSeconds: Int,
            playbackPositionSeconds: Int,
            totalDurationSeconds: Int,
        ): Result<Boolean> = unsupported()

        override suspend fun sendDownloaded(entityId: Long): Result<Boolean> = unsupported()

        override suspend fun getAllStoryCategories(
            limitedCategories: List<String>?,
        ): Result<List<Category>> = unsupported()

        override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> = unsupported()

        override suspend fun getCharacters(): Result<List<StoryCharacter>> = unsupported()

        override suspend fun getInteractiveStories(): Result<List<InteractiveStory>> = unsupported()

        private fun <T> unsupported(): T = throw UnsupportedOperationException()
    }

    private companion object {
        const val PARENT_ID = 10L
        const val CHILD_ID = 11L
    }
}
