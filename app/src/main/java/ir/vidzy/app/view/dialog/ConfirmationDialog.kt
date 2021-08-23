package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.dialog_base.*
import kotlinx.android.synthetic.main.dialog_confirmation.*

class ConfirmationDialog : BaseDialog() {

    private lateinit var message: String
    private lateinit var onPositive: () -> Unit
    private lateinit var onNegative: () -> Unit

    fun setValues(message: String,
                  onPositive: () -> Unit,
                  onNegative: () -> Unit) : ConfirmationDialog {
        this.message = message
        this.onPositive = onPositive
        this.onNegative = onNegative
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_confirmation, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        dialogDescription.text = message

        dialogParent.postDelayed({
            YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
        }, 500)

        //click listeners
        btnPositive.setVidzyClickListener {
            onPositive()
            dismiss()
        }

        btnNegative.setVidzyClickListener {
            onNegative()
            dismiss()
        }
    }

}