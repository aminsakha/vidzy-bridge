package ir.vidzy.app.feature.login.otp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.os.BundleCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

class SmsRetrieverReceiver(private val listener: Listener) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        try {
            if (intent?.action != SmsRetriever.SMS_RETRIEVED_ACTION) return

            val status =
                intent.extras?.let { extras ->
                    BundleCompat.getParcelable(
                        extras,
                        SmsRetriever.EXTRA_STATUS,
                        Status::class.java,
                    )
                }
            when (status?.statusCode) {
                CommonStatusCodes.SUCCESS -> {
                    val message = intent.extras?.getString(SmsRetriever.EXTRA_SMS_MESSAGE)
                    listener.onSmsReceived(message)
                }

                CommonStatusCodes.TIMEOUT -> listener.onTimeout()

                CommonStatusCodes.API_NOT_CONNECTED -> listener.onError(ERROR_API_NOT_CONNECTED)

                CommonStatusCodes.NETWORK_ERROR -> listener.onError(ERROR_NETWORK)

                else -> listener.onError(ERROR_UNKNOWN)
            }
        } catch (exception: Exception) {
            listener.onError(ERROR_UNKNOWN)
        }
    }

    interface Listener {
        fun onSmsReceived(message: String?)

        fun onTimeout()

        fun onError(error: String)
    }

    private companion object {
        const val ERROR_API_NOT_CONNECTED = "API NOT CONNECTED"
        const val ERROR_NETWORK = "NETWORK ERROR"
        const val ERROR_UNKNOWN = "SOME THING WENT WRONG"
    }
}
