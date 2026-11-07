package ir.kidzyland.story.feature.challenge.detail

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailStatus
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailUiModel
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeStoryUiModel

internal data class ChallengeDetailPreviewScenario(val name: String, val state: ChallengeDetailContract.State)

internal class ChallengeDetailPreviewProvider : PreviewParameterProvider<ChallengeDetailPreviewScenario> {
    private val detail = ChallengeDetailUiModel(
        title = "مسابقه قصه‌گویی",
        rules = "قصه «کلاغ پردردسر» رو گوش کن و ۴ سوال رو درست جواب بده تا وارد قرعه‌کشی بشی.",
        prize = "۵۰ جایزه ۵۰۰ هزار تومانی",
        endDate = "۱۰ شهریور",
        announcementDate = "نهم مرداد",
        startsAt = System.currentTimeMillis() + 20 * 86_400_000L + 5 * 3_600_000L + 23 * 60_000L + 30_000L,
        status = ChallengeDetailStatus.Active,
        showWinners = true,
    )
    private val stories = listOf(
        ChallengeStoryUiModel(47592931L, "کلاغ پردردسر", null),
        ChallengeStoryUiModel(47637335L, "ماجرای جنگل", null),
        ChallengeStoryUiModel(47592932L, "یک دوست تازه", null),
    )

    override val values = sequence {
        yield(ChallengeDetailPreviewScenario("جشن تعاملی ـ روی صفحه بزن", ChallengeDetailContract.State(detail.copy(stories = stories))))
        yield(ChallengeDetailPreviewScenario("بارگذاری", ChallengeDetailContract.State(isLoading = true)))
        yield(ChallengeDetailPreviewScenario("خطا و تلاش دوباره", ChallengeDetailContract.State(errorMessage = UiText.DynamicString("ارتباط با اینترنت برقرار نیست."))))
        for (status in ChallengeDetailStatus.entries) {
            val name = when (status) {
                ChallengeDetailStatus.Upcoming -> "پیش از شروع"
                ChallengeDetailStatus.Active -> "آماده شرکت"
                ChallengeDetailStatus.Participated -> "شرکت کرده"
                ChallengeDetailStatus.Ended -> "تمام‌شده"
            }
            val current = detail.copy(status = status, winnersUrl = "https://kidzy.land".takeIf { status == ChallengeDetailStatus.Ended })
            yield(ChallengeDetailPreviewScenario("$name ـ بدون قصه", ChallengeDetailContract.State(current)))
            yield(ChallengeDetailPreviewScenario("$name ـ یک قصه", ChallengeDetailContract.State(current.copy(stories = stories.take(1)))))
            yield(ChallengeDetailPreviewScenario("$name ـ چند قصه", ChallengeDetailContract.State(current.copy(stories = stories))))
        }
        yield(ChallengeDetailPreviewScenario("برنده‌ها غیرفعال", ChallengeDetailContract.State(detail.copy(showWinners = false, winnersUrl = "https://kidzy.land"))))
        yield(ChallengeDetailPreviewScenario("برنده‌ها فعال", ChallengeDetailContract.State(detail.copy(winnersUrl = "https://kidzy.land"))))
    }

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
