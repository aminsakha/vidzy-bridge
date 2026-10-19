package ir.kidzyland.story.feature.categorystories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.story.feature.categorystories.model.CategoryFilterUiModel

internal data class CategoryStoriesPreviewScenario(
    val name: String,
    val contentState: ScreenContentState,
    val state: CategoryStoriesContract.State = CategoryStoriesContract.State(),
    val stories: List<CategoryStory> = emptyList(),
)

internal class CategoryStoriesPreviewProvider : PreviewParameterProvider<CategoryStoriesPreviewScenario> {
    override val values = sequenceOf(
        CategoryStoriesPreviewScenario(
            name = "داستان‌های دسته‌بندی",
            contentState = ScreenContentState.Content,
            state = CategoryStoriesContract.State(
                parentCategoryId = 1L,
                categoryName = "گویش‌ها",
                categoryFilters = listOf(
                    CategoryFilterUiModel(2L, "گویش فلان"),
                    CategoryFilterUiModel(3L, "گویش فلان"),
                ),
                selectedCategoryId = 1L,
                categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Success,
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
        CategoryStory(1L, "خاله پیرزن خسته", null, 3.1f),
        CategoryStory(2L, "حسین قلی غصه خورک", null, 4f),
        CategoryStory(3L, "خاله پیرزن خسته", null, 2.4f),
        CategoryStory(4L, "خاله پیرزن خسته", null, 5f),
    )
