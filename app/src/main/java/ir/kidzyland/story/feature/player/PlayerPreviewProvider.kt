package ir.kidzyland.story.feature.player

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.model.PlayerDetailsUiModel
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel

internal data class PlayerPreviewScenario(
    val name: String,
    val state: PlayerContract.State,
)

internal class PlayerPreviewProvider : PreviewParameterProvider<PlayerPreviewScenario> {
    override val values = sequenceOf(
        PlayerPreviewScenario(
            name = "بارگذاری تصاویر قصه",
            state = PlayerContract.State(),
        ),
        PlayerPreviewScenario(
            name = "تصاویر و قصه‌های پیشنهادی",
            state = PlayerContract.State(
                isGalleryLoading = false,
                slides = listOf(PlayerSlideUiModel(imageUrl = "", durationSeconds = null)),
                details = PlayerDetailsUiModel(
                    favoritePostId = 1L,
                    title = "قصه مردی که لب نداشت",
                    episode = "قسمت ۱۲",
                    duration = "۲۳:۰۷ دقیقه",
                    description = "روباه نارنجی و دوستانش در جنگلی نزدیک برکه زندگی می‌کنند. این جنگل ماجراهای زیادی دارد.",
                    rating = 3.1f,
                    ratingCount = 45,
                    isFavorite = false,
                    artworkUrl = null,
                ),
                positionMs = 80_000L,
                durationMs = 320_000L,
                isControllerConnected = true,
                canSeek = true,
                suggestedStories = List(5) { index ->
                    Story(
                        id = index.toLong(),
                        entityId = index.toLong(),
                        postId = null,
                        imagesGalleryModels = null,
                        imagesGalleryTimes = null,
                        tags = null,
                        timelineId = null,
                        hasSubscription = false,
                        audioFile = null,
                        audioTitle = null,
                        collectionPersianName = null,
                        coverImage = null,
                        displayMode = null,
                        englishName = null,
                        narrators = null,
                        persianName = "قصه مردی که لب نداشت",
                        previewImage = null,
                        price = null,
                        studio = null,
                        summaryFile = null,
                        text = null,
                        isFaved = false,
                        isRated = false,
                        durationTime = null,
                        downloadState = null,
                        submitted = null,
                        rate = 0f,
                        rateCount = 0,
                        episode = "قسمت ۱۲",
                    )
                },
            ),
        ),
        PlayerPreviewScenario(
            name = "خطای تصاویر قصه",
            state = PlayerContract.State(
                isGalleryLoading = false,
                galleryErrorMessage = UiText.StringResource(R.string.player_gallery_error),
            ),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
