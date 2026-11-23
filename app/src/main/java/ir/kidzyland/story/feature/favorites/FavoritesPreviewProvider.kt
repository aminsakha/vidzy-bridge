package ir.kidzyland.story.feature.favorites

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.story.Story

data class FavoritesPreviewScenario(
    val name: String,
    val stories: List<Story> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    val pendingDeleteStory: Story? = null,
)

class FavoritesPreviewProvider : PreviewParameterProvider<FavoritesPreviewScenario> {
    override val values =
        sequenceOf(
            FavoritesPreviewScenario(
                name = "لیست محبوب‌ها",
                stories = listOf(
                    Story(id = 1L, persianName = "قصه مردی که لب نداشت"),
                    Story(id = 2L, persianName = "شنگول و منگول"),
                    Story(id = 3L, persianName = "کدو قلقله‌زن"),
                ),
            ),
            FavoritesPreviewScenario(
                name = "در حال بارگذاری",
                isLoading = true,
            ),
            FavoritesPreviewScenario(
                name = "خطا",
                hasError = true,
            ),
            FavoritesPreviewScenario(
                name = "لیست خالی",
            ),
            FavoritesPreviewScenario(
                name = "دیالوگ تایید حذف",
                stories = listOf(Story(id = 1L, persianName = "قصه مردی که لب نداشت")),
                pendingDeleteStory = Story(id = 1L, persianName = "قصه مردی که لب نداشت"),
            ),
        )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
