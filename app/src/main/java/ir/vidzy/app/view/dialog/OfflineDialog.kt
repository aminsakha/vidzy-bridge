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
import kotlinx.android.synthetic.main.dialog_offline.btnAction
import kotlinx.android.synthetic.main.dialog_offline.btnTryAgain
import kotlinx.android.synthetic.main.dialog_offline.dialogParent

class OfflineDialog : BaseDialog() {

    private lateinit var onDownloadsAction: () -> Unit
    private lateinit var onTryAgainAction: () -> Unit

    fun setValues(
        onDownloadsAction: () -> Unit,
        onTryAgainAction: () -> Unit
    ): OfflineDialog {
        this.onDownloadsAction = onDownloadsAction
        this.onTryAgainAction = onTryAgainAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_offline, container)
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
            if (::onDownloadsAction.isInitialized)
                onDownloadsAction()
            dismiss()
        }


        btnTryAgain.setVidzyClickListener {
            if (::onTryAgainAction.isInitialized)
                onTryAgainAction()
            dismiss()
        }

    }
}