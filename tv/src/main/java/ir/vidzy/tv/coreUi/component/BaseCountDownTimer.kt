package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.primaryColorPurple200
import ir.vidzy.tv.coreUi.theme.white
import kotlinx.coroutines.delay

@Composable
fun BaseCountDownTimer(
    endTimeMillis: Long,
    modifier: Modifier = Modifier
) {
    var remainingMillis by remember { mutableLongStateOf(0L) }

    LaunchedEffect(endTimeMillis) {
        while (true) {
            val now = System.currentTimeMillis()
            remainingMillis = (endTimeMillis - now).coerceAtLeast(0)

            if (remainingMillis <= 0) break
            delay(1000)
        }
    }

    val days = remainingMillis / (24 * 60 * 60 * 1000)
    val hours = (remainingMillis / (60 * 60 * 1000)) % 24
    val minutes = (remainingMillis / (60 * 1000)) % 60
    val seconds = (remainingMillis / 1000) % 60

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CountDownTimerItem(seconds, "ثانیه")
        CountDownTimerItem(minutes, "دقیقه")
        CountDownTimerItem(hours, "ساعت")
        CountDownTimerItem(days, "روز")
    }
}

@Composable
fun CountDownTimerItem(time: Long, itemName: String) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(2.dp)
    ) {

        Box(
            modifier = Modifier
                .width(80.dp)
                .height(70.dp)
                .padding(3.5.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(primaryColorPurple200),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = if (time < 10) "0$time" else "$time",
                modifier = Modifier
                    .padding(horizontal = 2.dp),
                style = AppTextStyles.textWhiteBold.copy(
                    fontSize = 35.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

        }

        Text(
            itemName,
            style = AppTextStyles.textPurpleLarge
        )

    }

}

@Composable
@Preview
fun Prev() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(white)
    ) {

        BaseCountDownTimer(
            39643569
        )
    }

}