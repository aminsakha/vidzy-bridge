package ir.vidzy.app.feature.login.phonenumber.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

@Composable
fun PhoneNumberScreenRoot(viewModel: PhoneNumberViewModel, onNavigateToOtp: () -> Unit) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val onAction = viewModel::onAction
  val sideEffect = viewModel.sideEffect
  val context = LocalContext.current

  CollectSideEffect(sideEffect) { effect ->
    when (effect) {
      PhoneNumberContract.Effect.NavigateToOtp -> onNavigateToOtp()

      is PhoneNumberContract.Effect.ShowMessage -> {
        Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
      }
    }
  }

  PhoneNumberScreen(state = uiState, onAction = onAction)
}

@Composable
private fun PhoneNumberScreen(
  state: PhoneNumberContract.State,
  onAction: (PhoneNumberContract.Action) -> Unit,
) {}

@Preview(name = "Phone Number Screen", showBackground = true)
@Composable
private fun PhoneNumberScreenPreview() {
  ProvideVidzyTheme {
    PhoneNumberScreen(
      state =
        PhoneNumberContract.State(
          phoneNumber = "09123456789",
          isSubmitEnabled = true,
          isLoading = false,
        ),
      onAction = {},
    )
  }
}
