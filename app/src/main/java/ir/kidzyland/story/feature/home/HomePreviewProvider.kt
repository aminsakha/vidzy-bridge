package ir.kidzyland.story.feature.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.allcategories.model.CategoryUiModel
import ir.kidzyland.story.feature.home.model.CharacterUiModel

internal data class HomePreviewScenario(
    val name: String,
    val state: HomeContract.State,
)

internal class HomePreviewProvider : PreviewParameterProvider<HomePreviewScenario> {
    override val values = sequenceOf(
        HomePreviewScenario(
            name = "خانه - محتوا",
            state = HomeContract.State(
                categories = previewHomeCategories,
                characters = previewHomeCharacters,
            ),
        ),
        HomePreviewScenario(
            name = "خانه - بارگذاری",
            state = HomeContract.State(
                isCategoriesLoading = true,
                isCharactersLoading = true,
            ),
        ),
        HomePreviewScenario(
            name = "خانه - خطای هر دو بخش",
            state = HomeContract.State(
                hasCategoriesError = true,
                charactersError = UiText.StringResource(R.string.error_server_unknown),
            ),
        ),
        HomePreviewScenario(
            name = "خانه - خطای دسته‌بندی‌ها",
            state = HomeContract.State(
                hasCategoriesError = true,
                characters = previewHomeCharacters,
            ),
        ),
        HomePreviewScenario(
            name = "خانه - خطای شخصیت‌ها",
            state = HomeContract.State(
                categories = previewHomeCategories,
                charactersError = UiText.StringResource(R.string.error_server_unknown),
            ),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}

private val previewHomeCategories = listOf(
    CategoryUiModel(id = 1L, name = "قصه‌های صوتی", imageUrl = null),
    CategoryUiModel(id = 2L, name = "داستان‌های کهن", imageUrl = null),
    CategoryUiModel(id = 3L, name = "قصه‌های خواب", imageUrl = null),
    CategoryUiModel(id = 4L, name = "داستان‌های حیوانات", imageUrl = null),
    CategoryUiModel(id = 5L, name = "آموزنده", imageUrl = null),
)

private val previewHomeCharacters = listOf(
    CharacterUiModel(id = 1L, name = "شنگول", imageUrl = null),
    CharacterUiModel(id = 2L, name = "منگول", imageUrl = null),
    CharacterUiModel(id = 3L, name = "روباه مکار", imageUrl = null),
    CharacterUiModel(id = 4L, name = "خرگوش باهوش", imageUrl = null),
    CharacterUiModel(id = 5L, name = "جوجه طلایی", imageUrl = null),
)
