package ir.kidzyland.story.view.dialog

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import ir.kidzyland.story.model.StoryModel


object DialogManager {

    fun showLoadingDialog(context: Context?): DialogFragment? {
        context?.let {
            val loadingDialog = LoadingDialog()
            showDialogFragment(it, loadingDialog, "LoadingDialogFragment")
            return loadingDialog
        }
        return null
    }

    fun showConfirmationDialogNewDesign(
        context: Context?,
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialogNewDesign().setValues(
                    message,
                    onPositive,
                    onNegative,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "ConfirmationDialogFragment"
            )
        }
    }


    fun showLogOutDialog(
        context: Context?,
        message: String,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                LogOutDialog().setValues(
                    message,
                    onPositive,
                    onDismiss,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "ConfirmationDialogFragment"
            )
        }
    }

    fun showConfirmationDialog(
        context: Context?,
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialog().setValues(
                    message,
                    onPositive,
                    onNegative,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "ConfirmationDialogFragment"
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
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                UpdateAppDialog().setValues(
                    title,
                    description,
                    features,
                    onPositive,
                    onDismiss,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "UpdateAppDialogFragment"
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
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                VPNisOnDialog().setValues(
                    title,
                    description,
                    onPositive,
                    onDismiss,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "VPNisOnDialogFragment",
            )
        }
    }

    fun showCampaignDoubleWarningDialog(
        context: Context?,
        title: String?,
        description: String?,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
    ) {
        context?.let {
            showDialogFragment(
                context,
                CampaignDoubleWarningDialog().setValues(
                    title,
                    description,
                    onDismiss,
                    closeDialogWhenClickOutside
                ),
                "CampaignDoubleWarningDialogFragment",
            )
        }
    }

    fun showCampaignDoneDialog(
        context: Context?,
        title: String?,
        description: String?,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
    ) {
        context?.let {
            showDialogFragment(
                context,
                CampaignDoneDialog().setValues(
                    title,
                    description,
                    onDismiss,
                    closeDialogWhenClickOutside
                ),
                "CampaignDoneDialogFragment",
            )
        }
    }

    fun showEnterAgeDialog(
        context: Context?,
        title: String?,
        hint: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                EnterAgeDialog().setValues(
                    title,
                    hint,
                    onPositive,
                    onDismiss,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "EnterAgeDialogFragment"
            )
        }
    }

    fun showRateStoryDialog(
        context: Context?,
        title: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean
    ) {
        context?.let {
            showDialogFragment(
                context,
                RateStoryDialog().setValues(
                    title,
                    onPositive,
                    onDismiss,
                    closeDialogWhenClickOutside,
                    nightMode
                ),
                "RateStoryDialogFragment"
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

    fun showStoryDetailsDialog(
        context: Context?,
        storyModel: StoryModel,
        isLogin: Boolean,
        isFav: Boolean,
        isDownloaded: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit,
        closeDialogWhenClickOutside: Boolean

    ): StoryDetailsDialog? {
        context?.let {
            val storyDetailsDialog = StoryDetailsDialog()
            showDialogFragment(
                context,
                storyDetailsDialog.setValues(
                    storyModel,
                    isLogin = isLogin,
                    isFav = isFav,
                    isDownloaded = isDownloaded,
                    onFavClick = onFavClick,
                    onShareClick = onShareClick,
                    onPlayClick = onOpenClick,
                    closeDialogWhenClickOutside = closeDialogWhenClickOutside
                ),
                "StoryDetailsDialogFragment"
            )
            return storyDetailsDialog
        }
        return null
    }


    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        dialog.show(fm, tag)
    }

    fun cancelRatingDialog(context: Context) {
        val fm = (context as AppCompatActivity).supportFragmentManager

        val ratingDialog = fm.findFragmentByTag("RateStoryDialogFragment") as? DialogFragment
        if (ratingDialog != null && ratingDialog.isAdded()) {
            ratingDialog.dismiss()
        }
    }
}