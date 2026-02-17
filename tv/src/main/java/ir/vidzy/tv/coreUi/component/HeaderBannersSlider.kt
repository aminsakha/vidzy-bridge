package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.tbuonomo.viewpagerdotsindicator.compose.DotsIndicator
import com.tbuonomo.viewpagerdotsindicator.compose.model.DotGraphic
import com.tbuonomo.viewpagerdotsindicator.compose.type.SpringIndicatorType
import ir.vidzy.tv.coreUi.component.model.BannerSliderModel
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.transparent
import ir.vidzy.tv.coreUi.theme.white
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HeaderBannersSlider(banners: List<BannerSliderModel>) {

    val pagerState = rememberPagerState(pageCount = { banners.size })
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()

    if (banners.size > 1) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(6000)
                val nextPage = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(
        modifier = Modifier
            .focusRequester(focusRequester)
            .onKeyEvent() { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionRight -> {
                            if (banners.isNotEmpty()) {
                                coroutineScope.launch {
                                    val next = (pagerState.currentPage + 1) % banners.size
                                    pagerState.animateScrollToPage(next)
                                }
                            }
                            true
                        }

                        Key.DirectionLeft -> {
                            coroutineScope.launch {
                                val prev = if (pagerState.currentPage - 1 < 0)
                                    banners.lastIndex else pagerState.currentPage - 1
                                pagerState.animateScrollToPage(prev)
                            }
                            true
                        }

                        else -> false
                    }
                } else false
            }
            .focusable()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false
            ) { page ->
                HeaderBanner(
                    banner = banners[page].image,
                    isBackPressVisible = false,
                    onBackPress = {},
                    onWhiteButtonClicked = {},
                    onPurpleButtonClicked = {}
                )
            }

            DotsIndicator(
                dotCount = banners.size,
                type = SpringIndicatorType(
                    dotsGraphic = DotGraphic(
                        size = 10.dp,
                        borderWidth = Dimens.boarderWidthTiny,
                        borderColor = white,
                        color = transparent
                    ),
                    selectorDotGraphic = DotGraphic(
                        Dimens.dotSizeTiny,
                        color = white
                    )
                ),
                pagerState = pagerState,
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .align(Alignment.BottomCenter)
                    .focusable(false)
            )
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

}