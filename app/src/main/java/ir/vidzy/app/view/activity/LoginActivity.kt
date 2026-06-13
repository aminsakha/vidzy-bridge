package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.feature.login.phonenumber.ui.PhoneNumberScreenRoot
import ir.vidzy.app.feature.login.phonenumber.ui.PhoneNumberViewModel

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

  private val phoneNumberViewModel: PhoneNumberViewModel by viewModels()

  private var destination: LoginDestination by mutableStateOf(LoginDestination.PhoneNumber)

  private sealed interface LoginDestination {
    data object PhoneNumber : LoginDestination

    data class Otp(val phoneNumber: String) : LoginDestination

    data object SelectChild : LoginDestination
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setupBackHandler()

    setContent {
      ProvideVidzyTheme {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .systemBarsPadding()
              .background(VidzyTheme.colors.surfaceBackground)
        ) {
          when (destination) {
            LoginDestination.PhoneNumber ->
              PhoneNumberScreenRoot(
                viewModel = phoneNumberViewModel,
                onNavigateToOtp = { phoneNumber ->
                  destination = LoginDestination.Otp(phoneNumber)
                },
                onNavigateBack = { showMainActivity() },
              )

            is LoginDestination.Otp -> EmptyLoginDestination()

            LoginDestination.SelectChild -> EmptyLoginDestination()
          }
        }
      }
    }
  }

  @Composable
  private fun EmptyLoginDestination() {
    Box(modifier = Modifier.fillMaxSize().background(VidzyTheme.colors.surfaceBackground))
  }

  private fun setupBackHandler() {
    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
          when (destination) {
            LoginDestination.PhoneNumber -> showMainActivity()
            is LoginDestination.Otp -> destination = LoginDestination.PhoneNumber
            LoginDestination.SelectChild -> destination = LoginDestination.PhoneNumber
          }
        }
      },
    )
  }
}
