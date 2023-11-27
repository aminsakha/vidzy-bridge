package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.view.adapter.UpdateFeaturesAdapter
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import kotlinx.android.synthetic.main.dialog_update_app.*

class UpdateAppDialog : BaseDialog() {

    private var title: String? = null
    private var description: String? = null
    private lateinit var features: MutableList<String>
    private lateinit var onPositive: () -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false

    fun setValues(
        title: String?,
        description: String?,
        features: MutableList<String>,
        onPositive: () -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside : Boolean
    ): UpdateAppDialog {

        this.title = title
        this.description = description
        this.features = features
        this.onPositive = onPositive
        this.onDismiss = onDismiss
        this.closeDialogWhenClickOutside = closeDialogWhenClickOutside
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

        if (features.isEmpty()) {
            updateFeatureList.gone()
        } else
            updateFeatureList.show()

        val adapter = UpdateFeaturesAdapter(features)
        updateFeatureList.layoutManager =
            LinearLayoutManager(updateFeatureList.context, LinearLayoutManager.VERTICAL, false)
        updateFeatureList.setHasFixedSize(true)
        updateFeatureList.adapter = adapter

        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        btnPositive.setStoryClickListener {
            onPositive()
            dismiss()
        }

        btnNegative.setStoryClickListener {
            dismiss()
        }

        dialogParent.setOnClickListener {
            if (closeDialogWhenClickOutside)
                dismiss()
        }

        bgDialogUpdate.setOnClickListener {

        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}