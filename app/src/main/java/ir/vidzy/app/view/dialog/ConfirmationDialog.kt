package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.databinding.DialogConfirmationBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.dialog_need_premium.view.dialog_base


class ConfirmationDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onPositive: () -> Unit
    private lateinit var onNegative: () -> Unit

    private lateinit var binding: DialogConfirmationBinding

    fun setValues(
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit
    ): ConfirmationDialog {
        this.message = message
        this.onPositive = onPositive
        this.onNegative = onNegative
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogConfirmationBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogDescription.text = message

        try {
            binding.dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }, 500)
        } catch (e: Exception) {
            Logger.e(e)
        }

        //click listeners
        binding.baseDialog.btnPositive.setVidzyClickListener {
            if (::onPositive.isInitialized)
                onPositive()
            dismiss()
        }

        binding.baseDialog.btnNegative.setVidzyClickListener {
            if (::onNegative.isInitialized)
                onNegative()
            dismiss()
        }
    }

}