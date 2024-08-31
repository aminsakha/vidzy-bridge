package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.databinding.DialogUnFavBinding
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setVidzyClickListener


class UnFavDialog : BaseDialog() {



    private lateinit var binding: DialogUnFavBinding
    private lateinit var imageHash: String
    private lateinit var onRemoveClick: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogUnFavBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()

    }

    private fun initViews() {
        if (::binding.isInitialized)
            binding.apply {

                if (::imageHash.isInitialized)
                    videoImageView.loadImage(imageHash)

                btnClose.setVidzyClickListener {
                    dismiss()
                }

                binding.btnAction.setVidzyClickListener {
                    if (::onRemoveClick.isInitialized){
                        onRemoveClick()
                        dismiss()
                    }
                }

            }
    }

    fun setValues(
        imageHash: String?,
        onRemoveClick: () -> Unit
    ): UnFavDialog {
        imageHash?.let {
            this.imageHash = imageHash
        }
        this.onRemoveClick = onRemoveClick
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