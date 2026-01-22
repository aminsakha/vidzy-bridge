package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.DialogBaseBinding
import ir.kidzyland.story.databinding.DialogConfirmationBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.show

class InformationDialog : BaseDialog() {

    private lateinit var binding: DialogConfirmationBinding
    private lateinit var baseBinding: DialogBaseBinding
    private lateinit var message: String
    private lateinit var onPositive: () -> Unit
    private var onDismiss: (() -> Unit)? = null

    @StringRes
    private var positiveButtonTextRes: Int? = null

    @StringRes
    private var titleRes: Int? = null

    fun setValues(
        @StringRes titleRes: Int? = null,
        message: String,
        @StringRes positiveButtonTextRes: Int? = R.string.button_confirm_text,
        onDismiss: (() -> Unit)?,
        onPositive: () -> Unit,
    ): InformationDialog {
        this.titleRes = titleRes
        this.message = message
        this.positiveButtonTextRes = positiveButtonTextRes
        this.onDismiss = onDismiss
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

        binding.dialogParent.let {
            it.postDelayed({
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(it)
            }, 500)
        }
        positiveButtonTextRes?.let {
            binding.baseDialog.btnPositive.text = getString(it)
        }

        titleRes?.let {
            binding.dialogTitle.apply {
                text = getString(it)
                show()
            }
        }

        //click listeners
        baseBinding.btnPositive.setOnClickListener {
            onPositive()
            dismiss()
        }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss?.invoke()
    }
}