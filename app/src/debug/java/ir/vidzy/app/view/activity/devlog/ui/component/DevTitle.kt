package ir.vidzy.app.view.activity.devlog.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp

@Composable
fun DevTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Ltr),
        modifier = modifier,
    )
}
