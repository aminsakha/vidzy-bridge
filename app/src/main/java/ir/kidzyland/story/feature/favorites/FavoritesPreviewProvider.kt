package ir.kidzyland.story.feature.favorites

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.story.Story

data class FavoritesPreviewScenario(val name: String, val state: FavoritesContract.State)

class FavoritesPreviewProvider : PreviewParameterProvider<FavoritesPreviewScenario> {
    override val values =
        sequenceOf(
            FavoritesPreviewScenario(
                name = "لیست محبوب‌ها",
                state =
                    FavoritesContract.State(
                        stories =
                            listOf(
                                Story(id = 1L, persianName = "قصه مردی که لب نداشت"),
                                Story(id = 2L, persianName = "شنگول و منگول"),
                                Story(id = 3L, persianName = "کدو قلقله‌زن"),
                            )
                    ),
            ),
            FavoritesPreviewScenario(
                name = "در حال بارگذاری",
                state = FavoritesContract.State(isLoading = true),
            ),
            FavoritesPreviewScenario(
                name = "خطا",
                state = FavoritesContract.State(hasError = true),
            ),
            FavoritesPreviewScenario(
                name = "لیست خالی",
                state = FavoritesContract.State(stories = emptyList()),
            ),
            FavoritesPreviewScenario(
                name = "دیالوگ تایید حذف",
                state =
                    FavoritesContract.State(
                        stories = listOf(Story(id = 1L, persianName = "قصه مردی که لب نداشت")),
                        pendingDeleteStory = Story(id = 1L, persianName = "قصه مردی که لب نداشت"),
                    ),
            ),
        )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
