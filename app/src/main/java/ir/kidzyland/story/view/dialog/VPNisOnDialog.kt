package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.databinding.DialogVpnIsOnBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class VPNisOnDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private lateinit var onPositive: () -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false
    private lateinit var binding: DialogVpnIsOnBinding


    fun setValues(
        title: String?,
        description: String?,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean
    ): VPNisOnDialog {

        this.title = title
        this.description = description
        this.onPositive = onPositive
        this.onDismiss = onDismiss
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View {
        binding = DialogVpnIsOnBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            binding.updateTitle.text = title

        if (!TextUtils.isEmpty(description))
            binding.updateDescription.text = description

        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        binding.btnPositive.setStoryClickListener {
            onPositive()
            dismiss()
        }

        binding.btnNegative.setStoryClickListener {
            dismiss()
        }

        binding.dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        binding.bgDialogUpdate.setOnClickListener {

        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}