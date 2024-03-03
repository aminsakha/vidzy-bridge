package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.databinding.DialogConfirmationNewDesignBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class ConfirmationDialogNewDesign : BaseDialog() {

    private lateinit var binding: DialogConfirmationNewDesignBinding
    private lateinit var message: String
    private lateinit var onPositive: () -> Unit
    private lateinit var onNegative: () -> Unit
    private var closeDialogWhenClickOutside: Boolean = false

    fun setValues(
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
        closeDialogWhenClickOutside: Boolean
    ): ConfirmationDialogNewDesign {
        this.message = message
        this.onPositive = onPositive
        this.onNegative = onNegative
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogConfirmationNewDesignBinding.inflate(inflater, container, false)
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
        binding.btnPositive.setStoryClickListener {
            onPositive()
            dismiss()
        }

        binding.btnNegative.setStoryClickListener{
            onNegative()
            dismiss()
        }


        binding.dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        binding.bgDialogUpdate.setOnClickListener{

        }
    }

}