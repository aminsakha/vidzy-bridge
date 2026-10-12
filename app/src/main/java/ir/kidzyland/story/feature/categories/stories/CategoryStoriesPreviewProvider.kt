package ir.kidzyland.story.feature.categories.stories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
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

internal val previewStories =
    listOf(
        CategoryStoryUiModel(1L, "خاله پیرزن خسته", null, 3.1f),
        CategoryStoryUiModel(2L, "حسین قلی غصه خورک", null, 4f),
        CategoryStoryUiModel(3L, "خاله پیرزن خسته", null, 2.4f),
        CategoryStoryUiModel(4L, "خاله پیرزن خسته", null, 5f),
    )
