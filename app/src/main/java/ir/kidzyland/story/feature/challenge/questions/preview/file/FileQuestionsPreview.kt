package ir.kidzyland.story.feature.challenge.questions.preview.file

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.toast.ParandeTopToastContent
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreen
import ir.kidzyland.story.feature.challenge.questions.preview.scenario.ChallengeQuestionsPreviewScenario

@Preview(name = "بارگذاری فایل", group = "FILE", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun FileQuestionsPreview(@PreviewParameter(FilePreviewProvider::class) scenario: ChallengeQuestionsPreviewScenario) {
    ProvideParandeTheme {
        Box(Modifier.fillMaxSize()) {
            ChallengeQuestionsScreen(scenario.state, {})
            scenario.toastMessage?.let {
                ParandeTopToastContent(
                    message = it.asString(),
                    type = scenario.toastType,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp).widthIn(max = 312.dp),
                )
            }
        }
    }
}
