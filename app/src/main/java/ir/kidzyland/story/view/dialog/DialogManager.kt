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
        context: Context?, message: String, onPositive: () -> Unit, onNegative: () -> Unit
    ) {
        context?.let {
            showDialogFragment(
                context,
                ConfirmationDialogNewDesign().setValues(message, onPositive, onNegative),
                "ConfirmationDialogFragment"
            )
        }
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
        canPlay: Boolean,
        isFav: Boolean,
        isDownloaded: Boolean,
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit,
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
                    onOpenClick = onOpenClick,
                    canPlay = canPlay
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
}