package ir.kidzyland.story.feature.login.otp.receiver

import android.content.Context
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.phone.SmsRetriever

class OtpRetrieverDelegate(
    context: Context,
    private val onOtpReceived: (String) -> Unit,
) : SmsRetrieverReceiver.Listener {
    private val applicationContext = context.applicationContext
    private var smsReceiver: SmsRetrieverReceiver? = null

    fun start() {
        stop()
        try {
            smsReceiver =
                SmsRetrieverReceiver(this).also { receiver ->
                    ContextCompat.registerReceiver(
                        applicationContext,
                        receiver,
                        IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION),
                        SmsRetriever.SEND_PERMISSION,
                        null,
                        ContextCompat.RECEIVER_EXPORTED,
                    )
                }
            SmsRetriever.getClient(applicationContext).startSmsRetriever().addOnFailureListener {
                stop()
            }
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        smsReceiver?.let { receiver ->
            try {
                applicationContext.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // The receiver may already have been removed by the platform.
            }
        }
        smsReceiver = null
    }

    override fun onSmsReceived(message: String?) {
        message?.let { OTP_REGEX.find(it)?.value }?.let(onOtpReceived)
        stop()
    }

    override fun onStopped() {
        stop()
    }

    private companion object {
        val OTP_REGEX = Regex("(?<!\\d)\\d{6}(?!\\d)")
    }
}
