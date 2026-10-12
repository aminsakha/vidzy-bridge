package ir.kidzyland.story.feature.info

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText

internal data class InfoPreviewScenario(
    val name: String,
    val state: InfoContract.State,
)

internal class InfoPreviewProvider : PreviewParameterProvider<InfoPreviewScenario> {
    override val values = sequenceOf(
        InfoPreviewScenario(
            name = "درباره پرنده",
            state = InfoContract.State(
                pageType = InfoPageType.AboutUs,
                content =
                    "<b>پرنده؛ قصه‌های صوتی کودکانه</b><br><br>" +
                        "دوران کودکی همه ما با قصه گره خورده است؛ قصه‌هایی که ما را به دنیای خیال می‌برند.",
                isLoading = false,
            ),
        ),
        InfoPreviewScenario(
            name = "حریم خصوصی",
            state = InfoContract.State(
                pageType = InfoPageType.PrivacyPolicy,
                content =
                    "در پرنده، امنیت و حفظ اطلاعات شخصی شما مهم است و از آن‌ها با دقت و مسئولیت‌پذیری محافظت می‌کنیم.",
                isLoading = false,
            ),
        ),
        InfoPreviewScenario(
            name = "اطلاعات - خطا",
            state = InfoContract.State(
                pageType = InfoPageType.AboutUs,
                isLoading = false,
                errorMessage = UiText.DynamicString("اینترنت رو چک کن"),
            ),
        ),
        InfoPreviewScenario(
            name = "اطلاعات - بارگذاری",
            state = InfoContract.State(pageType = InfoPageType.AboutUs),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
