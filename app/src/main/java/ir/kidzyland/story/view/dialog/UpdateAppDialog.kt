package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.DialogUpdateAppBinding
import ir.kidzyland.story.view.adapter.UpdateFeaturesAdapter
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class UpdateAppDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private lateinit var features: MutableList<String>
    private lateinit var onPositive: () -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false
    private lateinit var binding: DialogUpdateAppBinding
    private var nightMode: Boolean = false


    fun setValues(
        title: String?,
        description: String?,
        features: MutableList<String>,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean = false
    ): UpdateAppDialog {

        this.title = title
        this.description = description
        this.features = features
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
        binding = DialogUpdateAppBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            binding.updateTitle.text = title

        if (!TextUtils.isEmpty(description))
            binding.updateDescription.text = description

        if (features.isEmpty()) {
            binding.updateFeatureList.gone()
        } else
            binding.updateFeatureList.show()

        val adapter = UpdateFeaturesAdapter(features)
        binding.updateFeatureList.layoutManager =
            LinearLayoutManager(
                binding.updateFeatureList.context,
                LinearLayoutManager.VERTICAL,
                false
            )
        binding.updateFeatureList.setHasFixedSize(true)
        binding.updateFeatureList.adapter = adapter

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

        binding.bgDialogUpdate.setImageResource(
            if (nightMode)
                R.drawable.bg_dialog_night
            else
                R.drawable.bg_dialog_day

        )

        binding.updateTitle.setTextColor(
            ContextCompat.getColor(
                binding.updateTitle.context,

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