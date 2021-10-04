package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.R
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_choose.*

class SubscriptionSelectPlanFragment : BaseFragment() {

    override fun fragmentTag(): String = " SelectPlanFragment"

    private lateinit var viewModel: SubscriptionViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel =  ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        return inflater.inflate(R.layout.fragment_subscription_choose, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObservers()

    }

    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) {
        subscriptionsList.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(items) { plan ->
            viewModel.setSelectedPlan(plan)
            activity?.let {
                (it as SubscriptionActivity).setActionButtonText(getString(R.string.subscription_plan_selected, viewModel.selectedPlanName()))
            }
        }
        subscriptionsList.adapter = adapter
    }

    private fun initObservers() {
        viewModel.subscriptionPlans.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                initSubscriptionList(plans.toMutableList())
        }
    }

}