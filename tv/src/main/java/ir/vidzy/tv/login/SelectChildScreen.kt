package ir.vidzy.tv.login

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.model.SelectChildModel
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.purple100
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow50
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.login.SelectChildViewModel.Event

@Composable
fun SelectChildScreen() {
    val viewModel = hiltViewModel<SelectChildViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> {
                toast.showToast(event.message)
            }

            Event.NavigateToProfileScreen ->
                navigation.navigate(Screen.Profile.route) {
                    popUpTo(Screen.LoginRoute.route) {
                        inclusive = true
                    }
                }
        }
    }

    SelectChildScreenContent(
        state = state,
        onSelectedChild = viewModel::loginAuthorizedChild
    )
}

@Composable
fun SelectChildScreenContent(
    state: SelectChildViewModel.State,
    onSelectedChild: (Long) -> Unit
) {
    MainBackground {

        if (state.dependentUsers.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .height(350.dp)
                        .width(550.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryColorYellow50, white
                                ),
                                center = Offset(1000f, 1500f),
                                radius = 1400f
                            )
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = stringResource(R.string.login_select_child_text),
                        style = AppTextStyles.textPurpleLarge
                    )

                    Text(
                        text = stringResource(R.string.login_select_child_on_click_text),
                        style = AppTextStyles.textPurpleLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    SelectChildList(
                        childList = state.dependentUsers.toList(),
                        onSelectedChild = onSelectedChild
                    )
                }
            }
        }

        (state.authorizedChildState.isLoading || state.parentChildrenState.isLoading).Loading()
    }
}

@Composable
fun SelectChildList(childList: List<SelectChildModel>, onSelectedChild: (ssoId: Long) -> Unit) {

    LazyRow(
        modifier = Modifier.fillMaxWidth(0.9f),
        horizontalArrangement = Arrangement.Center
    ) {
        items(childList.size) {
            SelectChildItem(childList[it]) { ssoId ->
                onSelectedChild(ssoId)
            }
        }
    }

}

@Composable
fun SelectChildItem(child: SelectChildModel, onSelectedChild: (ssoId: Long) -> Unit) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    Column(
        modifier = Modifier
            .padding(14.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onSelectedChild(child.ssoId)
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AsyncImage(
            model = child.avatar.createImageUrl(),
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_children_profile_place_holder),
            error = painterResource(R.drawable.ic_children_profile_place_holder),
            modifier = Modifier
                .size(65.dp)
                .padding(2.dp)
                .clip(RoundedCornerShape(100.dp))
                .border(1.5.dp, purple100, RoundedCornerShape(100.dp))
                .padding(1.dp)
                .border(1.dp, Primary500, RoundedCornerShape(100.dp))
                .padding(1.dp)
                .border(1.5.dp, white, RoundedCornerShape(100.dp))
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                )

        )

        child.name?.let {
            Text(
                text = it,
                style = AppTextStyles.textPurple,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

    }

}