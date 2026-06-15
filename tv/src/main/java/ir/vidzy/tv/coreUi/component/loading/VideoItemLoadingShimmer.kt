package ir.vidzy.tv.coreUi.component.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import ir.vidzy.tv.coreUi.theme.Dimens

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun VideoItemLoadingShimmer() {
  val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
  Column(
    modifier =
      Modifier.height(190.dp)
        .width(200.dp)
        .padding(start = 12.dp, top = 12.dp)
        .clip(RoundedCornerShape(Dimens.cornerRadiusVideoItem))
        .shimmer(shimmer)
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(Color.Gray.copy(alpha = 0.9f)))
  }
}
