package ir.kidzyland.story.feature.allcategories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.story.Category

internal data class AllCategoriesPreviewScenario(
    val name: String,
    val state: AllCategoriesContract.State,
)

internal class AllCategoriesPreviewProvider : PreviewParameterProvider<AllCategoriesPreviewScenario> {
    override val values = sequenceOf(
        AllCategoriesPreviewScenario(
            name = "دسته‌بندی‌ها",
            state = AllCategoriesContract.State(
                categories =
                    List(8) { index ->
                        Category(
                            id = index.toLong(),
                            name = "دسته‌بندی ${index + 1}",
                            displayName = null,
                            image = null,
                            iconSquare = null,
                            children = null,
                            level = null,
                            order = null,
                        )
                    },
                isLoading = false,
            ),
        ),
        AllCategoriesPreviewScenario(
            name = "دسته‌بندی‌ها - خطا",
            state = AllCategoriesContract.State(isLoading = false, hasError = true),
        ),
        AllCategoriesPreviewScenario(
            name = "دسته‌بندی‌ها - بارگذاری",
            state = AllCategoriesContract.State(isLoading = true),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
