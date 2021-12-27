package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.WalletRepositoryUseCase
import kotlinx.coroutines.launch

class SubscriptionViewModel @ViewModelInject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent,
    private val walletRepositoryUseCase: WalletRepositoryUseCase
) : BaseViewModel() {

    private var selectedPlan: SubscriptionModel? = null

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()
    val paymentIsSuccessful: MutableLiveData<Boolean> = MutableLiveData()
    var walletCredit: Int = 0


    enum class SubscriptionState { SELECT_PLAN, SET_VOUCHER }

    var currentState: MutableLiveData<SubscriptionState> = MutableLiveData()

    var redirectUrl: String? = null


    private var lastState: SubscriptionState? = null
    var voucher = ""

    var price = "0"
    var tax = "0"
    var total = "0"
    val pricesChanged: MutableLiveData<Boolean> = MutableLiveData()
    var isFree: Boolean = false
    var paidByWallet: Boolean = false

    init {
        paymentIsSuccessful.value = false
        getCredit()
        showSelectPlanState()
        loadSubscriptionsPlans()
    }

    /**
     * State
     */

    fun isSelectPlanState(): Boolean = currentState.value == SubscriptionState.SELECT_PLAN

    private fun showSelectPlanState() {
        changeState(SubscriptionState.SELECT_PLAN)
    }

    fun isSetVoucherState(): Boolean = currentState.value == SubscriptionState.SET_VOUCHER

    fun showSetVoucherState() {
        selectedPlan?.let {
            sendSelectSubscriptionToBuy()
            if (it.isFree()) {
                isFree = true
                requestForPaymentUrl()
            } else {
                isFree = false
                changeState(SubscriptionState.SET_VOUCHER)
            }
        } ?: kotlin.run {
            errorEvent.value = ErrorEvent(textRes = R.string.subscription_plan_not_selected_error)
        }

    }

    private fun changeState(newState: SubscriptionState) {
        lastState = currentState.value
        currentState.value = newState
    }

    fun backToTheLastState() {
        lastState?.let {
            currentState.value = it
        }
    }

    /**
     * Selected plan
     */

    fun selectedPlanName(): String? = selectedPlan?.name


    private fun loadSubscriptionsPlans() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()

            when (val response =
                subscriptionRepositoryUseCase.getAllSubscriptionPlans()) {
                is Result.Success -> {
                    subscriptionPlans.value = response.data.map { it.toPresentation() }
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }


    fun getCredit() {
        viewModelScope.launch {
            when (val response =
                walletRepositoryUseCase.updateWallet().also { stopLoading() }) {
                is Result.Success -> {
                    walletCredit = response.data
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    fun setSelectedPlan(plan: SubscriptionModel) {
        voucher = ""
        selectedPlan = plan
        calculatePrices()
    }

    private fun calculatePrices(discountPercent: Float = 0F) {
        selectedPlan?.let {
            val discount: Int = (it.price * (discountPercent / 100)).toInt()
            val priceAfterDiscount = (it.price - discount)
            price = priceAfterDiscount.toString()
            val taxRate = (priceAfterDiscount * it.taxRate).toInt()
            tax = taxRate.toString()
            total = (priceAfterDiscount + taxRate).toString()
            pricesChanged.value = true
        }
    }

    fun checkVoucher(voucherHash: String) {
        if (TextUtils.isEmpty(voucherHash)) {
            errorEvent.value = (R.string.subscription_voucher_not_set_error).toErrorEvent()
            return
        }

        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val response =
                subscriptionRepositoryUseCase.checkVoucher(voucherHash).also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.active) {
                        voucher = voucherHash
                        calculatePrices(response.data.discountPercentage.toFloat())
                        messageEvent.value = MessageEvent(textRes = R.string.subscription_voucher_applied)
                    } else {
                        errorEvent.value =
                            (R.string.subscription_voucher_not_active_error).toErrorEvent()
                    }
                }
                is Result.Error -> {
                    if (response.error is Error.NotFound) {
                        errorEvent.value =
                            (R.string.subscription_voucher_not_found_error).toErrorEvent()
                    } else {
                        handleError(response.error)
                    }
                }
            }
        }
    }

    private fun createRedirectUrl(secondsLeft: Long): String {
        if (paidByWallet) {
            return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
        } else
            redirectUrl?.let {
                return "$it?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
            } ?: kotlin.run {
                return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
            }
    }


    fun requestForPaymentUrl() {
        if (isLoading())
            return

        paidByWallet = false
        viewModelScope.launch {
            startLoading()
            sendClickOnBuySubscriptionButton()
            when (val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(
                selectedPlan!!.id,
                voucher,
                createRedirectUrl(selectedPlan!!.seconds)
            ).also { stopLoading() }) {
                is Result.Success -> {
                    sendSuccessfulPayments()
                    response.data.apply {
                        if (isActivated) {
                            paymentUrl.value = createRedirectUrl(seconds)
                        } else {
                            paymentUrl.value = response.data.paymentURL
                        }
                    }
                }
                is Result.Error -> {
                    sendFailedPayments()
                    handleError(response.error)
                }
            }
        }
    }

    private fun sendSelectSubscriptionToBuy() {
        firebaseEvent.selectSubscriptionToBuy()
        metricsEvent.selectSubscriptionToBuy()
    }

    private fun sendFailedPayments() {
        firebaseEvent.failedPayments()
        metricsEvent.failedPayments()
    }

    private fun sendSuccessfulPayments() {
        firebaseEvent.successfulPayments()
        metricsEvent.successfulPayments()
    }

    private fun sendClickOnBuySubscriptionButton() {
        firebaseEvent.clickOnBuySubscriptionButton()
        metricsEvent.clickOnBuySubscriptionButton()
    }

    private fun sendClickOnPayByCredit() {
        firebaseEvent.clickOnPayByCredit()
        metricsEvent.clickOnPayByCredit()
    }


    fun payInvoiceByWallet() {
        if (isLoading())
            return

        paidByWallet = true
        viewModelScope.launch {
            startLoading()
            sendClickOnPayByCredit()
            when (val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(
                selectedPlan!!.id,
                voucher,
                createRedirectUrl(selectedPlan!!.seconds)
            )) {
                is Result.Success -> {
                    payInvoiceByCreditWithWallet(response.data)
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    private fun payInvoiceByCreditWithWallet(subscriptionRequest: SubscriptionRequest) {
        viewModelScope.launch {
            when (val response = walletRepositoryUseCase.purchaseByWallet(
                invoiceId = subscriptionRequest.invoiceId
            ).also { stopLoading() }) {
                is Result.Success -> {
                    sendSuccessfulPayments()
                    paymentIsSuccessful.value = response.data
                    paymentUrl.value = createRedirectUrl(selectedPlan!!.seconds)
                }
                is Result.Error -> {
                    sendFailedPayments()
                    handleError(response.error)
                }
            }
        }
    }


}