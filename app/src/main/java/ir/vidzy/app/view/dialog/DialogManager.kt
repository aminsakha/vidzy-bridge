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

    fun showEditProfileDialog(
        context: Context?,
        currentName: String,
        currentAge: Int = 0,
        currentAvatar: String? = null,
        onNewData: (String, Int, String?) -> Unit
    ): DialogFragment? {
        context?.let {
            val dialog =
                EditProfileDialog().setValues(currentName, currentAge, currentAvatar, onNewData)
            showDialogFragment(
                context,
                dialog,
                "EditProfileDialogFragment"
            )
            return dialog
        }

        return null
    }

    private fun showDialogFragment(context: Context, dialog: DialogFragment, tag: String) {
        val fm: FragmentManager = (context as AppCompatActivity).supportFragmentManager
        dialog.show(fm, tag)

    }


}