package ir.kidzyland.story.feature.characterstories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.story.CategoryStory

data class CharacterStoriesPreviewScenario(
    val name: String,
    val stories: List<CategoryStory> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)

class CharacterStoriesPreviewProvider : PreviewParameterProvider<CharacterStoriesPreviewScenario> {
    override val values = sequenceOf(
        CharacterStoriesPreviewScenario("بارگذاری", isLoading = true),
        CharacterStoriesPreviewScenario("قصه‌ها", stories = listOf(
            CategoryStory(1L, "کلاغ و رنگین‌کمان", null, 4.5f),
            CategoryStory(2L, "دوستان جنگل", null, 3.5f),
        )),
        CharacterStoriesPreviewScenario("بدون قصه"),
        CharacterStoriesPreviewScenario("خطا", hasError = true),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
