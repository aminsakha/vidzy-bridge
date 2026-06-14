package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.otp.receiver.OtpRetrieverDelegate
import ir.vidzy.app.feature.login.otp.ui.*
import ir.vidzy.app.feature.login.phonenumber.ui.*
import ir.vidzy.app.view.widget.Toaster

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

  private val phoneNumberViewModel: PhoneNumberViewModel by viewModels()
  private val otpViewModel: OtpViewModel by viewModels()

  private var destination: LoginDestination by mutableStateOf(LoginDestination.PhoneNumber)
  private val otpRetriever: OtpRetrieverDelegate by lazy {
    OtpRetrieverDelegate(
      context = this,
      onOtpReceived = { otpCode ->
        otpViewModel.onAction(OtpContract.Action.OtpCodeChanged(otpCode))
      },
    )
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
          AnimatedContent(
            targetState = destination,
            transitionSpec = {
              slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(durationMillis = LOGIN_NAVIGATION_ANIMATION_DURATION),
              ) +
                fadeIn(
                  animationSpec = tween(durationMillis = LOGIN_NAVIGATION_ANIMATION_DURATION)
                ) togetherWith
                slideOutOfContainer(
                  towards = AnimatedContentTransitionScope.SlideDirection.End,
                  animationSpec = tween(durationMillis = LOGIN_NAVIGATION_ANIMATION_DURATION),
                ) +
                  fadeOut(
                    animationSpec = tween(durationMillis = LOGIN_NAVIGATION_ANIMATION_DURATION)
                  ) using
                SizeTransform(clip = false)
            },
            label = "LoginDestinationAnimation",
          ) { currentDestination ->
            when (currentDestination) {
              LoginDestination.PhoneNumber ->
                PhoneNumberScreenRoot(
                  viewModel = phoneNumberViewModel,
                  onNavigateToOtp = { phoneNumber ->
                    destination = LoginDestination.Otp(phoneNumber)
                  },
                  onNavigateBack = { showMainActivity() },
                )

              is LoginDestination.Otp -> {
                OtpScreenRoot(
                  viewModel = otpViewModel,
                  phoneNumber = currentDestination.phoneNumber,
                  onNavigateBack = { destination = LoginDestination.PhoneNumber },
                  onNavigateToPhoneNumber = { destination = LoginDestination.PhoneNumber },
                  onNavigateToSelectChild = { destination = LoginDestination.SelectChild },
                  onFinishLogin = {
                    Toaster.message(this@LoginActivity, R.string.login_successful_page_description)
                    finishLoginActivity(RESULT_CANCELED)
                  },
                  onStartListeningForOtp = { otpRetriever.start() },
                )
              }

              LoginDestination.SelectChild -> EmptyLoginDestination()
            }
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

  override fun onDestroy() {
    otpRetriever.stop()
    super.onDestroy()
  }

  private companion object {
    const val LOGIN_NAVIGATION_ANIMATION_DURATION = 300
  }
}
