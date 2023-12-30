package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.dialog_base.btnNegative
import kotlinx.android.synthetic.main.dialog_base.btnPositive
import kotlinx.android.synthetic.main.dialog_need_premium.*

class NeedPremiumDialog : BaseDialog() {

    private var message: String? = null
    private var tittle: String? = null
    private lateinit var onCancelDialog: () -> Unit
    private lateinit var onAction: () -> Unit

    fun setValues(
        message: String,
        tittle: String,
        onCancel: () -> Unit,
        onAction: () -> Unit,
    ): NeedPremiumDialog {
        this.message = message
        this.onCancelDialog = onCancel
        this.onAction = onAction
        this.tittle = tittle
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_need_premium, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        txtTittle.text = tittle
        dialogDescription.text = message

        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }, 500)

        //click listeners
        btnPositive.setVidzyClickListener {
            if (::onAction.isInitialized)
                onAction()
            dismiss()
        }

        btnNegative.setVidzyClickListener {
            if (::onCancelDialog.isInitialized)
                onCancelDialog()
            dismiss()
        }

    }
}