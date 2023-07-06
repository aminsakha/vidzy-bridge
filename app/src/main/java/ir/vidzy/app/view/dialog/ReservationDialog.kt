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
import kotlinx.android.synthetic.main.dialog_need_subscription.*

class ReservationDialog : BaseDialog() {

    private var message: String? = null
    private var tittle: String? = null
    private lateinit var onAction: () -> Unit
    private lateinit var onClose: () -> Unit

    fun setValues(
        message: String,
        tittle: String,
        onAction: () -> Unit,
        onClose: () -> Unit
    ): ReservationDialog {
        this.message = message
        this.onAction = onAction
        this.onClose = onClose
        this.tittle = tittle
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_reservation, container)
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
        btnAction.setVidzyClickListener {
            onAction()
            dismiss()
        }


        btnClose.setVidzyClickListener {
            onClose()
            dismiss()
        }
    }
}