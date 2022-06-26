package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.android.synthetic.main.activity_single_video.*
import kotlinx.android.synthetic.main.dialog_action_not_free_video.*

class ActionNotFreeVideoDialog : BaseDialog() {

    private var message: String? = null
    private var tittle: String? = null
    private var onActionLabel: String? = null
    private var onFreeVideoLabel: String? = null
    private lateinit var onFreeVideos: () -> Unit
    private lateinit var onAction: () -> Unit
    private lateinit var onClose: () -> Unit

    fun setValues(
        message: String,
        onActionLabel:String,
        onFreeVideoLabel:String,
        tittle:String,
        onFreeVideos: () -> Unit,
        onAction: () -> Unit,
        onClose: () -> Unit
    ): ActionNotFreeVideoDialog {
        this.message = message
        this.onFreeVideos = onFreeVideos
        this.onAction = onAction
        this.onClose = onClose
        this.onActionLabel = onActionLabel
        this.onFreeVideoLabel = onFreeVideoLabel
        this.tittle = tittle
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_action_not_free_video, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        txtTittle.text = tittle
        dialogDescription.text = message
        btnAction.text = onActionLabel
        btnFreeVideos.text = onFreeVideoLabel

        try {
            dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
                } catch (e: Exception) {
                }
            }, 500)
        } catch (e: Exception) {
        }

        //click listeners
        btnAction.setVidzyClickListener {
            onAction()
            dismiss()
        }

        btnFreeVideos.setVidzyClickListener {
            onFreeVideos()
            dismiss()
        }

        btnClose.setVidzyClickListener {
            onClose()
            dismiss()
        }
    }
}