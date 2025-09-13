package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.DialogEnterAgeBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.widget.Toaster

class EnterAgeDialog : BaseDialog() {

    private var title: String? = null
    private var hint: String? = null
    private lateinit var onPositive: (age: Int) -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false
    private lateinit var binding: DialogEnterAgeBinding
    private var nightMode: Boolean = false

    fun setValues(
        title: String?,
        hint: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean = false
    ): EnterAgeDialog {
        this.title = title
        this.hint = hint
        this.onPositive = onPositive
        this.onDismiss = onDismiss
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
        this.nightMode = nightMode
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DialogEnterAgeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            binding.description.text = title

        if (hint!!.isNotEmpty()) {
            binding.edtEnterAge.hint = hint
            binding.edtEnterAge.setText("")
            binding.edtEnterAge.requestFocus()
        }

        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        binding.btnPositive.setStoryClickListener {
            val age: Int
            if (binding.edtEnterAge.text.toString().isEmpty()) {
                this.context?.let { Toaster.message(it, R.string.login_enter_age_hint) }
            } else {
                try {
                    age = binding.edtEnterAge.text.toString().toInt()
                    if (age < 2) {
                        this.context?.let {
                            Toaster.message(
                                it,
                                R.string.dialog_age_less_than_two_error
                            )
                        }
                        onPositive(2)

                    } else {
                        onPositive(age)
                    }
                } catch (e: Exception) {

                }
            }
            dismiss()
        }

        binding.btnNegative.setStoryClickListener {
            dismiss()
        }

        binding.dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        binding.bgDialogUpdate.setOnClickListener { }

        binding.bgDialogUpdate.setImageResource(
            if (nightMode)
                R.drawable.bg_dialog_night
            else
                R.drawable.bg_dialog_day

        )

        binding.description.setTextColor(
            ContextCompat.getColor(
                binding.description.context,

                if (nightMode)
                    R.color.white
                else
                    R.color.primaryText
            )
        )
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}