package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogEndWatchTimeFreemiumBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class EndWatchTimeFreemiumDialog : BaseDialog() {

    private lateinit var onCancelDialog: () -> Unit
    private lateinit var onBuyingSubscriptionClicked: () -> Unit
    private lateinit var binding: DialogEndWatchTimeFreemiumBinding

    fun setValues(
        onBuyingSubscriptionClicked: () -> Unit,
        onCloseClicked: () -> Unit
    ): EndWatchTimeFreemiumDialog {
        this.onCancelDialog = onCloseClicked
        this.onBuyingSubscriptionClicked = onBuyingSubscriptionClicked
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogEndWatchTimeFreemiumBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.txtTittle.text = getString(R.string.dialog_end_episode_freemium_title)
        binding.dialogDescription.text =
            getString(R.string.dialog_end_freemium_description)

        showDialog(binding.dialogParent)



        binding.btnBuySubscription.setVidzyClickListener {
            if (::onBuyingSubscriptionClicked.isInitialized)
                onBuyingSubscriptionClicked()
            dismiss()
        }

        binding.btnClose.setVidzyClickListener {
            if (::onCancelDialog.isInitialized)
                onCancelDialog()
            dismiss()
        }

    }
}