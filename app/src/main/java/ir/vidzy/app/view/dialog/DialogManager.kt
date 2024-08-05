package ir.vidzy.app.view.dialog

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import ir.vidzy.app.model.PromotionModel
import ir.vidzy.app.viewmodel.SingleVideoViewModel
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
        context: Context?, message: String, onPositive: () -> Unit, onNegative: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialog().setValues(message, onPositive, onNegative),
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
        context: Context?, message: String, onPositive: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                InformationDialog().setValues(message, onPositive),
                "InformationDialogFragment"
            )
        }
    }

    fun showAvatarsDialog(
        context: Context?,
        currentAvatar: String? = null,
        onNewAvatar: (String?) -> Unit
    ): DialogFragment? {
        context?.let {
            val dialog =
                AvatarsDialog().setValues(currentAvatar, onNewAvatar)
            showDialogFragment(
                context,
                dialog,
                "EditProfileDialogFragment"
            )
            return dialog
        }

        return null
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
        onDismiss: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                PromotionDialog().setValues(promotionModel, onOpenLink, onDismiss),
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

    fun showFactorDialog(
        context: Context,
        subscriptionModel: SubscriptionModel,
        onActionClick: () -> Unit,
        onCloseClick: () -> Unit
    ) {
        showDialogFragment(
            context,
            FactorDialog().setValues(subscriptionModel, onActionClick, onCloseClick),
            "showFactorDialog"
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



    fun showMustLoginDialog(
        context: Context,
        onLoginAction: () -> Unit,
        onCloseAction: () -> Unit
    ) {
        showDialogFragment(
            context,
            NeedLoginDialog().setValues("", "", onCloseAction, onLoginAction), ""

        )

    }

    fun showEndEpisodeOrMovieFreemiumDialog(
        context: Context,
        finishedFreemiumStatus: SingleVideoViewModel.FinishedFreemiumState,
        onActionClicked: () -> Unit,
        onBuyingSubscriptionClicked: () -> Unit,
        onCloseClicked: () -> Unit
    ) {
        showDialogFragment(
            context,
            EndEpisodeOrMovieFreemiumDialog().setValues(
                finishedFreemiumStatus,
                onActionClicked,
                onBuyingSubscriptionClicked,
                onCloseClicked
            ), "EndEpisodeOrMovieFreemiumDialog"

        )
    }


}