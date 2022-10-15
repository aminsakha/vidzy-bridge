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
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.UpdateFeaturesAdapter
import kotlinx.android.synthetic.main.dialog_base.*
import kotlinx.android.synthetic.main.dialog_update_app.*

class UpdateAppDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private var features: MutableList<String> = arrayListOf()
    private lateinit var onPositive: () -> Unit
    private lateinit var onDismiss: () -> Unit

    fun setValues(title: String?,
                  description: String?,
                  features: MutableList<String>,
                  onPositive: () -> Unit,
                  onDismiss: () -> Unit) : UpdateAppDialog {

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
        return inflater.inflate(R.layout.dialog_update_app, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            updateTitle.text = title

        if (!TextUtils.isEmpty(description))
            updateDescription.text = description

        val adapter = UpdateFeaturesAdapter(features)
        updateFeatureList.layoutManager = LinearLayoutManager(updateFeatureList.context, LinearLayoutManager.VERTICAL, false)
        updateFeatureList.setHasFixedSize(true)
        updateFeatureList.adapter = adapter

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
            dismiss()
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        try {
            onDismiss()
        } catch (e: Exception) {
            Logger.e(e)
        }
    }

}