package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.R
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.view.activity.LoginActivity
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_login_dependent_users.*
import kotlinx.android.synthetic.main.fragment_subscription_choose.*

class SubscriptionSelectPlanFragment : BaseFragment() {

    override fun fragmentTag(): String = " SelectPlanFragment"

    private lateinit var viewModel: SubscriptionViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        return inflater.inflate(R.layout.fragment_subscription_choose, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObservers()

    }

    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) {
        subscriptionsList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(items, viewModel.initialSelectedSubscription) { plan ->

            if (!viewModel.isUserLogIn()){
                showLoginActivity(requireContext(),true)
                return@SubscriptionsAdapter
            }

            viewModel.apply {
                currentState
                activity?.let {
                    viewModel.sendClickOnSubscriptionPlan(plan.name)
                    setSelectedPlan(plan)
                    showSetVoucherState(
                        getProductId(),
                        requireContext(),
                        it.activityResultRegistry
                    )
                }
            }
        }
        subscriptionsList.adapter = adapter

        subscriptionsListRightArrow.setOnClickListener {
            val linearLayoutManager = (subscriptionsList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < adapter.itemCount.minus(
                    1
                )
            ) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        subscriptionsListLeftArrow.setOnClickListener {
            val linearLayoutManager = (subscriptionsList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1
                )
            }
        }
    }

    private fun initObservers() {
        viewModel.subscriptionPlans.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                if (viewModel.needObservePlans)
                    initSubscriptionList(plans.toMutableList())
        }
    }

}