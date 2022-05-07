package ir.vidzy.app.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.WalletRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager,
    private val walletRepositoryUseCase: WalletRepositoryUseCase
) : BaseViewModel() {

    private var selectedPlan: SubscriptionModel? = null

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()
    val paymentIsSuccessful: MutableLiveData<Boolean> = MutableLiveData()

    enum class SubscriptionState { SELECT_PLAN, SET_VOUCHER }

    var currentState: MutableLiveData<SubscriptionState> = MutableLiveData()
    var redirectUrl: String? = null
    var initialSelectedSubscription: Long? = null


    private var lastState: SubscriptionState? = null
    var voucher = ""

    var price = 0
    var tax = 0
    var total = 0
    val pricesChanged: MutableLiveData<Boolean> = MutableLiveData()

    init {
        paymentIsSuccessful.value = false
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
                payThePrice(false)
            } else {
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

    fun hasSubscription() : Boolean = subscriptionRepositoryUseCase.hasSubscription()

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
                subscriptionRepositoryUseCase.getAllSubscriptionPlans().also { stopLoading() }) {
                is Result.Success -> {
                    subscriptionPlans.value = response.data.map { it.toPresentation() }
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
            price = (it.price - discount)
            tax = (price * it.taxRate).toInt()
            total = (price + tax)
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
                        messageEvent.value =
                            MessageEvent(textRes = R.string.subscription_voucher_applied)
                    } else {
                        errorEvent.value =
                            (R.string.subscription_voucher_not_active_error).toErrorEvent()
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> errorEvent.value =
                            (R.string.subscription_voucher_not_found_error).toErrorEvent()
                        is Error.AlreadyUsed -> errorEvent.value =
                            (R.string.subscription_voucher_already_used_error).toErrorEvent()
                        else -> handleError(response.error)
                    }
                }
            }
        }
    }

    /**
     * Payment process
     * first check with wallet, if it's not successful then in Bazaar version, send an sms with payment url to the parent
     * and in the other versions open payment url in the browser
     */

    var paidByWallet = false
        private set

    private fun createRedirectUrl(
        secondsLeft: Long,
        isFree: Boolean,
        sendLinkToParent: Boolean
    ): String {
        when {
            paidByWallet -> {
                return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
            }
            sendLinkToParent -> {
                return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
            }
            else -> {
                redirectUrl?.let {
                    return "$it?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
                } ?: kotlin.run {
                    return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet"
                }
            }
        }
    }

    fun payThePrice(sendLikToParent: Boolean) {
        if (isLoading())
            return

        // first request for payment
        paidByWallet = false
        viewModelScope.launch {
            startLoading()
            sendClickOnBuySubscriptionButton()
            when (val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(
                selectedPlan!!.id,
                voucher,
                createRedirectUrl(selectedPlan!!.seconds, selectedPlan!!.isFree(), sendLikToParent),
                sendLikToParent
            )) {
                is Result.Success -> {
                    response.data.apply {
                        when {
                            sendLikToParent -> {
                                stopLoading()
                                paymentIsSuccessful.value = true
                            }
                            isActivated -> {
                                // it is a free plan, so activated
                                sendSuccessfulPayments()
                                paidByWallet = true
                                paymentUrl.value = createRedirectUrl(seconds, true, sendLikToParent)
                                stopLoading()
                            }
                            else -> {
                                // try with wallet
                                payWithWallet(this)
                            }
                        }
                    }
                }
                is Result.Error -> {
                    stopLoading()
                    sendFailedPayments()
                    handleError(response.error)
                }
            }
        }

    }

    private fun payWithWallet(subscriptionRequest: SubscriptionRequest) {
        viewModelScope.launch {
            when (val response = walletRepositoryUseCase.purchaseByWallet(
                invoiceId = subscriptionRequest.invoiceId!!
            ).also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data) {
                        sendSuccessfulPayments()
                        sendClickOnPayByCredit()
                        // paid with wallet
                        paidByWallet = true
                        paymentUrl.value = createRedirectUrl(
                            selectedPlan!!.seconds,
                            isFree = false,
                            sendLinkToParent = false
                        )
                    } else {
                        paymentUrl.value = subscriptionRequest.paymentURL
                    }
                }
                is Result.Error -> {
                    // try direct payment
                    paymentUrl.value = subscriptionRequest.paymentURL
                }
            }
        }
    }

    /**
     * Events
     */

    private fun sendSelectSubscriptionToBuy() {
        eventManager.selectSubscriptionToBuy()
    }

    private fun sendFailedPayments() {
        eventManager.failedPayments()
    }

    private fun sendSuccessfulPayments() {
        eventManager.successfulPayments()
    }

    private fun sendClickOnBuySubscriptionButton() {
        eventManager.clickOnBuySubscriptionButton()
    }

    private fun sendClickOnPayByCredit() {
        eventManager.clickOnPayByCredit()
    }

}