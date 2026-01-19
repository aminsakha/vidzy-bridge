package ir.vidzy.tv.coreUi.ext

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.Dimens

@Composable
fun Boolean.Loading() {
    if (this)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LottieView(
                animation = R.raw.loading_white,
                modifier = Modifier
                    .size(Dimens.loadingSize)
            )
        }

}

@Composable
fun Loading() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LottieView(
            animation = R.raw.loading_white,
            modifier = Modifier
                .size(Dimens.loadingSize)
        )
    }
}

@Composable
fun MoreItemLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LottieView(
            animation = R.raw.anim_show_more,
            modifier = Modifier
                .size(Dimens.loadingSize)
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun VideoItemLoadingShimmer() {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    Column(
        modifier = Modifier
            .height(190.dp)
            .width(200.dp)
            .padding(start = 12.dp, top = 12.dp)
            .clip(RoundedCornerShape(Dimens.cornerRadiusVideoItem))
            .shimmer(shimmer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Color.Gray.copy(alpha = 0.9f))
        )
    }
}