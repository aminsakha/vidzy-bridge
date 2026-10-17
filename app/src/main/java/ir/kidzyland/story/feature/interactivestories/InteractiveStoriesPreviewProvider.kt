package ir.kidzyland.story.feature.interactivestories

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.model.InteractiveStoryUiModel

data class InteractiveStoriesPreviewScenario(val name: String, val state: InteractiveStoriesContract.State)

class InteractiveStoriesPreviewProvider : PreviewParameterProvider<InteractiveStoriesPreviewScenario> {
    override val values = sequenceOf(
        InteractiveStoriesPreviewScenario("داستان‌ها", InteractiveStoriesContract.State(
            stories = List(3) { index ->
                InteractiveStoryUiModel(index.toLong(), "ماجراجویی در جنگل", null, null)
            },
        )),
        InteractiveStoriesPreviewScenario("بارگذاری", InteractiveStoriesContract.State(isLoading = true)),
        InteractiveStoriesPreviewScenario("بدون داستان", InteractiveStoriesContract.State()),
        InteractiveStoriesPreviewScenario("خطا", InteractiveStoriesContract.State(
            errorMessage = UiText.StringResource(R.string.error_no_network),
        )),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
