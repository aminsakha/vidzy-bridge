package ir.kidzyland.story.view.activity.api_log.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DeveloperSettingDivider() {
    Box(
        modifier =
            Modifier.padding(12.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.5f))
    )
}
