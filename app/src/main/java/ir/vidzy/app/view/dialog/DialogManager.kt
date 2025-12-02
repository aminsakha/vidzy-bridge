package ir.vidzy.app.view.dialog

import android.content.Context
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import ir.vidzy.app.model.PromotionModel
import ir.vidzy.app.model.SubscriptionModel


object DialogManager {


    fun showLoadingDialog(context: Context?): DialogFragment? {
        context?.let {
            val loadingDialog = LoadingDialog()
            showDialogFragment(it, loadingDialog, "LoadingDialogFragment")
            return loadingDialog
        }
        return null
    }

    fun showConfirmationDialog(
        context: Context?,
        message: String,
        @StringRes positiveButtonTextRes: Int? = null,
        @StringRes negativeButtonTextRes: Int? = null,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialog().setValues(
                    message = message,
                    positiveButtonTextRes = positiveButtonTextRes,
                    negativeButtonTextRes = negativeButtonTextRes,
                    onPositive = onPositive,
                    onNegative = onNegative
                ),
                "ConfirmationDialogFragment"
            )
        }
    }

    fun showTryAgainDialog(
        context: Context?, message: String, onTry: () -> Unit, onNegative: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                TryAgainDialog().setValues(message, onTry, onNegative),
                "TryAgainDialogFragment"
            )
        }
    }

    fun showInformationDialog(
        context: Context?,
        message: String,
        @StringRes positiveButtonTextRes: Int? = null,
        onDismiss: (() -> Unit)? = null,
        onPositive: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                InformationDialog().setValues(
                    message = message,
                    positiveButtonTextRes = positiveButtonTextRes,
                    onDismiss = onDismiss,
                    onPositive = onPositive
                ),
                "InformationDialogFragment"
            )
        }
    }

    fun showUpdateAppDialog(
        context: Context?,
        title: String?,
        description: String?,
        features: MutableList<String>,
        onPositive: () -> Unit,
        onDismiss: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                UpdateAppDialog().setValues(title, description, features, onPositive, onDismiss),
                "UpdateAppDialogFragment"
            )
        }
    }

    fun showPromotionDialog(
        context: Context?,
        promotionModel: PromotionModel,
        onOpenLink: (String?) -> Unit,
        onDismiss: () -> Unit,
        onEndPromotionBanner: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                PromotionDialog().setValues(
                    promotionModel,
                    onOpenLink,
                    onDismiss,
                    onEndPromotionBanner
                ),
                "PromotionDialogFragment"
            )
        }
    }

    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        if (!fm.isDestroyed)
            dialog.show(fm, tag)

    }


    fun showEndOrReservationDialog(
        context: Context,
        message: String,
        tittle: String,
        onAction: () -> Unit,
        onClose: () -> Unit
    ) {
        showDialogFragment(
            context,
            ReservationDialog().setValues(
                message, tittle, onAction, onClose
            ), ""
        )
    }

    fun showNeedPremiumDialog(
        context: Context,
        message: String,
        tittle: String,
        onAction: () -> Unit,
        onCancel: () -> Unit,
    ) {
        showDialogFragment(
            context,
            NeedPremiumDialog().setValues(
                message,
                tittle,
                onCancel,
                onAction,
            ), ""
        )
    }


    fun showOfflineDialog(
        context: Context,
        onDownloadsAction: () -> Unit,
        onTryAgainAction: () -> Unit
    ) {
        showDialogFragment(
            context,
            OfflineDialog().setValues(
                onDownloadsAction,
                onTryAgainAction
            ), ""
        )
    }


    fun showVpnDialog(context: Context) {
        showDialogFragment(
            context,
            VpnDialog().setValues(
            ), ""
        )
    }

    fun showPaymentLinkQrCodeDialog(context: Context, url: String, plan: SubscriptionModel) {
        showDialogFragment(
            context,
            PaymentQrCodeDialog().setValues(
                url, plan
            ), ""
        )
    }

    fun showSupportDialog(
        context: Context,
        onAction: () -> Unit,
    ) {
        showDialogFragment(
            context,
            SupportDialog().setValues(
                onAction,
            ), ""
        )
    }

    fun showRateDialog(
        context: Context,
        onGoAction: () -> Unit,
        onRememberMe: () -> Unit,
        onDontShowAction: () -> Unit,
    ) {
        showDialogFragment(
            context,
            RateDialog().setValues(
                onGoAction,
                onRememberMe,
                onDontShowAction
            ), ""
        )
    }

    fun showInvoiceDialog(
        context: Context,
        subscriptionModel: SubscriptionModel,
        onActionClick: () -> Unit,
        onCloseClick: () -> Unit
    ) {
        showDialogFragment(
            context,
            InvoiceDialog().setValues(subscriptionModel, onActionClick, onCloseClick),
            "showInvoiceDialog"
        )
    }

    fun showProfileMoreOptions(
        context: Context,
        onSettingClick: () -> Unit,
        onLogOutClick: () -> Unit,
        onAboutUsClick: () -> Unit,
        onPrivacyClick: () -> Unit,
        onCloseClick: () -> Unit
    ) {
        showDialogFragment(
            context,
            ProfileMoreOptionDialog().setValues(
                onSettingClick,
                onLogOutClick,
                onAboutUsClick,
                onPrivacyClick,
                onCloseClick
            ),
            "showProfileMoreOptions"
        )
    }

    fun showUnFavDialog(
        context: Context,
        imageHash: String?,
        onRemoveClick: () -> Unit
    ) {
        showDialogFragment(
            context,
            UnFavDialog().setValues(imageHash, onRemoveClick),
            "showUnFavDialog"
        )
    }

    fun showLogOutDialog(
        context: Context,
        onActionClick: () -> Unit,
        onRemoveClick: () -> Unit,
    ) {
        showDialogFragment(
            context,
            LogOutDialog().setValues(onActionClick, onRemoveClick),
            "showLogOutDialog"
        )
    }

    fun showHasSubDialog(
        context: Context,
        onDismissClicked: () -> Unit
    ) {
        showDialogFragment(
            context,
            HasSubscriptionDialog().setValues(onDismissClicked),
            "HasSubscriptionDialog"
        )
    }


    fun showMustLoginDialog(
        context: Context,
        onLoginAction: () -> Unit,
        onCloseAction: () -> Unit,
        description: String,
    ) {
        showDialogFragment(
            context,
            NeedLoginDialog().setValues(description, onCloseAction, onLoginAction),
            "NeedLoginDialog"

        )

    }

    fun showEndWatchTimeFreemiumDialog(
        context: Context,
        onBuyingSubscriptionClicked: () -> Unit,
        onCloseClicked: () -> Unit
    ) {
        showDialogFragment(
            context,
            EndWatchTimeFreemiumDialog().setValues(
                onBuyingSubscriptionClicked,
                onCloseClicked
            ), "EndEpisodeOrMovieFreemiumDialog"

        )
    }

    fun showActivatedZypodSubscriptionDialog(
        context: Context,
        onCloseClicked: () -> Unit
    ) {
        showDialogFragment(
            context,
            ActivatedZypodSubscriptionDialog().setValues(
                onCloseClicked
            ), "EndEpisodeOrMovieFreemiumDialog"

        )
    }


    fun showMustLogOutDialog(
        context: Context,
        message: String,
        onLogoutClicked: () -> Unit,
        onDismiss: () -> Unit
    ) {
        showDialogFragment(
            context,
            MustLogOutDialog().setValues(
                message, onLogoutClicked, onDismiss
            ), "MustLogOutDialog"

        )
    }


}