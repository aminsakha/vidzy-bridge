package ir.kidzyland.story.feature.login.selectchild

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.login.selectchild.component.previewChildren

internal data class SelectChildPreviewScenario(
    val name: String,
    val state: SelectChildContract.State,
)

internal class SelectChildPreviewProvider : PreviewParameterProvider<SelectChildPreviewScenario> {
    override val values = sequenceOf(
        SelectChildPreviewScenario(
            name = "انتخاب کودک - دو کودک",
            state = SelectChildContract.State(authorizedChildren = previewChildren.take(2)),
        ),
        SelectChildPreviewScenario(
            name = "انتخاب کودک - پنج کودک",
            state = SelectChildContract.State(authorizedChildren = previewChildren),
        ),
        SelectChildPreviewScenario(
            name = "انتخاب کودک - در حال بارگذاری",
            state = SelectChildContract.State(
                authorizedChildren = previewChildren.take(2),
                selectedChildSsoId = 2,
                isLoading = true,
            ),
        ),
        SelectChildPreviewScenario(
            name = "انتخاب کودک - خطا",
            state = SelectChildContract.State(
                authorizedChildren = previewChildren.take(2),
                selectedChildSsoId = 2,
                errorMessage = UiText.DynamicString("اینترنت رو چک کن"),
                canSubmit = true,
            ),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
