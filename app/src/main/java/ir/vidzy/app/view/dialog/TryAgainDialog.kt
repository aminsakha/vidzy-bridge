package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogTryAgainBinding

class TryAgainDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onTry: () -> Unit
    private lateinit var onNegative: () -> Unit

    private lateinit var binding: DialogTryAgainBinding

    fun setValues(message: String, onTry: () -> Unit, onNegative: () -> Unit): TryAgainDialog {
        this.message = message
        this.onTry = onTry
        this.onNegative = onNegative
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = DialogTryAgainBinding.inflate(inflater)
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
        binding.btnAction.setOnClickListener {
            onTry()
            dismiss()
        }

        binding.btnClose.setOnClickListener {
            onNegative()
            dismiss()
        }


    }

}