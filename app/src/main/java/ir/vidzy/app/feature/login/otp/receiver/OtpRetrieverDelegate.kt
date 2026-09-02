package ir.vidzy.app.feature.login.otp.receiver

import android.annotation.SuppressLint
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import com.google.android.gms.auth.api.phone.SmsRetriever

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

            SmsRetriever.getClient(context).startSmsRetriever()
        } catch (exception: Exception) {
        }
    }

    fun stop() {
        smsReceiver?.let { receiver ->
            try {
                context.unregisterReceiver(receiver)
            } catch (exception: Exception) {
            }
            smsReceiver = null
        }
    }

    override fun onSmsReceived(message: String?) {
        message?.let { sms -> extractSixDigitOtp(sms)?.let(onOtpReceived) }
        stop()
    }

    override fun onTimeout() {
        stop()
    }

    override fun onError(error: String) {
        stop()
    }

    private fun extractSixDigitOtp(input: String): String? {
        return OTP_REGEX.find(input)?.value
    }

    private companion object {
        val OTP_REGEX = Regex("\\d{6}")
    }
}
