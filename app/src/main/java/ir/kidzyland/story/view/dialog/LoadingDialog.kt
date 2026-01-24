package ir.kidzyland.story.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.DialogLoadingBinding

class LoadingDialog : DialogFragment() {

    private lateinit var binding: DialogLoadingBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogLoadingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.dialogParent.let {
            it.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(500).playOn(it)
                } catch (e: Exception) {
                }
            }, 200)

            dialog?.window?.let { window ->
                // 1. Set the background color
                window.setBackgroundDrawableResource(android.R.color.transparent)
                // OR use a specific color resource:
                // window.setBackgroundDrawableResource(R.color.your_custom_color)

                // 2. If you want to change the dialog's *container* background (which might be what you want):
                // This sets the background of the content view *inside* the window frame.
                // This is usually where your XML layout sits.
                binding.root.setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.transparent
                    )
                )
            }
        }
        dialog?.setCanceledOnTouchOutside(false)
    }
}