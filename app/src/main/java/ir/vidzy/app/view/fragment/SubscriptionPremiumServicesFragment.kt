package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_premium_services.btnShowSubscription
import kotlinx.android.synthetic.main.fragment_subscription_premium_services.subTitle


class SubscriptionPremiumServicesFragment : BaseFragment() {

    private lateinit var viewModel: SubscriptionViewModel

    override fun fragmentTag(): String {
        return "SubscriptionPremiumServicesFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        viewModel = ViewModelProvider(requireActivity()).get(SubscriptionViewModel::class.java)
        return inflater.inflate(R.layout.fragment_subscription_premium_services, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    fun initViews(){
        subTitle.text =
            "می تونی روزانه به صورت رایگان ${viewModel.getAllowedEpisodeNumber()} قسمت از مجموعه ها و ${viewModel.getAllowedWatchTimeFilm()} دقیقه فیلم سینمایی ببینی"

        btnShowSubscription.setVidzyClickListener {
            viewModel.apply {
                viewModel.sendClickOnSeeSubscriptionsList()
                showSelectPlanState()
            }
        }
    }
    fun initObservers() {
        viewModel.hasSubscription.observe(this) { hasSubscription ->
            if (hasSubscription)
                btnShowSubscription.gone()
            else
                btnShowSubscription.show()
        }

    }

    override fun onDestroy() {
        super.onDestroy()
    }
}