package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.changeTextColor
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.dialog_subscription.*
import kotlinx.android.synthetic.main.dialog_subscription.btnCloseDialog

@AndroidEntryPoint
class SubscriptionsDialog : BaseDialog() {

    private val viewModel: SubscriptionViewModel by viewModels()

    private lateinit var goForPayment: (String) -> Unit

    fun setValues(
        goForPayment: (String) -> Unit,
    ): SubscriptionsDialog {
        this.goForPayment = goForPayment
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
    }

    private fun initView() {
        //click listeners
        btnRequestSubscriptionProfile.setOnClickListener {
//            goForPayment(viewModel.)
            dismiss()
        }

        btnCloseDialog.setOnClickListener {
            dismiss()
        }

    }

    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) {
        subscriptionsList.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(items) { plan ->
            btnRequestSubscriptionProfile.setBackgroundResource(R.drawable.bg_button_green)
            btnRequestSubscriptionProfile.changeTextColor(R.color.white)
            btnRequestSubscriptionProfile.text = getString(R.string.subscription_plan_selected, plan.name)
        }
        subscriptionsList.adapter = adapter
    }

    private fun initObservers() {
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            subscriptionsLoading.changeState(isLoading)
        }

        viewModel.subscriptionPlans.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                initSubscriptionList(plans.toMutableList())
        }
    }

}