package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.market.BuySubscription
import ir.vidzy.app.model.FormattedTimeModel
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.activity.SubscriptionActivity.Companion.isIranianMarket
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import ir.vidzy.domain.usecase.subscription.CheckVoucherUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import ir.vidzy.domain.usecase.subscription.GetLastUserActiveSubscriptionUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.ResetVoucherPrefUseCase
import ir.vidzy.domain.usecase.subscription.SubscriptionStatusIsConfirmUseCase
import ir.vidzy.domain.usecase.subscription.ValidateBazaarPaymentUseCase
import ir.vidzy.domain.usecase.subscription.ValidateMyketPaymentUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val isUserLogInUseCase: IsUserLogInUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val subscriptionStatusIsConfirmUseCase: SubscriptionStatusIsConfirmUseCase,
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
    private val validateBazaarPaymentUseCase: ValidateBazaarPaymentUseCase,
    private val checkVoucherUseCase: CheckVoucherUseCase,
    private val validateMyketPaymentUseCase: ValidateMyketPaymentUseCase,
    private val resetVoucherPrefUseCase: ResetVoucherPrefUseCase,
    private val getLastUserActiveSubscriptionUseCase: GetLastUserActiveSubscriptionUseCase,
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val buySubscription: BuySubscription,
    private val eventManager: EventManager,
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel() {

    enum class PaymentState {
        PAYMENT_SUCCESS, PAYMENT_FAILED
    }

    var currentState: MutableLiveData<PaymentState> = MutableLiveData()
    private var lastStates: MutableList<PaymentState> = mutableListOf()

    var selectedBackgroundColor: Int = 0
    private var selectedPlan: SubscriptionModel? = null
    private var selectedPlanBackground: Int? = null

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val subscriptionPlansAfterVoucher: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()
    val paymentIsSuccessful: MutableLiveData<Boolean> = MutableLiveData()

    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()


    var marketState: MutableLiveData<MarketPurchaseState?> = MutableLiveData()

    var redirectUrl: String? = null
    var initialSelectedSubscription: Long? = null

    var needObservePlans: Boolean = true

    var isPayment: Boolean = false
        private set

    val remainTimer: MutableLiveData<FormattedTimeModel> = MutableLiveData()
    val purchasedSubscriptionName: MutableLiveData<String> = MutableLiveData()


    val voucherIsSet: MutableLiveData<Boolean> = MutableLiveData()


    var entityId: String? = ""

    init {
        paymentIsSuccessful.value = false
        getSubscriptionTimeEnds()
        loadSubscriptionsPlans()
    }

    private fun changeState(newState: PaymentState) {
        currentState.value?.let { lastStates.add(it) }
        currentState.value = newState
    }

    fun showPaymentSuccess() {
        changeState(PaymentState.PAYMENT_SUCCESS)
    }

    fun showPaymentFailed() {
        changeState(PaymentState.PAYMENT_FAILED)
    }

    fun backToTheLastState() {
        try {

            currentState.value = lastStates.last()
            lastStates.removeAt(lastStates.lastIndex)

        } catch (e: Exception) {

        }
    }

    fun setPayment(isPayment: Boolean) {
        this.isPayment = isPayment
    }

    /**
     * State
     */

    fun setVoucherFlag(isSet: Boolean) {
        voucherIsSet.value = isSet
    }


    fun showSetVoucherState(
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ) {
        selectedPlan?.let {
            sendSelectSubscriptionToBuy()
        } ?: kotlin.run {
            errorEvent.value = ErrorEvent(textRes = R.string.subscription_plan_not_selected_error)
        }

    }


    fun hasSubscription(): Boolean = subscriptionStatusIsConfirmUseCase()

    /**
     * Timer calculator
     */
    private fun calculateLeagueTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second = TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        remainTimer.value = FormattedTimeModel(day, hours, minute, second)
    }

    fun decreaseRemainingTimer() {
        val decreasedRemainingTimeSeconds = remainTimer.value?.getTimeSec()?.minus(1)
        decreasedRemainingTimeSeconds?.let {
            calculateLeagueTimer(decreasedRemainingTimeSeconds)
        }

    }

    fun getLastActiveSubscriptionOfUserRemainedTime() {
        viewModelScope.launch {
            when (val result = getActiveSubscriptionOfUserInfoUseCase()) {
                is Result.Success -> {
                    val purchasedSubscription = result.data
                    calculateLeagueTimer(purchasedSubscription.remained / 1000)
                    purchasedSubscriptionName.value = purchasedSubscription.name
                }

                else -> {

                }
            }
        }
    }

    private fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds.value = getSubscriptionTimeEndsUseCase()
    }

    /**
     * Selected plan
     */

    fun isUserLogIn(): Boolean = isUserLogInUseCase()

    fun selectedPlanName(): String? = selectedPlan?.name

    fun getSelectedPlan() = selectedPlan


    fun loadSubscriptionsPlans(needObserve: Boolean = false) {
        needObservePlans = needObserve
        viewModelScope.launch {
            if (needObserve)
                startLoading()

            when (val response =
                getAllSubscriptionPlansUseCase()
                    .also {
                        if (needObserve) {
                            delay(1000)
                            stopLoading()
                        }
                    }) {
                is Result.Success -> {
                    subscriptionPlans.value = response.data.map { it.toPresentation() }
                }

                is Result.Error -> handleError(response.error)
            }
        }
    }

    fun setSelectedPlan(plan: SubscriptionModel?) {
        selectedPlan = plan
    }

    fun checkVoucher(voucherHash: String) {
        sendClickOnVoucherButton()
        if (TextUtils.isEmpty(voucherHash)) {
            errorEvent.value = (R.string.subscription_voucher_not_set_error).toErrorEvent()
            return
        }

        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val response =
                checkVoucherUseCase(voucherHash)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.active) {
                        sendCheckVoucherSuccessful()
                        calculatePricesAfterVoucher(
                            response.data.ignoreSubscriptionPlans,
                            response.data.discountPercentage.toFloat(),
                            voucherHash
                        )
                        messageEvent.value =
                            MessageEvent(textRes = R.string.subscription_voucher_applied)
                    } else {
                        errorEvent.value =
                            (R.string.subscription_voucher_not_active_error).toErrorEvent()
                    }
                }

                is Result.Error -> {
                    sendCheckVoucherFailed()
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

    private fun calculatePricesAfterVoucher(
        ignoreSubscriptionPlans: MutableList<Int>,
        discountPercent: Float,
        voucherHash: String
    ) {
        val subList = subscriptionPlans.value?.map { it.copy() }

        subscriptionPlans.value?.let { subscriptionPlans ->
            if (ignoreSubscriptionPlans.isNotEmpty() && ignoreSubscriptionPlans.size < subscriptionPlans.size) {
                subscriptionPlansAfterVoucher.value = subList?.map { item ->
                    var thereIs = false
                    ignoreSubscriptionPlans.forEach { ignoreItem ->
                        if (item.productId.toInt() == ignoreItem) {
                            thereIs = true
                        }
                    }
                    if (thereIs) {
                        val discountPrice: Int = (item.price * (discountPercent / 100)).toInt()
                        val price = (item.price - discountPrice)
                        item.beforeDiscountPrice = item.price
                        item.price = price
                        item.voucher = voucherHash
                        item.discountPrice = discountPrice
                    }
                    item.copy()
                }
            } else {
                if (ignoreSubscriptionPlans.isEmpty())
                    subscriptionPlansAfterVoucher.value = subList?.map { item ->
                        val discountPrice: Int = (item.price * (discountPercent / 100)).toInt()
                        val price = (item.price - discountPrice)
                        item.beforeDiscountPrice = item.price
                        item.price = price
                        item.voucher = voucherHash
                        item.discountPrice = discountPrice
                        item.copy()
                    }
            }
        }

        setVoucherFlag(true)
    }

    fun getAllowedEpisodeNumber() = videoRepositoryUseCase.getAllowedEpisodeNumber()

    fun getAllowedWatchTimeFilm() = videoRepositoryUseCase.getAllowedWatchTimeFilm()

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
        sendLinkToParent: Boolean,
        name: String,
        price: String,
        trackingId: String?
    ): String {
        when {
            paidByWallet -> {
                return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&name=$name&price=$price&trackingId=$trackingId"
            }

            sendLinkToParent -> {
                return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&name=$name&price=$price&trackingId=$trackingId"
            }

            else -> {
                redirectUrl?.let {
                    return "$it?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=$entityId&name=$name&price=$price&trackingId=$trackingId"
                } ?: kotlin.run {
                    return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=$entityId&name=$name&price=$price&trackingId=$trackingId"
                }
            }
        }
    }

    fun payThePrice(
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ) {
        if (isLoading())
            return

        // first request for payment
        paidByWallet = false
        viewModelScope.launch {
            startLoading()
            sendClickOnBuySubscriptionButton()
            val voucherCode = getSelectedPlan()?.voucher ?: kotlin.run {
                ""
            }
            val productPrice =
                if (selectedPlan!!.discountPrice == 0) selectedPlan!!.price else selectedPlan!!.discountPrice
            when (val response = buySubscription.activeSubscriptionPlan(
                selectedPlan!!,
                voucherCode,
                createRedirectUrl(
                    selectedPlan!!.seconds,
                    selectedPlan!!.isFree(),
                    sendLikToParent,
                    selectedPlan!!.name,
                    productPrice.toString(),
                    selectedPlan!!.productId.toString()
                ),
                sendLikToParent,
                productId,
                context,
                activityResultRegistry,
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
                                paymentUrl.value =
                                    createRedirectUrl(
                                        seconds,
                                        true,
                                        sendLikToParent,
                                        plan.name,
                                        productPrice.toString(),
                                        selectedPlan!!.productId.toString()
                                    )
                                stopLoading()
                            }

                            else -> {
                                paymentUrl.value = this.paymentURL
                                stopLoading()
                            }
                        }
                    }
                }

                is Result.Error -> {
                    stopLoading()
                    if (!isIranianMarket) {
                        sendFailedPayments()
                        handleError(response.error)
                    }
                }
            }
        }

    }

    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return buySubscription.getMarketPurchaseToken()
    }

    fun getMarketSelectedModel() {
        buySubscription.getSelectedPlan()?.let {
            selectedPlan = it
        }
    }

    private fun setMarketModelToNull() {
        buySubscription.setMarketModelToNull()
    }

    fun handleMarketPurchaseVerification(
        context: Context,
        purchaseToken: String
    ) {
        startLoading()


        viewModelScope.launch {
            when (val result =
                if (BuildConfig.FLAVOR == SubscriptionActivity.BAZAAR_VERSION) {
                    validateBazaarPaymentUseCase(
                        selectedPlan!!.id,
                        selectedPlan?.cafeBazarProductId ?: kotlin.run { "" },
                        purchaseToken,
                        calculateRemainedTime(selectedPlan!!)
                    )
                } else {
                    validateMyketPaymentUseCase(
                        selectedPlan!!.id,
                        selectedPlan?.myketProductId ?: kotlin.run { "" },
                        purchaseToken,
                        calculateRemainedTime(selectedPlan!!)
                    )
                }
            ) {
                is Result.Success -> {
                    setMarketModelToNull()
                    if (result.data) {
                        sendBuyingSubscriptionIsSuccessful(selectedPlan?.name, BuildConfig.FLAVOR)
                        buySubscription.consumeProduct(
                            context = context,
                            purchaseToken
                        )
                    } else {
                        buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                        Logger.d("bazaar validation api response is false !")
                    }
                }

                else -> {
                    sendBuyingSubscriptionIsNotSuccessful(selectedPlan?.name, BuildConfig.FLAVOR)
                    stopLoading()
                    setMarketModelToNull()
                    buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                    Logger.d("bazaar validation api is not successful  !")
                }

            }
        }
    }

    fun getPurchaseErrorMassage(): MutableLiveData<String?> {
        return buySubscription.getPurchaseErrorMassage()
    }

    private fun calculateRemainedTime(selectedPlan: SubscriptionModel): Long {
        val periodType: SubscriptionDuration = selectedPlan.periodType
        val periodCount: Int = selectedPlan.periodCount

        val weight: Long = when (periodType) {
            SubscriptionDuration.DAILY -> {
                24 * 60 * 60 * 1000L
            }

            SubscriptionDuration.MONTHLY -> {
                30 * 24 * 60 * 60 * 1000L
            }

            SubscriptionDuration.YEARLY -> {
                12 * 30 * 24 * 60 * 60 * 1000L
            }
        }

        return periodCount * weight

    }


    fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?> {
        return buySubscription.getCheckMarketPurchaseState()
    }

    fun getProductId(): String? {
        return selectedPlan?.id.toString()
    }

    fun checkMarketPurchase(context: Context) {
        viewModelScope.launch {
            subscriptionPlans.value?.let {
                if (it.isNotEmpty())
                    buySubscription.checkMarketPurchase(context, it)
            }
        }
    }

    fun resetVoucherPref() {
        val resetVoucherState: Boolean =
            buySubscription.getCheckMarketPurchaseState().value?.let { state ->
                state == MarketPurchaseState.CONSUMED
            } ?: kotlin.run {
                true
            }

        if (resetVoucherState) {
            resetVoucherPrefUseCase()
        }
    }

    fun checkTryAgainForValidation(context: Context) {

        startLoading()

        viewModelScope.launch {
            when (val result = getLastUserActiveSubscriptionUseCase()) {
                is Result.Success -> {
                    buySubscription.getMarketPurchaseToken().value?.let {
                        if (result.data > 0) {
                            buySubscription.consumeProduct(
                                context,
                                purchaseBazaarToken = it
                            )
                        } else {
                            handleMarketPurchaseVerification(context, it)
                        }
                    } ?: kotlin.run {
                        buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                    }
                }

                is Result.Error -> {
                    buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                }
            }
        }
    }

    fun resetVoucherParameters() {
        selectedPlan = null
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

    fun sendClickOnSeeSubscriptionsList() {
        eventManager.clickOnSeeSubscriptionsList()
    }

    fun sendClickOnSubscriptionPlan(name: String) {
        eventManager.clickOnSubscriptionPlan(name)
    }

    private fun sendClickOnVoucherButton() {
        eventManager.clickOnVoucherButton()
    }

    private fun sendCheckVoucherSuccessful() {
        eventManager.checkVoucherSuccessful()
    }

    private fun sendCheckVoucherFailed() {
        eventManager.checkVoucherFailed()
    }

    private fun sendBuyingSubscriptionIsSuccessful(name: String?, flavor: String) {
        eventManager.buyingSubscriptionIsSuccessful(name, flavor)
    }

    private fun sendBuyingSubscriptionIsNotSuccessful(name: String?, flavor: String) {
        eventManager.buyingSubscriptionIsNotSuccessful(name, flavor)
    }

    override fun onCleared() {
        buySubscription.dispose()
        super.onCleared()
    }

}
