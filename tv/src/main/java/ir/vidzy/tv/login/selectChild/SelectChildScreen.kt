package ir.vidzy.tv.login.selectChild

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.login.selectChild.component.SelectChildList

@Composable
fun SelectChildScreen() {
    val viewModel = hiltViewModel<SelectChildViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is SelectChildViewModel.Event.Toast -> {
                toast.showToast(event.message)
            }

            SelectChildViewModel.Event.NavigateToProfileScreen ->
                navigation.navigate(Screen.Profile.route) {
                    popUpTo(Screen.LoginRoute.route) { inclusive = true }
                }
        }
    }

    SelectChildScreenContent(state = state, onSelectedChild = viewModel::loginAuthorizedChild)
}

@Composable
fun SelectChildScreenContent(state: SelectChildViewModel.State, onSelectedChild: (Long) -> Unit) {
    MainBackground {
        if (state.dependentUsers.isNotEmpty()) {
            Card(shape = RoundedCornerShape(10.dp)) {
                Column(
                    modifier =
                        Modifier
                            .height(350.dp)
                            .width(550.dp)
                            .background(
                                brush =
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                VidzyTheme.colors.secondaryContainer,
                                                VidzyTheme.colors.onPrimary,
                                            ),
                                        center = Offset(1000f, 1500f),
                                        radius = 1400f,
                                    )
                            )
                            .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.login_select_child_text),
                        style = VidzyTheme.typography.paragraphSmall,
                        color = VidzyTheme.colors.textBrand,
                    )

                    Text(
                        text = stringResource(R.string.login_select_child_on_click_text),
                        style = VidzyTheme.typography.paragraphSmall,
                        color = VidzyTheme.colors.textBrand,
                        modifier = Modifier.padding(top = 4.dp),
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    SelectChildList(
                        childList = state.dependentUsers.toList(),
                        onSelectedChild = onSelectedChild,
                    )
                }
            }
        }

        if (state.loading) Loading()
    }
}
