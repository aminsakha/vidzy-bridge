package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.databinding.DialogRateBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class RateDialog : BaseDialog() {

    private lateinit var onGoAction: () -> Unit
    private lateinit var onRememberMe: () -> Unit
    private lateinit var onDontShowAction: () -> Unit

    private lateinit var binding: DialogRateBinding

    fun setValues(
        onGoAction: () -> Unit,
        onRememberMe: () -> Unit,
        onDontShowAction: () -> Unit
    ): RateDialog {
        this.onGoAction = onGoAction
        this.onRememberMe = onRememberMe
        this.onDontShowAction = onDontShowAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogRateBinding.inflate(inflater)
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

        //click listeners
        binding.btnAction.setVidzyClickListener {
            if (::onGoAction.isInitialized)
                onGoAction()
            closeDialog(binding.dialogParent)
        }


        binding.btnRememberMe.setVidzyClickListener {
            if (::onRememberMe.isInitialized)
                onRememberMe()
            dismiss()
        }

        binding.dontShowCheckBox.setVidzyClickListener {
            if (::onDontShowAction.isInitialized)
                onDontShowAction()
            dismiss()
        }


        binding.btnClose.setVidzyClickListener {
            dismiss()
        }

    }
}