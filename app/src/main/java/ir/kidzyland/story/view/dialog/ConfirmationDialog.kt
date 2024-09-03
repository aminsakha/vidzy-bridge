package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.databinding.DialogBaseBinding
import ir.kidzyland.story.databinding.DialogConfirmationBinding

class ConfirmationDialog : BaseDialog() {

    private lateinit var binding: DialogConfirmationBinding
    private lateinit var baseBinding: DialogBaseBinding
    private lateinit var message: String
    private lateinit var onPositive: () -> Unit
    private lateinit var onNegative: () -> Unit
    private var closeDialogWhenClickOutside: Boolean = false
    private var nightMode: Boolean = false

    fun setValues(
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean = false
    ): ConfirmationDialog {
        this.message = message
        this.onPositive = onPositive
        this.onNegative = onNegative
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
        this.nightMode = nightMode
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogConfirmationBinding.inflate(inflater, container, false)
        baseBinding = binding.baseDialog
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogDescription.text = message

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

        baseBinding.btnNegative.setOnClickListener {
            onNegative()
            dismiss()
        }

        binding.dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        baseBinding.dialogContent.setOnClickListener {

        }
    }

}