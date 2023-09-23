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
import kotlinx.android.synthetic.main.dialog_rate.btnAction
import kotlinx.android.synthetic.main.dialog_rate.btnClose
import kotlinx.android.synthetic.main.dialog_rate.btnRememberMe
import kotlinx.android.synthetic.main.dialog_rate.dialogParent
import kotlinx.android.synthetic.main.dialog_rate.dontShowCheckBox

class RateDialog : BaseDialog() {

    private lateinit var onGoAction: () -> Unit
    private lateinit var onRememberMe: () -> Unit
    private lateinit var onDontShowAction: () -> Unit

    fun setValues(
        onGoAction: () -> Unit,
        onRememberMe: () -> Unit,
        onDontShowAction: () -> Unit
    ): RateDialog {
        this.onGoAction = onGoAction
        this.onRememberMe = onRememberMe
        this.onDontShowAction = onDontShowAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_rate, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(400).playOn(dialogParent)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }, 200)

        //click listeners
        btnAction.setVidzyClickListener {
            onGoAction()
            closeDialog(dialogParent)
        }


        btnRememberMe.setVidzyClickListener {
            onRememberMe()
            dismiss()
        }

        dontShowCheckBox.setVidzyClickListener {
            onDontShowAction()
            dismiss()
        }


        btnClose.setVidzyClickListener {
            dismiss()
        }

    }
}