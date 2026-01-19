package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.primaryColorPurple500

@Composable
fun MainBackground(content: @Composable () -> Unit) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(primaryColorPurple500),
        contentAlignment = Alignment.Center
    ) {

        Image(
            painter = painterResource(R.drawable.bg_background),
            contentScale = ContentScale.FillBounds,
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        content()

    }
}