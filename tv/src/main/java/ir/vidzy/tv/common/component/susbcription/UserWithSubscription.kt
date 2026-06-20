package ir.vidzy.tv.common.component.susbcription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun UserWithSubscription(subsName: String, timer: Long) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = subsName,
            style = VidzyTheme.typography.paragraphSmall,
            color = VidzyTheme.colors.textBrand,
        )

        BaseCountDownTimer(timer)
    }
}
