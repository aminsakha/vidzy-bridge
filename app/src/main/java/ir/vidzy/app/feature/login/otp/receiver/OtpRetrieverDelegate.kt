package ir.vidzy.app.feature.login.otp.receiver

import android.annotation.SuppressLint
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import com.google.android.gms.auth.api.phone.SmsRetriever
import ir.vidzy.data.util.Logger

class OtpRetrieverDelegate(
  private val context: Context,
  private val onOtpReceived: (String) -> Unit,
) : SmsRetrieverReceiver.Listener {

  private var smsReceiver: SmsRetrieverReceiver? = null

  @SuppressLint("UnspecifiedRegisterReceiverFlag")
  fun start() {
    try {
      stop()

      smsReceiver =
        SmsRetrieverReceiver(listener = this).also { receiver ->
          val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)

          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, intentFilter, Context.RECEIVER_EXPORTED)
          } else {
            context.registerReceiver(receiver, intentFilter)
          }
        }

      SmsRetriever.getClient(context)
        .startSmsRetriever()
        .addOnSuccessListener { Logger.d("SmsRetriever start successfully") }
        .addOnFailureListener { Logger.d("SmsRetriever start has error, ${it.stackTrace}") }
    } catch (exception: Exception) {
      Logger.e(exception = exception)
    }
  }

  fun stop() {
    smsReceiver?.let { receiver ->
      try {
        context.unregisterReceiver(receiver)
      } catch (exception: Exception) {
        Logger.e(exception = exception)
      }
      smsReceiver = null
    }
  }

  override fun onSmsReceived(message: String?) {
    Logger.d("otp received, $message")
    message?.let { sms -> extractSixDigitOtp(sms)?.let(onOtpReceived) }
    stop()
  }

  override fun onTimeout() {
    Logger.d("Otp retriever timeout")
    stop()
  }

  override fun onError(error: String) {
    Logger.d("Otp retriever has an error, $error")
    stop()
  }

  private fun extractSixDigitOtp(input: String): String? {
    return OTP_REGEX.find(input)?.value
  }

  private companion object {
    val OTP_REGEX = Regex("\\d{6}")
  }
}
