package ir.vidzy.app.feature.subscriptions

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.farsitel.bazaar.ILoginCheckService
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySubscriptionBinding
import ir.vidzy.app.feature.subscriptions.common.SubscriptionDestination
import ir.vidzy.app.feature.subscriptions.failedpayment.FailedPaymentScreenRoot
import ir.vidzy.app.feature.subscriptions.subscriptionplans.SubscriptionPlansScreenRoot
import ir.vidzy.app.feature.subscriptions.successpayment.SuccessPaymentScreenRoot
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.view.activity.BaseActivity

@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

    var service: ILoginCheckService? = null
    var connection: LoginCheckServiceConnection? = null
    var isLoggedIn: Boolean? = null

    private lateinit var binding: ActivitySubscriptionBinding

    companion object {
        private const val EXTRA_REDIRECT_URL = "redirect_url_extra"
        private const val EXTRA_SELECTED_ID = "selected_id_extra"
        private const val ENTITY_ID = "entityId"

        fun showSubscription(
            context: Context,
            redirectUrl: String,
            selectedSubscriptionId: Long? = null,
            entityId: String = "",
        ) {
            val intent = Intent(context, SubscriptionActivity::class.java).apply {
                putExtra(EXTRA_SELECTED_ID, selectedSubscriptionId)
                putExtra(EXTRA_REDIRECT_URL, redirectUrl)
                putExtra(ENTITY_ID, entityId)
            }
            context.startActivity(intent)
        }
    }

    private var destination by mutableStateOf<SubscriptionDestination>(SubscriptionDestination.SubscriptionsPlan)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        handleIntent(intent)

        setContent {
            ProvideVidzyTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .background(VidzyTheme.colors.surfaceBackground)
                ) {
                    AnimatedContent(
                        targetState = destination,
                        label = "SubscriptionNav"
                    ) { currentDestination ->
                        when (currentDestination) {
                            is SubscriptionDestination.SubscriptionsPlan -> {
                                SubscriptionPlansScreenRoot(
                                    onNavigateBack = { finish() },
                                    onNavigateToSuccess = { receipt ->
                                        destination =
                                            SubscriptionDestination.PaymentSuccess(receipt)
                                    },
                                    onNavigateToError = { plans, bill ->
                                        destination =
                                            SubscriptionDestination.PaymentFailed(plans, bill)
                                    }
                                )
                            }

                            is SubscriptionDestination.PaymentSuccess -> {
                                SuccessPaymentScreenRoot(
                                    receipt = currentDestination.data,
                                    onNavigateBack = { finish() }
                                )
                            }

                            is SubscriptionDestination.PaymentFailed -> {
                                FailedPaymentScreenRoot(
                                    plans = currentDestination.plans,
                                    bill = currentDestination.bill,
                                    onNavigateToSuccess = { receipt ->
                                        destination =
                                            SubscriptionDestination.PaymentSuccess(receipt)
                                    },
                                    onNavigateBack = {
                                        destination =
                                            SubscriptionDestination.SubscriptionsPlan
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.data?.let { uri ->
            val isSuccess = uri.toString()
                .contains("payment/success") || uri.getQueryParameter("isFree") == "true"

            if (isSuccess) {
                val receipt = SubscriptionPaymentReceiptModel(
                    trackingCode = uri.getQueryParameter("trackingId") ?: "",
                    amountPaid = uri.getQueryParameter("price") ?: "",
                    productName = uri.getQueryParameter("name")
                        ?: getString(R.string.subscription_pro_text)
                )
                destination = SubscriptionDestination.PaymentSuccess(receipt)
            } else if (uri.toString().contains("payment/failed")) {
                destination = SubscriptionDestination.PaymentFailed(emptyList(), null)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        releaseService()
    }

    private fun releaseService() {
        connection?.let { unbindService(it) }
        connection = null
    }

    inner class LoginCheckServiceConnection : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, iBinder: IBinder) {
            service = ILoginCheckService.Stub.asInterface(iBinder)
            try {
                isLoggedIn = service?.isLoggedIn
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun onServiceDisconnected(componentName: ComponentName) {
            service = null
        }
    }
}
