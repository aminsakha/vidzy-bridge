package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogReservationBinding
import ir.vidzy.app.util.extension.setVidzyClickListener

class ReservationDialog : BaseDialog() {

    private var message: String? = null
    private var tittle: String? = null
    private lateinit var onAction: () -> Unit
    private lateinit var onClose: () -> Unit

    private lateinit var binding: DialogReservationBinding

    fun setValues(
        message: String,
        tittle: String,
        onAction: () -> Unit,
        onClose: () -> Unit,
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
        savedInstanceState: Bundle?,
    ): View? {
        binding = DialogReservationBinding.inflate(inflater)
        return inflater.inflate(R.layout.dialog_reservation, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // set values
        binding.txtTittle.text = tittle
        binding.dialogDescription.text = message

        showDialog(binding.dialogParent)

        // click listeners
        binding.btnAction.setVidzyClickListener {
            onAction()
            dismiss()
        }

        binding.btnClose.setVidzyClickListener {
            onClose()
            dismiss()
        }
    }
}
