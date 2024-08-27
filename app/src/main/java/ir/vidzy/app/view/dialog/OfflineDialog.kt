package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.databinding.DialogOfflineBinding
import ir.vidzy.app.util.extension.setVidzyClickListener


class OfflineDialog : BaseDialog() {

    private lateinit var onDownloadsAction: () -> Unit
    private lateinit var onTryAgainAction: () -> Unit

    private lateinit var binding: DialogOfflineBinding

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
        binding = DialogOfflineBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //set values
        binding.dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(400).playOn(binding.dialogParent)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }, 200)

        //click listeners
        binding.btnAction.setVidzyClickListener {
            if (::onDownloadsAction.isInitialized)
                onDownloadsAction()
            dismiss()
        }


        binding.btnTryAgain.setVidzyClickListener {
            if (::onTryAgainAction.isInitialized)
                onTryAgainAction()
            dismiss()
        }

        binding.btnClose.setVidzyClickListener {
            dismiss()
        }


    }
}