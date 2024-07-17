package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogProfileMoreOptionBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class ProfileMoreOptionDialog : BaseDialog() {



    private lateinit var binding: DialogProfileMoreOptionBinding
    private lateinit var onSettingClick: () -> Unit
    private lateinit var onCloseClick: () -> Unit
    private lateinit var onPrivacyClick: () -> Unit
    private lateinit var onAboutUsClick: () -> Unit
    private lateinit var onLogOutClick: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogProfileMoreOptionBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

    }

    private fun initViews() {
        if (::binding.isInitialized)
            binding.apply {

                btnClose.setVidzyClickListener {
                    if (::onCloseClick.isInitialized)
                        onCloseClick()
                    dismiss()
                }

                parentSettingTextView.setVidzyClickListener { parentSettingIcon.performClick() }
                parentSettingIcon.setVidzyClickListener {
                    if (::onSettingClick.isInitialized)
                        onSettingClick()
                    dismiss()
                }

                aboutUsTextView.setVidzyClickListener { aboutUsIcon.performClick() }
                aboutUsIcon.setVidzyClickListener {
                    if (::onAboutUsClick.isInitialized)
                        onAboutUsClick()
                    dismiss()
                }

                privacyTextView.setVidzyClickListener { privacyIcon.performClick() }
                privacyIcon.setVidzyClickListener {
                    if (::onPrivacyClick.isInitialized)
                        onPrivacyClick()
                    dismiss()
                }

                logOutTextView.setVidzyClickListener { logOutIcon.performClick() }
                logOutIcon.setVidzyClickListener {
                    if (::onLogOutClick.isInitialized)
                        onLogOutClick()
                    dismiss()
                }


            }
    }

    fun setValues(
        onSettingClick: () -> Unit,
        onLogOutClick: () -> Unit,
        onAboutUsClick: () -> Unit,
        onPrivacyClick: () -> Unit,
        onCloseClick: () -> Unit
    ): ProfileMoreOptionDialog {
        this.onSettingClick = onSettingClick
        this.onAboutUsClick = onAboutUsClick
        this.onPrivacyClick = onPrivacyClick
        this.onCloseClick = onCloseClick
        this.onLogOutClick = onLogOutClick
        return this
    }


    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onDestroyView() {
        if (getDialog() != null) {
            getDialog()?.setDismissMessage(null);
        }
        super.onDestroyView()

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }
}