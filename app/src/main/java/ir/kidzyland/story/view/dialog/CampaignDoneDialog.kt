package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.databinding.DialogCampaignDoneBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class CampaignDoneDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false
    private var nightMode: Boolean = false
    private lateinit var binding: DialogCampaignDoneBinding

    fun setValues(
        title: String?,
        description: String?,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean = false
    ): CampaignDoneDialog {

        this.title = title
        this.description = description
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
        binding = DialogCampaignDoneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            binding.dialogTitle.text = title

        if (!TextUtils.isEmpty(description))
            binding.dialogDescription.text = description

        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        binding.btnNegative.setStoryClickListener {
            dismiss()
        }

        binding.dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        binding.bgDialog.setOnClickListener { }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}