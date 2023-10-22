package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.market.BuySubscription
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val buySubscription: BuySubscription,
    private val eventManager: EventManager,
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel() {

    var selectedBackgroundColor: Int = 0
    private var selectedPlan: SubscriptionModel? = null
    private var selectedPlanBackground: Int? = null

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val subscriptionPlansAfterVoucher: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()
    val paymentIsSuccessful: MutableLiveData<Boolean> = MutableLiveData()

    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()


    enum class SubscriptionState { PREMIUM_SERVICES, SELECT_PLAN, SET_VOUCHER }

    var marketState: MutableLiveData<MarketPurchaseState?> = MutableLiveData()

    var currentState: MutableLiveData<SubscriptionState> = MutableLiveData()
    var redirectUrl: String? = null
    var initialSelectedSubscription: Long? = null

    var needObservePlans: Boolean = true


    private var lastState: SubscriptionState? = null
    var voucher = ""
    var discountPrice = 0
    var discountPercent = 0F

    var price = 0
    var tax = 0
    var total = 0
    val voucherIsSet: MutableLiveData<Boolean> = MutableLiveData()


    var entityId: String? = ""

    init {
        paymentIsSuccessful.value = false
        showPremiumServicesState()
        getSubscriptionTimeEnds()
    }

    /**
     * State
     */

    fun setVoucherFlag(isSet: Boolean) {
        voucherIsSet.value = isSet
    }

    fun isSelectPlanState(): Boolean = currentState.value == SubscriptionState.SELECT_PLAN

    fun isPremiumServicesState(): Boolean = currentState.value == SubscriptionState.PREMIUM_SERVICES

    fun showSelectPlanState() {
        changeState(SubscriptionState.SELECT_PLAN)
    }

    private fun showPremiumServicesState() {
        changeState(SubscriptionState.PREMIUM_SERVICES)
    }

    fun isSetVoucherState(): Boolean = currentState.value == SubscriptionState.SET_VOUCHER

    fun showSetVoucherState(
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ) {
        selectedPlan?.let {
            sendSelectSubscriptionToBuy()
            if (it.isFree()) {
                payThePrice(false, productId, context, activityResultRegistry)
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
            if (it == SubscriptionState.SELECT_PLAN)
                lastState = SubscriptionState.PREMIUM_SERVICES
        }
    }

    fun hasSubscription(): Boolean = subscriptionRepositoryUseCase.hasSubscription()

    private fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds.value = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()
    }

    /**
     * Selected plan
     */

    fun isUserLogIn(): Boolean = subscriptionRepositoryUseCase.isUserLogIn()

    fun selectedPlanName(): String? = selectedPlan?.name

    fun getSelectedPlan() = selectedPlan


    fun loadSubscriptionsPlans(needObserve: Boolean) {
        /*if (isLoading())
            return*/
        needObservePlans = needObserve
        viewModelScope.launch {
            startLoading()
            when (val response =
                subscriptionRepositoryUseCase.getAllSubscriptionPlans()
                    .also {
                        if (needObserve) {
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

    fun setSelectedPlan(planId: Long?) {
        discountPrice = 0
        selectedPlan = findPrimaryPlan(planId)
        calculatePrices(discountPercent)
    }

    private fun findPrimaryPlan(planId: Long?): SubscriptionModel? {
        subscriptionPlans.value?.forEach {
            if (it.id == planId)
                return it
        }
        return null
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
                subscriptionRepositoryUseCase.checkVoucher(voucherHash)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.active) {
                        sendCheckVoucherSuccessful()
                        voucher = voucherHash
                        discountPercent = response.data.discountPercentage.toFloat()
                        calculatePricesAfterVoucher(
                            response.data.ignoreSubscriptionPlans,
                            response.data.discountPercentage.toFloat()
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

    private fun calculatePrices(discountPercent: Float = 0F) {
        selectedPlan?.let {
            val discount: Int = (it.price * (discountPercent / 100)).toInt()
            discountPrice = discount
            price = (it.price - discount)
            tax = (price * it.taxRate).toInt()
            total = (price + tax)
        }
    }

    private fun calculatePricesAfterVoucher(
        ignoreSubscriptionPlans: MutableList<Int>,
        discountPercent: Float
    ) {
        val subList = subscriptionPlans.value?.map { it.copy() }

        subscriptionPlans.value?.let { subscriptionPlans ->
            if (ignoreSubscriptionPlans.size < subscriptionPlans.size) {
                subscriptionPlansAfterVoucher.value = subList?.map { item ->
                    var thereIs = false
                    ignoreSubscriptionPlans.forEach { ignoreItem ->
                        if (item.productId.toInt() == ignoreItem) {
                            thereIs = true
                        }
                    }
                    if (thereIs) {
                        val discount: Int = (item.price * (discountPercent / 100)).toInt()
                        val price = (item.price - discount)
                        item.beforeDiscountPrice = item.price
                        item.price = price
                    }
                    item.copy()
                }
            } else {
                if (ignoreSubscriptionPlans.isEmpty())
                    subscriptionPlansAfterVoucher.value = subList?.map { item ->
                        val discount: Int = (item.price * (discountPercent / 100)).toInt()
                        val price = (item.price - discount)
                        item.beforeDiscountPrice = item.price
                        item.price = price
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
                    return "$it?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=$entityId"
                } ?: kotlin.run {
                    return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=$entityId"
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
            when (val response = buySubscription.activeSubscriptionPlan(
                selectedPlan!!,
                voucher,
                createRedirectUrl(selectedPlan!!.seconds, selectedPlan!!.isFree(), sendLikToParent),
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
                                    createRedirectUrl(seconds, true, sendLikToParent)
                                stopLoading()
                            }

                            else -> {
                                paymentUrl.value = this.paymentURL
                            }
                        }
                    }
                }

                is Result.Error -> {
                    stopLoading()
                    if (BuildConfig.FLAVOR == SubscriptionActivity.PLAYSTORE_VERSION) {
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
                    subscriptionRepositoryUseCase.validateBazarPaymentAndActivatePodSubscription(
                        selectedPlan!!.id,
                        selectedPlan!!.cafeBazarProductId,
                        purchaseToken,
                        calculateRemainedTime(selectedPlan!!)
                    )
                } else {
                    subscriptionRepositoryUseCase.validateMyketPaymentAndActivatePodSubscription(
                        selectedPlan!!.id,
                        selectedPlan!!.myketProductId,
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
        val periodType: PeriodType = selectedPlan.periodType
        val periodCount: Int = selectedPlan.periodCount

        val weight: Long = when (periodType) {
            PeriodType.DAILY -> {
                24 * 60 * 60 * 1000L
            }

            PeriodType.MONTHLY -> {
                30 * 24 * 60 * 60 * 1000L
            }

            PeriodType.YEARLY -> {
                12 * 30 * 24 * 60 * 60 * 1000L
            }
        }

        return periodCount * weight

    }


    fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?> {
        return buySubscription.getCheckMarketPurchaseState()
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
            subscriptionRepositoryUseCase.resetVoucherPref()
        }
    }

    fun checkTryAgainForValidation(context: Context) {

        startLoading()

        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.getLastActiveSubscriptionOfUser()) {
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
        voucher = ""
        discountPrice = 0
        discountPercent = 0F
        selectedPlan = null
    }


}