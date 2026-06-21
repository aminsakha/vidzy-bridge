package ir.kidzyland.story.view.dialog

import android.content.Context
import androidx.annotation.StringRes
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

    fun showLogOutDialog(
        context: Context?,
        message: String,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
    ) {
        context?.let {
            showDialogFragment(
                context,
                LogOutDialog()
                    .setValues(
                        message,
                        onPositive,
                        onDismiss,
                        closeDialogWhenClickOutside,
                        nightMode,
                    ),
                "ConfirmationDialogFragment",
            )
        }
    }

    fun showConfirmationDialog(
        context: Context?,
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
        @StringRes titleRes: Int? = null,
        @StringRes positiveButtonTextRes: Int? = null,
        @StringRes negativeButtonTextRes: Int? = null,
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialogNewDesign()
                    .setValues(
                        titleRes = titleRes,
                        message = message,
                        positiveButtonTextRes = positiveButtonTextRes,
                        negativeButtonTextRes = negativeButtonTextRes,
                        onPositive = onPositive,
                        onNegative = onNegative,
                        closeDialogWhenClickOutside = closeDialogWhenClickOutside,
                        nightMode = nightMode,
                    ),
                "ConfirmationDialogFragment",
            )
        }
    }

    fun showUpdateAppDialog(
        context: Context?,
        title: String?,
        description: String?,
        features: MutableList<String>,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
    ) {
        context?.let {
            showDialogFragment(
                context,
                UpdateAppDialog()
                    .setValues(
                        title,
                        description,
                        features,
                        onPositive,
                        onDismiss,
                        closeDialogWhenClickOutside,
                        nightMode,
                    ),
                "UpdateAppDialogFragment",
            )
        }
    }

    fun showVPNisOnDialog(
        context: Context?,
        title: String?,
        description: String?,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
    ) {
        context?.let {
            showDialogFragment(
                context,
                VPNisOnDialog()
                    .setValues(
                        title,
                        description,
                        onPositive,
                        onDismiss,
                        closeDialogWhenClickOutside,
                        nightMode,
                    ),
                "VPNisOnDialogFragment",
            )
        }
    }

    fun showRateStoryDialog(
        context: Context?,
        title: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
    ) {
        context?.let {
            if (isRateStoryDialogShowing(context)) {
                return
            }
            showDialogFragment(
                context,
                RateStoryDialog()
                    .setValues(
                        title,
                        onPositive,
                        onDismiss,
                        closeDialogWhenClickOutside,
                        nightMode,
                    ),
                "RateStoryDialogFragment",
            )
        }
    }

    fun isRateStoryDialogShowing(context: Context?): Boolean {
        val fm: FragmentManager? = (context as? AppCompatActivity)?.supportFragmentManager
        val findFragmentByTag = fm?.findFragmentByTag("RateStoryDialogFragment")
        return findFragmentByTag != null
    }

    fun showInformationDialog(
        context: Context?,
        @StringRes titleRes: Int? = null,
        message: String,
        @StringRes positiveButtonTextRes: Int? = null,
        onDismiss: (() -> Unit)? = null,
        onPositive: () -> Unit,
    ) {
        context?.let {
            showDialogFragment(
                context,
                InformationDialog()
                    .setValues(
                        titleRes = titleRes,
                        message = message,
                        positiveButtonTextRes = positiveButtonTextRes,
                        onDismiss = onDismiss,
                        onPositive = onPositive,
                    ),
                "InformationDialogFragment",
            )
        }
    }

    fun showParandeMessageDialog(
        context: Context?,
        title: String,
        message: String,
        positiveButtonText: String,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
        onPositive: () -> Unit,
    ) {
        context?.let {
            showDialogFragment(
                context,
                ParandeMessageDialog()
                    .setValues(
                        title = title,
                        message = message,
                        positiveButtonText = positiveButtonText,
                        closeDialogWhenClickOutside = closeDialogWhenClickOutside,
                        nightMode = nightMode,
                        onPositive = onPositive,
                    ),
                "ParandeMessageDialogFragment",
            )
        }
    }

    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        dialog.show(fm, tag)
    }
}
