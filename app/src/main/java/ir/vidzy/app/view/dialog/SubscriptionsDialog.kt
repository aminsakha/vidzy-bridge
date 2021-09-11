package ir.vidzy.app.view.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.changeTextColor
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.dialog_edit_profile.*
import kotlinx.android.synthetic.main.dialog_subscription.*
import kotlinx.android.synthetic.main.dialog_subscription.btnCloseDialog
import kotlinx.android.synthetic.main.dialog_subscription.dialogParent

@AndroidEntryPoint
class SubscriptionsDialog : BaseDialog() {

    private val viewModel: SubscriptionViewModel by viewModels()

    private lateinit var goForPayment: (String) -> Unit
    private lateinit var subscriptionActivated: () -> Unit
    private lateinit var onDismiss: () -> Unit

    fun setValues(
        goForPayment: (String) -> Unit,
        subscriptionActivated: () -> Unit,
        onDismiss: () -> Unit,
    ): SubscriptionsDialog {
        this.goForPayment = goForPayment
        this.subscriptionActivated = subscriptionActivated
        this.onDismiss = onDismiss
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_subscription, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObservers()

        dialogParent.postDelayed({
            try {
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(dialogParent)
            } catch (e: Exception) {
            }
        }, 500)
    }

    private fun initView() {
        //click listeners
        btnRequestSubscriptionProfile.setVidzyClickListener {
            viewModel.requestForPaymentUrl()
        }

        btnCloseDialog.setVidzyClickListener {
            dismiss()
        }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }

    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) {
        subscriptionsList.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(items) { plan ->
            btnRequestSubscriptionProfile.setBackgroundResource(R.drawable.bg_button_green)
            btnRequestSubscriptionProfile.changeTextColor(R.color.white)
            btnRequestSubscriptionProfile.text = getString(R.string.subscription_plan_selected, plan.name)
            viewModel.setSelectedPlan(plan)
        }
        subscriptionsList.adapter = adapter
    }

    private fun initObservers() {
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            subscriptionsLoading.changeState(isLoading)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            activity?.let { errorEvent.showToast(it) }
        }

        viewModel.subscriptionPlans.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                initSubscriptionList(plans.toMutableList())
        }

        viewModel.paymentUrl.observe(viewLifecycleOwner) { url ->
            url?.let {
                goForPayment(url)
            } ?: kotlin.run { subscriptionActivated() }
            dismiss()
        }
    }

}