package ir.kidzyland.story.view.dialog

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import ir.kidzyland.story.model.StoryModel


object DialogManager {

    var storyDetailsDialog: StoryDetailsDialog? = null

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
        onFavClick: (Long) -> Unit,
        onShareClick: (Long, String) -> Unit,
        onOpenClick: (Long, String) -> Unit

    ) {
        if (storyDetailsDialog == null) {
            storyDetailsDialog = StoryDetailsDialog().setValues(
                storyModel,
                isLogin = isLogin,
                isFav = isFav,
                onFavClick = onFavClick,
                onShareClick = onShareClick,
                onOpenClick = onOpenClick
            )
            context?.let {
                showDialogFragment(
                    context,
                    storyDetailsDialog!!,
                    "StoryDetailsDialogFragment"
                )
            }
        }
    }

    fun dismissStoryDetailsDialog() {
        storyDetailsDialog?.dismiss()
    }


    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        dialog.show(fm, tag)

    }


}