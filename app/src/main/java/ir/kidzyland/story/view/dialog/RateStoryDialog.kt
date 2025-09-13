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
import ir.kidzyland.story.databinding.DialogRatingBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.widget.Toaster

class RateStoryDialog : BaseDialog() {

    private var title: String? = null
    private lateinit var onPositive: (rate: Int) -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false
    private lateinit var binding: DialogRatingBinding
    private var nightMode: Boolean = false

    fun setValues(
        title: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean,
        nightMode: Boolean = false
    ): RateStoryDialog {
        this.title = title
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

        binding = DialogRatingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // make rating bar rtl
        binding.ratingbar.scaleX = -1f

        if (!TextUtils.isEmpty(title))
            binding.description.text = title

        var rate = 0
        binding.ratingbar.setOnRatingBarChangeListener { _, rating, _ ->
            rate = rating.toInt()
        }

        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (_: Exception) {
            }
        }, 500)

        //click listeners
        binding.btnPositive.setStoryClickListener {

            if (rate == 0) {
                this.context?.let {
                    Toaster.message(
                        it,
                        R.string.empty_rating_dialog_text
                    )
                }

            } else {
                onPositive(rate)
                dismiss()
            }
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
                    R.color.primary_color_600
            )
        )
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}