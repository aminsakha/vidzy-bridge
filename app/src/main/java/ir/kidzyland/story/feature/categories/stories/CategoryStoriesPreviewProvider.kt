package ir.kidzyland.story.feature.categories.stories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.story.feature.categories.stories.component.ScreenContentState
import ir.kidzyland.story.feature.categories.stories.component.previewStories
import ir.kidzyland.story.feature.categories.stories.model.CategoryFilterUiModel
import ir.kidzyland.story.feature.categories.stories.model.CategoryStoryUiModel

internal data class CategoryStoriesPreviewScenario(
    val name: String,
    val contentState: ScreenContentState,
    val state: CategoryStoriesContract.State = CategoryStoriesContract.State(),
    val stories: List<CategoryStoryUiModel> = emptyList(),
)

internal class CategoryStoriesPreviewProvider : PreviewParameterProvider<CategoryStoriesPreviewScenario> {
    override val values = sequenceOf(
        CategoryStoriesPreviewScenario(
            name = "داستان‌های دسته‌بندی",
            contentState = ScreenContentState.Content,
            state = CategoryStoriesContract.State(
                parentCategoryId = 1L,
                categoryName = "گویش‌ها",
                children = listOf(
                    CategoryFilterUiModel(2L, "گویش فلان"),
                    CategoryFilterUiModel(3L, "گویش فلان"),
                ),
                selectedCategoryId = 1L,
                metadataLoadState = CategoryStoriesContract.MetadataLoadState.Success,
            ),
            stories = previewStories,
        ),
        CategoryStoriesPreviewScenario(
            name = "داستان‌های دسته‌بندی - خطا",
            contentState = ScreenContentState.Error,
        ),
        CategoryStoriesPreviewScenario(
            name = "داستان‌های دسته‌بندی - بارگذاری",
            contentState = ScreenContentState.Loading,
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
