package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.dialog_base.*
import kotlinx.android.synthetic.main.dialog_confirmation.*
import kotlinx.android.synthetic.main.dialog_confirmation.dialogParent
import kotlinx.android.synthetic.main.dialog_promotion.*

class ConfirmationDialog : BaseDialog() {

    private var message: String? = null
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

        try {
            dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }, 500)
        } catch (e: Exception) {
            Logger.e(e)
        }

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