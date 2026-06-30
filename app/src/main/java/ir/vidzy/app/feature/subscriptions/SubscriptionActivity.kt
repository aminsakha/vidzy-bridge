package ir.vidzy.app.feature.subscriptions

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.databinding.ActivitySubscriptionBinding
import ir.vidzy.app.feature.subscriptions.common.SubscriptionDestination
import ir.vidzy.app.feature.subscriptions.subscriptionbill.SubscriptionBillViewModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.SubscriptionPlansViewModel
import ir.vidzy.app.feature.subscriptions.successpayment.SuccessPaymentScreenRoot
import ir.vidzy.app.feature.subscriptions.successpayment.SuccessPaymentViewModel
import ir.vidzy.app.util.extension.isPackageInstalled
import ir.vidzy.app.view.activity.BaseActivity
import ir.vidzy.app.viewmodel.SubscriptionViewModel

@AndroidEntryPoint
class SubscriptionActivity : BaseActivity() {

  private val viewModel: SubscriptionViewModel by viewModels()

  var service: ILoginCheckService? = null
  var connection: LoginCheckServiceConnection? = null
  var isLoggedIn: Boolean? = null

  private lateinit var binding: ActivitySubscriptionBinding

  companion object {
    private const val EXTRA_REDIRECT_URL = "redirect_url_extra"
    private const val EXTRA_SELECTED_ID = "selected_id_extra"
    private const val PAYMENT_SUCCESS_EXTRA = "payment_success_extra"
    private const val PAYMENT_DATA_EXTRA = "payment_data_extra"
    private const val PAYMENT_FAILED_EXTRA = "payment_failed_extra"
    private const val ENTITY_ID = "entityId"
    const val PLAYSTORE_VERSION = "playstore"
    const val BAZAAR_VERSION = "bazaar"
    const val MYKET_VERSION = "myket"
    const val TV_VERSION = "tv"

    val isIranianMarket: Boolean
      get() = BuildConfig.FLAVOR == BAZAAR_VERSION || BuildConfig.FLAVOR == MYKET_VERSION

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


    private val subsPlansViewModel: SubscriptionPlansViewModel by viewModels()
    private val subsBillViewModel: SubscriptionBillViewModel by viewModels()
    private val subsSuccessPaymentViewModel: SuccessPaymentViewModel by viewModels()

    private var destination: SubscriptionDestination by mutableStateOf(SubscriptionDestination.SubscriptionsPlan)

    override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivitySubscriptionBinding.inflate(layoutInflater)
    setContentView(binding.root)
    handleEdgeToEdge(binding.root)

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
                              SuccessPaymentScreenRoot(
                                  vm = subsSuccessPaymentViewModel,
                                  onNavigateBack = { finish() }
                              )
//                              SubscriptionPlansScreenRoot(
//                                  vm = subsPlansViewModel,
//                                  billVm = subsBillViewModel,
//                                  onNavigateBack = { finish() },
//                                  onNavigateToSuccess = {
//                                      destination = SubscriptionDestination.PaymentSuccess
//                                  }
//                              )
                          }

                          is SubscriptionDestination.PaymentSuccess -> {
                              SuccessPaymentScreenRoot(
                                  vm = subsSuccessPaymentViewModel,
                                  onNavigateBack = { finish() }
                              )
                          }
                      }
                  }
              }
          }
      }
  }

  override fun onPause() {
    super.onPause()
    releaseService()
  }

  private fun handleTelevisionPayment(url: String) {
      // Logic moved or simplified
  }

  private fun initMarketFlowBasedOnSubscriptionPlans() {
    when (BuildConfig.FLAVOR) {
      BAZAAR_VERSION -> handleBazaarFlow()
      MYKET_VERSION -> handleMyketFlow()
    }
  }

  private fun handleBazaarFlow() {
    if (isPackageInstalled(BuildConfig.BAZAAR_PACKAGE)) {
      initService()
    }
  }

  private fun handleMyketFlow() {
      // ViewModel handles setup
  }

  private fun initService() {
    if (connection == null) {
      connection = LoginCheckServiceConnection()
        val intent = Intent("com.farsitel.bazaar.service.LoginCheckService.BIND").apply {
            setPackage("com.farsitel.bazaar")
        }
      bindService(intent, connection!!, BIND_AUTO_CREATE)
    }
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
