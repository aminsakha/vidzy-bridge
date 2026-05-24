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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.OtpTextField
import ir.vidzy.tv.coreUi.component.PurpleButton
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow50
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.login.EnterOtpViewModel.Event

@Composable
fun EnterOtpCodeScreen(phoneNumber: String, requestOtpNumber: Int) {
    val viewModel = hiltViewModel<EnterOtpViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.setMobileNumberAndOtpTimer(phoneNumber, requestOtpNumber)
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> toast.showToast(event.message)
            Event.NavigateToProfileScreen -> navigation.navigate(Screen.Profile.route)
            Event.NavigateToSelectChildScreen -> navigation.navigate(Screen.SelectedChild.route)
        }
    }

    EnterOtpCodeScreenContent(
        state = state,
        onValueChange = viewModel::setOtpCode,
        onSendClicked = { viewModel.confirmParentOtpCode() },
        onSendCodeAgain = {
            if (state.canSendCodeAgain) {
                toast.showToast(
                    KidzyToastModel(
                        textRes = R.string.please_wait,
                        state = KidzyToastState.Error
                    )
                )
                viewModel.sendCodeAgain()
            }
        }
    )

}

@Composable
fun EnterOtpCodeScreenContent(
    state: EnterOtpViewModel.State,
    onValueChange: (String) -> Unit,
    onSendClicked: (String) -> Unit,
    onSendCodeAgain: () -> Unit
) {
    MainBackground {

        Box(
            modifier = Modifier
                .height(350.dp)
                .width(550.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryColorYellow50, white
                        ),
                        center = Offset(1000f, 1500f),
                        radius = 1400f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Text(
                text = stringResource(R.string.login_import_otp_title_text),
                style = AppTextStyles.textLargeBold
            )

            OtpTextField(
                value = state.otpCode,
                onValueChange = onValueChange,
                onSendClicked = onSendClicked
            )

            PurpleButton(
                text = timerTextButton(state.secondsToSendCodeAgain),
                modifier = Modifier
                    .padding(top = 20.dp),
                onClick = onSendCodeAgain
            )
        }
    }
}

@Composable
private fun timerTextButton(timer: Int): String = when {
    timer > 0 -> stringResource(R.string.login_validate_send_code_again_timer, timer.toString())
    timer == 0 -> stringResource(R.string.login_validate_send_code_again)
    else -> stringResource(R.string.Button_send_text)
}
