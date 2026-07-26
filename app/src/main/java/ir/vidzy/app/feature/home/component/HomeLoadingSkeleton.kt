package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
internal fun HomeLoadingSkeleton() {
    val skeletonColor = VidzyTheme.colors.surfaceCardContainer

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "loading_banner") {
            Box(
                modifier =
                    Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth()
                        .aspectRatio(2.18f)
                        .shimmer()
                        .background(skeletonColor),
            )
        }

        item(key = "loading_characters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(count = 6) {
                    Box(
                        modifier =
                            Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .shimmer()
                                .background(skeletonColor),
                    )
                }
            }
        }

        items(count = 3, key = { "loading_thumbnail_section_$it" }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = 15.dp)
                            .width(96.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                            .background(skeletonColor),
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 15.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                ) {
                    items(count = 4) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .width(130.dp)
                                        .height(85.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .shimmer()
                                        .background(skeletonColor),
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .width(88.dp)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .shimmer()
                                        .background(skeletonColor),
                            )
                        }
                    }
                }
            }
        }
    }
}
