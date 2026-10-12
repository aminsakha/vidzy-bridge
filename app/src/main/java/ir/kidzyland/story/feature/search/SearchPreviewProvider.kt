package ir.kidzyland.story.feature.search

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.story.feature.search.model.previewSearchResults
import ir.kidzyland.story.feature.search.model.previewSuggestedStories

internal data class SearchPreviewScenario(
    val name: String,
    val contentState: SearchContentState,
    val state: SearchContract.State = SearchContract.State(query = "قصه", hasActiveSearch = true),
    val stories: List<SearchStoryUiModel> = emptyList(),
)

internal class SearchPreviewProvider : PreviewParameterProvider<SearchPreviewScenario> {
    override val values = sequenceOf(
        SearchPreviewScenario(
            name = "جستجو - پیش‌فرض",
            contentState = SearchContentState.Default,
            state = SearchContract.State(),
        ),
        SearchPreviewScenario(
            name = "جستجو - بارگذاری",
            contentState = SearchContentState.Loading,
        ),
        SearchPreviewScenario(
            name = "جستجو - نتیجه",
            contentState = SearchContentState.Content,
            stories = previewSearchResults,
        ),
        SearchPreviewScenario(
            name = "جستجو - بدون نتیجه",
            contentState = SearchContentState.Empty,
            state = SearchContract.State(
                query = "قصه ناشناخته",
                hasActiveSearch = true,
                suggestions = previewSuggestedStories,
                suggestionsLoadState = SearchContract.SuggestionsLoadState.Success,
            ),
        ),
        SearchPreviewScenario(
            name = "جستجو - بدون پیشنهاد",
            contentState = SearchContentState.Empty,
            state = SearchContract.State(
                query = "قصه ناشناخته",
                hasActiveSearch = true,
                suggestionsLoadState = SearchContract.SuggestionsLoadState.Success,
            ),
        ),
        SearchPreviewScenario(
            name = "جستجو - خطا",
            contentState = SearchContentState.Error,
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
