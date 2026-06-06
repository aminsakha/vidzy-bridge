package ir.vidzy.tv.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.BaseTextField
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.PurpleButton
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow50
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.login.EnterPhoneNumberViewModel.Event

@Composable
fun EnterPhoneNumberScreen() {
    val viewModel = hiltViewModel<EnterPhoneNumberViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> {
                toast.showToast(event.message)
            }

            Event.NavigateToProfileScreen -> navigation.navigate(Screen.Profile.route)

            is Event.NavigateToEnterOtpScreen ->
                navigation.navigate(Screen.EnterOtpCode.withArg(event.phoneNumber, event.otpTimer))
        }
    }

    EnterPhoneNumberScreenContent(
        state = state,
        onChangeValue = viewModel::setMobileNumber,
        onSendClick = viewModel::requestForOtpCode,
    )
}

@Composable
fun EnterPhoneNumberScreenContent(
    state: EnterPhoneNumberViewModel.State,
    onChangeValue: (String) -> Unit,
    onSendClick: () -> Unit,
) {

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    MainBackground {
        Box(
            modifier =
                Modifier.height(350.dp)
                    .width(550.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(secondaryColorYellow50, white),
                                center = Offset(1000f, 1500f),
                                radius = 1400f,
                            )
                    )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.login_import_phone_number_title_text),
                style = AppTextStyles.textLargeBold,
            )

            BaseTextField(
                value = state.mobileNumber,
                hint = R.string.empty_hint_text,
                maxLines = 1,
                maxLength = 11,
                keyboardType = KeyboardType.Number,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp).height(50.dp),
                focusRequester = focusRequester,
                onValueChange = onChangeValue,
            )

            PurpleButton(
                textRes = R.string.Button_send_text,
                modifier = Modifier.padding(top = 20.dp),
                onClick = onSendClick,
            )
        }
    }
}
