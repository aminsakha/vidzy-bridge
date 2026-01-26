package ir.vidzy.tv.subscription

import android.content.Context
import android.text.TextUtils
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.usecase.subscription.CheckVoucherUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import ir.vidzy.domain.usecase.subscription.GetLastUserActiveSubscriptionUseCase
import ir.vidzy.domain.usecase.subscription.ResetVoucherPrefUseCase
import ir.vidzy.domain.usecase.subscription.ValidateBazaarPaymentUseCase
import ir.vidzy.domain.usecase.subscription.ValidateMyketPaymentUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.FormattedTimeModel
import ir.vidzy.tv.coreUi.model.SubscriptionModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import ir.vidzy.tv.market.BuySubscription
import ir.vidzy.tv.subscription.subscriptionStore.MarketPurchaseState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SubscriptionPlansListViewModel @Inject constructor(
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
    private val validateBazaarPaymentUseCase: ValidateBazaarPaymentUseCase,
    private val checkVoucherUseCase: CheckVoucherUseCase,
    private val validateMyketPaymentUseCase: ValidateMyketPaymentUseCase,
    private val resetVoucherPrefUseCase: ResetVoucherPrefUseCase,
    private val getLastUserActiveSubscriptionUseCase: GetLastUserActiveSubscriptionUseCase,
    private val buySubscription: BuySubscription,
    private val eventManager: EventManager,
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel<SubscriptionPlansListViewModel.State, SubscriptionPlansListViewModel.Event>(State()) {

    data class State(
        val selectedPlan: SubscriptionModel? = null,
        val subscriptionPlansState: UiState<List<Subscription>> = UiState.NotLoaded,
        val subscriptionPlans: ImmutableList<SubscriptionModel> = persistentListOf(),
        val subscriptionPlansAfterVoucher: ImmutableList<SubscriptionModel> = persistentListOf(),
        val paymentUrl: String? = null,
        val subscriptionTimeEnds: Long = 0,
        val redirectUrl: String? = null,
        val remainTimer: FormattedTimeModel? = null,
        val purchasedSubscriptionName: String? = "",
        val voucherIsSet: Boolean = false,
        val entityId: String? = "",
        val voucher: String = "",
        val needObservePlans: Boolean = true,
        val paymentIsSuccessful: Boolean = false,
        val activeSubscriptionState: UiState<PurchasedSubscription> = UiState.NotLoaded,
        val activeSubscriptionRequestState: UiState<SubscriptionRequest> = UiState.NotLoaded,
        val checkVoucherState: UiState<Voucher> = UiState.NotLoaded,
        val validatePaymentState: UiState<Boolean> = UiState.NotLoaded,
        val lastActiveSubscriptionState: UiState<Long> = UiState.NotLoaded
    )

    sealed interface Event {
        data object NotLoggedIn : Event
        data object NavigateToSubscriptionProfile : Event
        data class Toast(val message: KidzyToastModel) : Event
    }
    fun clearPaymentUrl() {
        setState { copy(paymentUrl = null) }
    }

    fun setVoucher(voucher: String) {
        setState {
            copy(
                voucher = voucher
            )
        }
    }

    val BAZAAR_VERSION = "bazaar"
    val MYKET_VERSION = "myket"
    val isIranianMarket =
        BuildConfig.FLAVOR == BAZAAR_VERSION || BuildConfig.FLAVOR == MYKET_VERSION
    val isBazaarVersion = BuildConfig.FLAVOR == "bazaar"
    val isPodBoxVersion = BuildConfig.FLAVOR == "podbox"
    val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
    val isDirectVersion = BuildConfig.FLAVOR == "direct"

    fun onLaunch() {
        getLastActiveSubscriptionOfUserRemainedTime()
        setState { copy(paymentIsSuccessful = false) }
    }

    /**
     * State
     */

    fun setVoucherFlag(isSet: Boolean) {
        setState {
            copy(
                voucherIsSet = isSet
            )
        }
    }


    fun showSetVoucherState(
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ) {
        currentState.selectedPlan?.let {
            sendSelectSubscriptionToBuy()
        } ?: kotlin.run {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.subscription_plan_not_selected_error,
                        state = KidzyToastState.Error
                    )
                )
            )
        }
    }


    /**
     * Timer calculator
     */
    private fun calculateLeagueTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second = TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60

        setState {
            copy(
                remainTimer = FormattedTimeModel(day, hours, minute, second)
            )
        }
    }

    fun decreaseRemainingTimer() {
        val decreasedRemainingTimeSeconds = currentState.remainTimer?.getTimeSec()?.minus(1)
        decreasedRemainingTimeSeconds?.let {
            calculateLeagueTimer(decreasedRemainingTimeSeconds)
        }

    }

    private fun getLastActiveSubscriptionOfUserRemainedTime() {
        loadResult(
            state = currentState.activeSubscriptionState,
            call = { getActiveSubscriptionOfUserInfoUseCase() },
            result = {
                setState { copy(activeSubscriptionState = it) }
                it.onData {
                    sendEvent(Event.NavigateToSubscriptionProfile)
                }
                it.onError {
                    loadSubscriptionsPlans()
                }
            }
        )
    }

    /**
     * Selected plan
     */

    fun selectedPlanName(): String? = currentState.selectedPlan?.name

    fun getSelectedPlan() = currentState.selectedPlan


    fun loadSubscriptionsPlans(needObserve: Boolean = false) {
        setState { copy(needObservePlans = needObserve) }
        loadResult(
            state = currentState.subscriptionPlansState,
            call = { getAllSubscriptionPlansUseCase() },
            result = {
                setState { copy(subscriptionPlansState = it) }
                it.onData { data ->
                    setState {
                        copy(
                            subscriptionPlans = data.map { it.toPresentation() }.toImmutableList()
                        )
                    }
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }

    fun setSelectedPlan(plan: SubscriptionModel?) {
        setState { copy(selectedPlan = plan) }
    }

    fun checkVoucher() {
        sendClickOnVoucherButton()
        if (TextUtils.isEmpty(currentState.voucher)) {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.subscription_voucher_not_set_error,
                        state = KidzyToastState.Error
                    )
                )
            )
            return
        }

        loadResult(
            state = currentState.checkVoucherState,
            call = { checkVoucherUseCase(currentState.voucher) },
            result = {
                setState { copy(checkVoucherState = it) }
                it.onData { data ->
                    if (data.active) {
                        sendCheckVoucherSuccessful()
                        calculatePricesAfterVoucher(
                            data.ignoreSubscriptionPlans,
                            data.discountPercentage.toFloat(),
                            currentState.voucher
                        )
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    textRes = R.string.subscription_voucher_applied,
                                    state = KidzyToastState.Error
                                )
                            )
                        )
                    } else {
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    textRes = R.string.subscription_voucher_not_active_error,
                                    state = KidzyToastState.Error
                                )
                            )
                        )
                    }
                }
                it.onError { e ->
                    sendCheckVoucherFailed()
                    when (e.error) {
                        is Error.NotFound -> sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    textRes = R.string.subscription_voucher_not_found_error,
                                    state = KidzyToastState.Error
                                )
                            )
                        )

                        is Error.AlreadyUsed -> sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    textRes = R.string.subscription_voucher_already_used_error,
                                    state = KidzyToastState.Error
                                )
                            )
                        )

                        is Error.NotLoggedIn, Error.TokenExpired -> sendEvent(Event.NotLoggedIn)
                        else -> handleError(e.error)
                    }
                }
            }
        )
    }

    private fun calculatePricesAfterVoucher(
        ignoreSubscriptionPlans: MutableList<Int>,
        discountPercent: Float,
        voucherHash: String
    ) {
        val subList = currentState.subscriptionPlans.map { it.copy() }

        currentState.subscriptionPlans.let { subscriptionPlans ->
            if (ignoreSubscriptionPlans.isNotEmpty() && ignoreSubscriptionPlans.size < subscriptionPlans.size) {
                setState {
                    copy(
                        subscriptionPlansAfterVoucher = subList.map { item ->
                            var thereIs = false
                            ignoreSubscriptionPlans.forEach { ignoreItem ->
                                if (item.productId.toInt() == ignoreItem) {
                                    thereIs = true
                                }
                            }
                            if (thereIs) {
                                val discountPrice: Int =
                                    (item.price * (discountPercent / 100)).toInt()
                                val price = (item.price - discountPrice)
                                item.beforeDiscountPrice = item.price
                                item.price = price
                                item.voucher = voucherHash
                                item.discountPrice = discountPrice
                            }
                            item.copy()
                        }.toImmutableList()
                    )
                }
            } else {
                if (ignoreSubscriptionPlans.isEmpty())
                    setState {
                        copy(
                            subscriptionPlansAfterVoucher = subList.map { item ->
                                val discountPrice: Int =
                                    (item.price * (discountPercent / 100)).toInt()
                                val price = (item.price - discountPrice)
                                item.beforeDiscountPrice = item.price
                                item.price = price
                                item.voucher = voucherHash
                                item.discountPrice = discountPrice
                                item.copy()
                            }.toImmutableList()
                        )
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
                currentState.redirectUrl?.let {
                    return "$it?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=${currentState.entityId}"
                } ?: kotlin.run {
                    return "${BuildConfig.PAYMENT_REDIRECT_URL}?timeLeft=$secondsLeft&isFree=$isFree&paidByWallet=$paidByWallet&entityId=${currentState.entityId}"
                }
            }
        }
    }

    fun payThePrice(
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
        voucher: String? = ""
    ) {
        paidByWallet = false
        sendClickOnBuySubscriptionButton()
        val voucherCode = voucher ?: ""
        loadResult(
            state = currentState.activeSubscriptionRequestState,
            call = {
                buySubscription.activeSubscriptionPlan(
                    currentState.selectedPlan!!,
                    voucherCode,
                    createRedirectUrl(
                        currentState.selectedPlan!!.seconds,
                        currentState.selectedPlan!!.isFree(),
                        sendLikToParent
                    ),
                    sendLikToParent,
                    productId,
                    context,
                    activityResultRegistry,
                )
            },
            result = {
                setState { copy(activeSubscriptionRequestState = it) }
                it.onData { data ->
                    data.apply {
                        setState {
                            copy(
                                paymentUrl = data.paymentURL
                            )
                        }
                    }
                }
                it.onError { e ->
                    if (!isIranianMarket) {
                        sendFailedPayments()
                    }
                    handleError(e.error)
                }
            }
        )
    }

    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return buySubscription.getMarketPurchaseToken()
    }

    fun getMarketSelectedModel() {
        buySubscription.getSelectedPlan()?.let {
            setState { copy(selectedPlan = it) }
        }
    }

    private fun setMarketModelToNull() {
        buySubscription.setMarketModelToNull()
    }

    fun handleMarketPurchaseVerification(
        context: Context,
        purchaseToken: String
    ) {
        loadResult(
            state = currentState.validatePaymentState,
            call = {
                if (BuildConfig.FLAVOR == BAZAAR_VERSION) {
                    validateBazaarPaymentUseCase(
                        currentState.selectedPlan!!.id,
                        currentState.selectedPlan?.cafeBazarProductId ?: kotlin.run { "" },
                        purchaseToken,
                        calculateRemainedTime(currentState.selectedPlan!!)
                    )
                } else {
                    validateMyketPaymentUseCase(
                        currentState.selectedPlan!!.id,
                        currentState.selectedPlan?.myketProductId ?: kotlin.run { "" },
                        purchaseToken,
                        calculateRemainedTime(currentState.selectedPlan!!)
                    )
                }
            },
            result = {
                setState { copy(validatePaymentState = it) }
                it.onData { data ->
                    setMarketModelToNull()
                    if (data) {
                        sendBuyingSubscriptionIsSuccessful(
                            currentState.selectedPlan?.name,
                            BuildConfig.FLAVOR
                        )
                        buySubscription.consumeProduct(
                            context = context,
                            purchaseToken
                        )
                    } else {
                        buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                        Logger.d("bazaar validation api response is false !")
                    }
                }
                it.onError {
                    sendBuyingSubscriptionIsNotSuccessful(
                        currentState.selectedPlan?.name,
                        BuildConfig.FLAVOR
                    )
                    setMarketModelToNull()
                    buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                    Logger.d("bazaar validation api is not successful  !")
                }
            }
        )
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
        return currentState.selectedPlan?.id.toString()
    }

    fun checkMarketPurchase(context: Context) {
        viewModelScope.launch {
            currentState.subscriptionPlans?.let {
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
        loadResult(
            state = currentState.lastActiveSubscriptionState,
            call = { getLastUserActiveSubscriptionUseCase() },
            result = {
                setState { copy(lastActiveSubscriptionState = it) }
                it.onData { data ->
                    buySubscription.getMarketPurchaseToken().value?.let {
                        if (data > 0) {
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
                it.onError {
                    buySubscription.setCheckMarketPurchase(MarketPurchaseState.VALIDATION_FAILED)
                }
            }
        )
    }

    fun resetVoucherParameters() {
        setState { copy(selectedPlan = null) }
    }

    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            sendEvent(Event.NotLoggedIn)
        else
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        text = error.message,
                        state = KidzyToastState.Error
                    )
                )
            )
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