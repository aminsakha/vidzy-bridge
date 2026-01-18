package ir.vidzy.app.view.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentPaymentFailedBinding
import ir.vidzy.app.util.extension.setVidzyClickListener

class PaymentFailedFragment : BaseFragment() {

    override fun fragmentTag(): String = "PaymentFailedFragment"

    private lateinit var binding: FragmentPaymentFailedBinding

    private var onBackClick: (() -> Unit)? = null
    private var onRetryClick: (() -> Unit)? = null

    fun setValue(
        onBackClick: () -> Unit,
        onRetryClick: () -> Unit
    ): PaymentFailedFragment {
        this.onBackClick = onBackClick
        this.onRetryClick = onRetryClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPaymentFailedBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun initView() = with(binding) {

        paymentStatusMessage.txtMessage.text =
            getString(R.string.subscription_payment_failed_status_message_text)
        paymentStatusMessage.root.setCardBackgroundColor(
            resources.getColor(
                R.color.color_error_red,
                null
            )
        )

        btnBack.setVidzyClickListener {
            onBackClick?.invoke()
        }

        btnRetry.setVidzyClickListener {
            onRetryClick?.invoke()
        }

    }

}