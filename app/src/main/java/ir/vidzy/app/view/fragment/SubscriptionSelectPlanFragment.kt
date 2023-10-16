package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.app.view.adapter.SubscriptionsAdapter
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_choose.btnDeleteVoucher
import kotlinx.android.synthetic.main.fragment_subscription_choose.btnSetVoucher
import kotlinx.android.synthetic.main.fragment_subscription_choose.edtVoucher
import kotlinx.android.synthetic.main.fragment_subscription_choose.subscriptionsList
import kotlinx.android.synthetic.main.fragment_subscription_choose.subscriptionsListLeftArrow
import kotlinx.android.synthetic.main.fragment_subscription_choose.subscriptionsListRightArrow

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

        initViews()
        initObservers()

    }

    private fun initViews() {

        btnDeleteVoucher.setVidzyClickListener {
            edtVoucher.text.clear()
            viewModel.setVoucherFlag(false)
            viewModel.subscriptionPlans.value = viewModel.subscriptionPlans.value
        }

        edtVoucher.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                viewModel.setVoucherFlag(false)
            }

        })

        btnSetVoucher.setVidzyClickListener {
            if (BuildConfig.FLAVOR == SubscriptionActivity.MYKET_VERSION)
                context?.let {
                    Toaster.message(
                        it,
                        messageRes = R.string.subscription_do_not_use_myket_market,
                        Toast.LENGTH_LONG,
                        false
                    )
                }
            else
                viewModel.checkVoucher(edtVoucher.text.toString())
        }
    }

    private fun initSubscriptionList(items: MutableList<SubscriptionModel>) {
        subscriptionsList.layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        subscriptionsList.itemAnimator = null
        val adapter = SubscriptionsAdapter(
            items,
            viewModel.initialSelectedSubscription,
            onItemSelected = { plan ->

                if (!viewModel.isUserLogIn()) {
                    showLoginActivity(requireContext(), true)
                    return@SubscriptionsAdapter
                }

                viewModel.apply {
                    currentState
                    activity?.let {
                        viewModel.sendClickOnSubscriptionPlan(plan.name)
                        setSelectedPlan(plan.id)
                        showSetVoucherState(
                            getProductId(),
                            requireContext(),
                            it.activityResultRegistry
                        )
                    }
                }
            }) {
            viewModel.selectedBackgroundColor = it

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

    private fun changeVoucherButtonsState(isSet: Boolean) {
        if (isSet) {
            btnSetVoucher.gone()
            btnDeleteVoucher.show()
        } else {
            btnDeleteVoucher.gone()
            btnSetVoucher.show()
        }
    }

    private fun initObservers() {

        viewModel.voucherIsSet.observe(viewLifecycleOwner) { pricesChanged ->
            changeVoucherButtonsState(pricesChanged)
        }

        viewModel.subscriptionPlans.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                if (viewModel.needObservePlans) {
                    initSubscriptionList(plans.toMutableList())
                    changeVoucherButtonsState(false)
                }
        }

        viewModel.subscriptionPlansAfterVoucher.observe(viewLifecycleOwner) { plans ->
            if (plans.isNotEmpty())
                initSubscriptionList(plans.toMutableList())
        }
    }
}