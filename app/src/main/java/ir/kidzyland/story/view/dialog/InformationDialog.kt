package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.databinding.DialogBaseBinding
import ir.kidzyland.story.databinding.DialogConfirmationBinding
import ir.kidzyland.story.view.utils.extension.gone

class InformationDialog : BaseDialog() {

    private lateinit var binding: DialogConfirmationBinding
    private lateinit var baseBinding: DialogBaseBinding
    private lateinit var message: String
    private lateinit var onPositive: () -> Unit

    fun setValues(message: String, onPositive: () -> Unit) : InformationDialog {
        this.message = message
        this.onPositive = onPositive
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogConfirmationBinding.inflate(inflater, container, false)
        baseBinding = binding.baseDialog
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogDescription.text = message

        baseBinding.btnNegative.gone()
        baseBinding.buttonDivider.gone()

        binding.dialogParent.let {
            it.postDelayed({
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(it)
            }, 500)
        }

        //click listeners
        baseBinding.btnPositive.setOnClickListener {
            onPositive()
            dismiss()
        }

    }

}