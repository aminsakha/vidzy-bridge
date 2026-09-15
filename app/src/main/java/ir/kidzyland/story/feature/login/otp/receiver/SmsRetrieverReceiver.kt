package ir.kidzyland.story.feature.login.otp.receiver

import android.content.*
import androidx.core.os.BundleCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

class SmsRetrieverReceiver(private val listener: Listener) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != SmsRetriever.SMS_RETRIEVED_ACTION) return

        val status =
            intent.extras?.let { extras ->
                BundleCompat.getParcelable(extras, SmsRetriever.EXTRA_STATUS, Status::class.java)
            }
        when (status?.statusCode) {
            CommonStatusCodes.SUCCESS ->
                listener.onSmsReceived(intent.extras?.getString(SmsRetriever.EXTRA_SMS_MESSAGE))
            CommonStatusCodes.TIMEOUT -> listener.onStopped()
            else -> listener.onStopped()
        }
    }

    interface Listener {
        fun onSmsReceived(message: String?)

        fun onStopped()
    }
}
