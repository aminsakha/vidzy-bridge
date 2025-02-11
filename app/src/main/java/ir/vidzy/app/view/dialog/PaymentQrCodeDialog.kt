package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.github.alexzhirkevich.customqrgenerator.QrData
import com.github.alexzhirkevich.customqrgenerator.vector.QrCodeDrawable
import com.github.alexzhirkevich.customqrgenerator.vector.QrVectorOptions
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorBackground
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorBallShape
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorColor
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorColors
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorFrameShape
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorPixelShape
import com.github.alexzhirkevich.customqrgenerator.vector.style.QrVectorShapes
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogPaymentQrCodeBinding
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.toCurrency

class PaymentQrCodeDialog : BaseDialog() {


    private lateinit var binding: DialogPaymentQrCodeBinding
    private lateinit var url: String
    private lateinit var plan: SubscriptionModel

    fun setValues(
        url: String,
        plan: SubscriptionModel
    ): PaymentQrCodeDialog {
        this.url = url
        this.plan = plan
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogPaymentQrCodeBinding.inflate(inflater)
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




        binding.apply {

            if (::plan.isInitialized) {
                binding.planName.text = plan.name

                val taxPrice =
                    (plan.price * plan.taxRate).toInt()

                val lastPrice = plan.price + taxPrice

                planPrice.text = buildString {
                    append(lastPrice.toCurrency())
                    append(getString(R.string.subscription_activity_toman))
                }
            }

            val options = QrVectorOptions.Builder()
                .setPadding(.3f)
                .setBackground(
                    QrVectorBackground(
                        drawable = ContextCompat
                            .getDrawable(root.context, R.drawable.bg_qr_code),
                    )
                )
                .setColors(
                    QrVectorColors(
                        dark = QrVectorColor.Solid(
                            ContextCompat.getColor(
                                root.context,
                                R.color.black
                            )
                        ),
                        ball = QrVectorColor.Solid(
                            ContextCompat.getColor(root.context, R.color.black)
                        ),
                        frame = QrVectorColor.Solid(
                            ContextCompat.getColor(root.context, R.color.black)
                        )
                    )
                )
                .setShapes(
                    QrVectorShapes(
                        darkPixel = QrVectorPixelShape
                            .RoundCorners(.5f),
                        ball = QrVectorBallShape
                            .RoundCorners(.25f),
                        frame = QrVectorFrameShape
                            .RoundCorners(.25f),
                    )
                )
                .build()

            if (::url.isInitialized) {
                val data = QrData.Url(url)
                val drawable = QrCodeDrawable(data, options)
                paymentQrCode.setImageDrawable(drawable)
            }

        }


        binding.btnClose.setVidzyClickListener {
            dismiss()
        }

    }
}