package ir.kidzyland.story.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzyland.story.R
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.android.synthetic.main.dialog_enter_age.edtEnterAge
import kotlinx.android.synthetic.main.dialog_update_app.bgDialogUpdate
import kotlinx.android.synthetic.main.dialog_update_app.btnNegative
import kotlinx.android.synthetic.main.dialog_update_app.btnPositive
import kotlinx.android.synthetic.main.dialog_update_app.dialogParent
import kotlinx.android.synthetic.main.dialog_update_app.updateDescription

class EnterAgeDialog : BaseDialog() {

    private var title: String? = null
    private var hint: String? = null
    private lateinit var onPositive: (age: Int) -> Unit
    private lateinit var onDismiss: () -> Unit
    private var closeDialogWhenClickOutside = false

    fun setValues(
        title: String?,
        hint: String?,
        onPositive: (age: Int) -> Unit,
        onDismiss: () -> Unit,
        closeDialogWhenClickOutside: Boolean
    ): EnterAgeDialog {
        this.title = title
        this.hint = hint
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
        return inflater.inflate(R.layout.dialog_enter_age, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!TextUtils.isEmpty(title))
            updateDescription.text = title

        if (hint!!.isNotEmpty()) {
            edtEnterAge.hint = hint
            edtEnterAge.setText("")
            edtEnterAge.requestFocus()
        }

        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
            }
        }, 500)

        //click listeners
        btnPositive.setStoryClickListener {
            val age: Int
            if (edtEnterAge.text.toString().isEmpty()) {
                this.context?.let { Toaster.message(it, R.string.login_enter_age_hint) }
            } else {
                try {
                    age = edtEnterAge.text.toString().toInt()
                    onPositive(age)
                } catch (e: Exception) {

                }
            }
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