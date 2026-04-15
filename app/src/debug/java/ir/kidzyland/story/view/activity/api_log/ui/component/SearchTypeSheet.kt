package ir.kidzyland.story.view.activity.api_log.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.story.view.activity.api_log.ui.model.ApiSearchType

@Composable
fun SearchTypeSheet(
    modifier: Modifier = Modifier,
    onSelect: (searchType: ApiSearchType) -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = modifier.background(color = Color.White).padding(vertical = 16.dp),
    ) {
        ApiSearchType.entries.forEach {
            Text(
                text = it.value,
                color = Color.Black,
                style = TextStyle(textDirection = TextDirection.Ltr, fontSize = 16.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable { onSelect(it) }.padding(16.dp),
            )
            Box(
                modifier =
                    Modifier.fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.5f))
            )
        }
    }
}
