package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import kotlinx.android.synthetic.main.dialog_try_again.*

class TryAgainDialog : BaseDialog() {

    private var message: String? = null
    private lateinit var onTry: () -> Unit
    private lateinit var onNegative: () -> Unit

    fun setValues(message: String, onTry: () -> Unit, onNegative: () -> Unit): TryAgainDialog {
        this.message = message
        this.onTry = onTry
        this.onNegative = onNegative
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_try_again, container)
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
        btnAction.setOnClickListener {
            onTry()
            dismiss()
        }

        btnClose.setOnClickListener {
            onNegative()
            dismiss()
        }


    }

}