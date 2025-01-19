package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogUpdateAppBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.UpdateFeaturesAdapter

class UpdateAppDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private var features: MutableList<String> = arrayListOf()
    private lateinit var onPositive: () -> Unit
    private lateinit var onDismiss: () -> Unit

    private lateinit var binding: DialogUpdateAppBinding

    fun setValues(
        title: String?,
        description: String?,
        features: MutableList<String>,
        onPositive: () -> Unit,
        onDismiss: () -> Unit
    ): UpdateAppDialog {

        this.title = title
        this.description = description
        this.features = features
        this.onPositive = onPositive
        this.onDismiss = onDismiss

        return this
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogUpdateAppBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            binding.updateTitle.text = title

        if (!TextUtils.isEmpty(description))
            binding.updateDescription.text = description

        val adapter = UpdateFeaturesAdapter(features)
        binding.updateFeatureList.layoutManager =
            LinearLayoutManager(
                binding.updateFeatureList.context,
                LinearLayoutManager.VERTICAL,
                false
            )
        binding.updateFeatureList.setHasFixedSize(true)
        binding.updateFeatureList.adapter = adapter

        try {
            binding.dialogParent.postDelayed({
                try {
                    YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
                } catch (e: Exception) {
                    Logger.e(e)
                }
            }, 500)
        } catch (e: Exception) {
            Logger.e(e)
        }


        //click listeners
        binding.baseDialogLayout.btnPositive.setVidzyClickListener {
            if (::onPositive.isInitialized)
                onPositive()
            closeDialog(binding.dialogParent)
        }

        binding.baseDialogLayout.btnNegative.setVidzyClickListener {
            closeDialog(binding.dialogParent)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }

}