package ir.kidzyland.story.feature.challenge.list

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.paging.LoadState
import ir.kidzyland.domain.models.challenge.Challenge

internal data class ChallengeListPreviewScenario(
    val name: String,
    val challenges: List<Challenge> = emptyList(),
    val refresh: LoadState = LoadState.NotLoading(false),
    val append: LoadState = LoadState.NotLoading(true),
    val isRefreshing: Boolean = false,
)

internal class ChallengeListPreviewProvider : PreviewParameterProvider<ChallengeListPreviewScenario> {
    private val challenges = List(6) { index ->
        Challenge(
            entityId = index + 1L,
            name = listOf("نقاشی یک دوست مهربون", "قصه‌گوی کوچک", "دنیای رنگارنگ", "ماجرای جنگل")[index % 4],
            termsAndConditions = null,
            challengeStoryDetails = emptyList(),
            fromDateTime = 0L,
            toDateTime = 0L,
            winnersPageUrl = null,
            backgroundImage = null,
            winnersAnnouncementDateTime = 0L,
            expired = index > 1,
            prize = null,
        )
    }

    override val values = sequenceOf(
        ChallengeListPreviewScenario("مسابقه‌های فعال و تمام‌شده", challenges),
        ChallengeListPreviewScenario("ترتیب نامنظم سرور", challenges.reversed()),
        ChallengeListPreviewScenario("بارگذاری اولیه", refresh = LoadState.Loading),
        ChallengeListPreviewScenario("خطای اولیه", refresh = LoadState.Error(IllegalStateException())),
        ChallengeListPreviewScenario("فهرست خالی"),
        ChallengeListPreviewScenario("بارگذاری صفحه بعد", challenges, append = LoadState.Loading),
        ChallengeListPreviewScenario("خطای صفحه بعد", challenges, append = LoadState.Error(IllegalStateException())),
        ChallengeListPreviewScenario("تازه‌سازی", challenges, refresh = LoadState.Loading, isRefreshing = true),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
