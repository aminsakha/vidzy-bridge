package ir.kidzyland.story.feature.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.story.R

internal data class HomePreviewScenario(
    val name: String,
    val state: HomeContract.State,
)

internal class HomePreviewProvider : PreviewParameterProvider<HomePreviewScenario> {
    private val content = HomeContract.State(
        categories = previewHomeCategories,
        characters = previewHomeCharacters,
    )

    override val values = sequenceOf(
        HomePreviewScenario(
            name = "خانه - محتوا",
            state = content.copy(
                recommendedStory = Story(id = 1L, persianName = "قصه مردی که لب نداشت", episode = "قسمت ۱۲"),
            ),
        ),
        HomePreviewScenario(
            name = "خانه - بارگذاری پیشنهاد پرنده",
            state = content.copy(isRecommendationLoading = true),
        ),
        HomePreviewScenario(
            name = "خانه - بدون پیشنهاد پرنده",
            state = content,
        ),
        HomePreviewScenario(
            name = "خانه - خطای پیشنهاد پرنده",
            state = content.copy(hasRecommendationError = true),
        ),
        HomePreviewScenario(
            name = "خانه - با بنر",
            state = content.copy(
                banners = listOf(
                    Banner(
                        entityId = 1L,
                        name = "چالش پرنده",
                        type = BannerType.HomePage,
                        imageUrl = "android.resource://ir.kidzyland.story/${R.drawable.challenge_detail_footer}",
                        link = null,
                    ),
                ),
            ),
        ),
        HomePreviewScenario(
            name = "خانه - بارگذاری",
            state = HomeContract.State(
                isCategoriesLoading = true,
                isCharactersLoading = true,
                isRecommendationLoading = true,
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
    previewCategory(1L, "قصه‌های صوتی"),
    previewCategory(2L, "داستان‌های کهن"),
    previewCategory(3L, "قصه‌های خواب"),
    previewCategory(4L, "داستان‌های حیوانات"),
    previewCategory(5L, "آموزنده"),
)

private fun previewCategory(id: Long, name: String) = Category(
    id = id,
    name = name,
    displayName = null,
    image = null,
    iconSquare = null,
    children = null,
    level = null,
    order = null,
)

private val previewHomeCharacters = listOf(
    StoryCharacter(entityId = 1L, name = "شنگول", imageUrl = null),
    StoryCharacter(entityId = 2L, name = "منگول", imageUrl = null),
    StoryCharacter(entityId = 3L, name = "روباه مکار", imageUrl = null),
    StoryCharacter(entityId = 4L, name = "خرگوش باهوش", imageUrl = null),
    StoryCharacter(entityId = 5L, name = "جوجه طلایی", imageUrl = null),
)
