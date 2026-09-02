package ir.vidzy.tv.profile.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.profile.components.model.ChildrenItemModel
import ir.vidzy.tv.profile.components.model.ProfileDetailModel

@Composable
fun ProfileDetail(
    profileDetail: ProfileDetailModel,
    userPhoneNumber: String,
    children: List<ChildrenItemModel>,
    onItemClick: (Long) -> Unit,
) {
    var shouldShowChildrenList by remember { mutableStateOf(false) }
    val rotation by
    animateFloatAsState(
        targetValue = if (shouldShowChildrenList) 180f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "rotation",
    )

    Box(modifier = Modifier
        .padding(top = 18.dp)
        .fillMaxWidth(0.5f)) {
        VidzyDialog(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 35.dp)
                .fillMaxWidth(),
            sizeMode = DialogSizeMode.WrapHeight,
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp)
                    .padding(top = 35.dp, bottom = 10.dp)
            ) {
                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier =
                            Modifier
                                .align(Alignment.Bottom)
                                .fillMaxHeight()
                                .tvFocusableScale(1.05f)
                                .noRippleClick {},
                    ) {
                        Text(
                            text =
                                if (profileDetail.isParentLoggedIn())
                                    stringResource(R.string.profile_phone_number)
                                else profileDetail.name ?: "",
                            style = VidzyTheme.typography.titleSmall,
                            color = VidzyTheme.colors.textBrand,
                            modifier = Modifier.align(Alignment.Bottom),
                        )

                        if (!profileDetail.isParentLoggedIn())
                            VerticalDivider(
                                thickness = 1.dp,
                                modifier =
                                    Modifier
                                        .padding(horizontal = 6.dp)
                                        .background(VidzyTheme.colors.borderDefault)
                                        .height(20.dp)
                                        .align(Alignment.Bottom),
                                color = VidzyTheme.colors.borderDefault,
                            )

                        Text(
                            text =
                                if (profileDetail.isParentLoggedIn()) userPhoneNumber
                                else
                                    stringResource(
                                        R.string.profile_age,
                                        profileDetail.age.toString(),
                                    ),
                            style = VidzyTheme.typography.titleSmall,
                            color = VidzyTheme.colors.textBrand,
                            modifier = Modifier.align(Alignment.Bottom),
                        )
                    }

                    if (!profileDetail.isParentLoggedIn() && children.isNotEmpty())
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier =
                                Modifier
                                    .align(Alignment.Bottom)
                                    .fillMaxHeight()
                                    .padding(end = 4.dp, bottom = 4.dp)
                                    .tvFocusableScale(1.05f)
                                    .noRippleClick {
                                        shouldShowChildrenList = !shouldShowChildrenList
                                    },
                        ) {
                            Text(
                                text =
                                    if (profileDetail.isParentLoggedIn()) userPhoneNumber
                                    else stringResource(R.string.profile_children_login_text),
                                style = VidzyTheme.typography.titleSmall,
                                color = VidzyTheme.colors.textBrand,
                                modifier = Modifier.align(Alignment.Bottom),
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Image(
                                painter = painterResource(R.drawable.ic_more_children),
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .align(Alignment.Bottom)
                                        .graphicsLayer {
                                            rotationZ = rotation
                                        },
                            )
                        }
                }

                if (shouldShowChildrenList && children.isNotEmpty()) {

                    VerticalDivider(
                        thickness = 1.dp,
                        modifier =
                            Modifier
                                .padding(vertical = 8.dp)
                                .background(VidzyTheme.colors.brandPrimary)
                                .height(1.dp)
                                .fillMaxWidth()
                                .align(Alignment.CenterHorizontally),
                        color = VidzyTheme.colors.brandPrimary,
                    )

                    ChildrenList(children = children, onItemClick = onItemClick)
                }
            }
        }

        if (!profileDetail.isParentLoggedIn())
            AsyncImage(
                model = profileDetail.avatar.createImageUrl(),
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_user_profile_place_holder),
                error = painterResource(R.drawable.ic_user_profile_place_holder),
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .align(AbsoluteAlignment.TopRight)
                        .padding(start = 12.dp)
                        .size(70.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .border(
                            width = 2.dp,
                            color = VidzyTheme.colors.onPrimary,
                            shape = RoundedCornerShape(100.dp),
                        ),
            )
    }
}
