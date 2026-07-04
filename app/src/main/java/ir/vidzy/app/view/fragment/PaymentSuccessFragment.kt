package ir.vidzy.app.view.fragment

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentPaymentSuccessBinding
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PaymentSuccessFragment : BaseFragment() {

    override fun fragmentTag(): String = "PaymentSuccessFragment"

    private lateinit var binding: FragmentPaymentSuccessBinding

    private var planData: SubscriptionUiModel? = null
    private var onBackClick: (() -> Unit)? = null

    fun setValue(planData: SubscriptionUiModel?, onBackClick: () -> Unit): PaymentSuccessFragment {
        this.planData = planData
        this.onBackClick = onBackClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentPaymentSuccessBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    @SuppressLint("StringFormatMatches")
    @RequiresApi(value = Build.VERSION_CODES.M)
    private fun initView() =
        with(binding) {
            paymentStatusMessage.txtMessage.text =
                getString(R.string.subscription_payment_success_status_message_text)
            paymentStatusMessage.root.setCardBackgroundColor(
                resources.getColor(R.color.color_success_green, null)
            )

            planData?.let { data ->
                txtTrackingCode.text = data.voucher
                txtAmountPaid.text =
                    getString(
                        R.string.subscription_product_price_text,
                        if (data.discountPrice != 0) data.discountPrice else data.price,
                    )
                txtSubscriptionType.text = data.name
            }

            btnBack.setVidzyClickListener { onBackClick?.invoke() }

            initProgressBar()
        }

    private fun initProgressBar() =
        with(binding) {
            lifecycleScope.launch {
                (1..7).forEach { i ->
                    val progress = i / 7f

                    paymentProgressBar.setSmoothProgress(progress, 500)

                    if (i == 7) {
                        onBackClick?.invoke()
                        return@launch
                    }

                    delay(1000)
                }
            }
        }
}
