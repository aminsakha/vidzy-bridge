package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.DialogFragment
import ir.kidzyland.core.ui.components.dialog.ParandeDialog
import ir.kidzyland.core.ui.components.dialog.ParandeDialogSize
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

class ParandeMessageDialog : DialogFragment() {

    private var title: String = ""
    private var message: String = ""
    private var positiveButtonText: String = ""
    private var closeDialogWhenClickOutside: Boolean = true
    private var nightMode: Boolean = false
    private var onPositive: () -> Unit = {}

    fun setValues(
        title: String,
        message: String,
        positiveButtonText: String,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean,
        onPositive: () -> Unit,
    ): ParandeMessageDialog {
        this.title = title
        this.message = message
        this.positiveButtonText = positiveButtonText
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
        this.nightMode = nightMode
        this.onPositive = onPositive
        isCancelable = closeDialogWhenClickOutside
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View =
        ComposeView(requireContext()).apply {
            setContent {
                ProvideParandeTheme(darkTheme = nightMode) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ParandeDialog(
                            title = title,
                            description = message,
                            primaryButtonText = positiveButtonText,
                            onPrimaryClick = {
                                onPositive()
                                dismissAllowingStateLoss()
                            },
                            secondaryButtonText = "",
                            onSecondaryClick = null,
                            topCenterImage = null,
                            onCloseClick = {
                                if (closeDialogWhenClickOutside) {
                                    dismissAllowingStateLoss()
                                } else {
                                    onPositive()
                                }
                            },
                            size = ParandeDialogSize.Small,
                        )
                    }
                }
            }
        }

    override fun onStart() {
        super.onStart()
        dialog?.setCanceledOnTouchOutside(closeDialogWhenClickOutside)
        dialog
            ?.window
            ?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
}
