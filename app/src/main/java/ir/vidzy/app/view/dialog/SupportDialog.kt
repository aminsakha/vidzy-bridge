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
import kotlinx.android.synthetic.main.dialog_support.btnAction
import kotlinx.android.synthetic.main.dialog_vpn.btnClose
import kotlinx.android.synthetic.main.dialog_vpn.dialogParent

class SupportDialog : BaseDialog() {

    private lateinit var onAction: () -> Unit


    fun setValues(
        onAction: () -> Unit,
        ): SupportDialog {
        this.onAction = onAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_support, container)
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


        btnAction.setVidzyClickListener {
            onAction()
        }


        btnClose.setVidzyClickListener {
            dismiss()
        }

    }
}