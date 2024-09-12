package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogConfirmationBinding
import ir.vidzy.app.databinding.DialogSupportBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class SupportDialog : BaseDialog() {

    private lateinit var onAction: () -> Unit

    private lateinit var binding: DialogSupportBinding


    fun setValues(
        onAction: () -> Unit,
    ): SupportDialog {
        this.onAction = onAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogSupportBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(400).playOn(binding.dialogParent)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }, 200)


        binding.btnAction.setVidzyClickListener {
            onAction()
        }


        binding.btnClose.setVidzyClickListener {
            dismiss()
        }

    }
}