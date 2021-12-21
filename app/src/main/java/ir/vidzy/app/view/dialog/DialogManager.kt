package ir.vidzy.app.view.dialog

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager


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

    fun showBuySubscriptionDialog(
        context: Context?,
        goForPayment: (String) -> Unit,
        subscriptionActivated: () -> Unit,
        onDismiss: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                SubscriptionsDialog().setValues(goForPayment, subscriptionActivated, onDismiss),
                "SubscriptionsDialogFragment"
            )
        }
    }

    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        dialog.show(fm, tag)

    }


}