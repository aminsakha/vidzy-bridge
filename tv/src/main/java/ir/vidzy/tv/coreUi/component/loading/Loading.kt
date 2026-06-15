package ir.vidzy.tv.coreUi.component.loading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.ext.LottieView
import ir.vidzy.tv.coreUi.theme.Dimens

@Composable
fun Loading() {
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    LottieView(animation = R.raw.loading_white, modifier = Modifier.size(Dimens.loadingSize))
  }
}
