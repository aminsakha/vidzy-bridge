package ir.vidzy.app.feature.search.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.feature.search.SearchContract.SearchContentState
import ir.vidzy.app.feature.search.SearchContract.State
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchResultsContentTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun displayingResultsThenClearingQueryDoesNotCrash() {
        val state =
            mutableStateOf(
                State(
                    query = "پسر دلفینی",
                    contentState = SearchContentState.Success,
                ),
            )
        val pagingData = MutableStateFlow(PagingData.from(listOf(searchResult)))

        composeRule.setContent {
            val results = pagingData.collectAsLazyPagingItems()
            ProvideVidzyTheme {
                SearchResultsContent(
                    state = state.value,
                    results = results,
                    onResultClick = {},
                )
            }
        }

        composeRule.onNodeWithText(searchResult.name).assertIsDisplayed()
        composeRule.runOnIdle {
            state.value = State()
            pagingData.value = PagingData.empty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(searchResult.name).assertDoesNotExist()
    }
}

private val searchResult =
    Video(
        postId = 1,
        entityId = 101,
        type = ProductType.Film,
        name = "پسر دلفینی",
        description = null,
        thumbnail = null,
        isFaved = false,
        videoHash = null,
        ageRange = null,
        duration = null,
        desktopCover = null
    )
