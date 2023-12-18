package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.relativeDateSubscription
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.viewmodel.SubscriptionViewModel
import kotlinx.android.synthetic.main.fragment_subscription_premium_services.btnShowSubscription
import kotlinx.android.synthetic.main.fragment_subscription_premium_services.subTitle
import kotlinx.android.synthetic.main.fragment_subscription_premium_services.title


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

    fun initViews() {

        btnShowSubscription.setVidzyClickListener {
            viewModel.apply {
                viewModel.sendClickOnSeeSubscriptionsList()
                showSelectPlanState()
            }
        }
    }

    fun initObservers() {

        viewModel.subscriptionTimeEnds.observe(viewLifecycleOwner) {
            if (viewModel.hasSubscription()){
                changeSubscriptionStatus(it)
            }else{
                subTitle.text =
                    "در غیر این صورت می تونی روزانه به صورت رایگان ${viewModel.getAllowedEpisodeNumber()} قسمت از مجموعه ها و ${viewModel.getAllowedWatchTimeFilm()} دقیقه فیلم سینمایی ببینی"
                btnShowSubscription.show()
            }
        }

    }

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            title.text = getString(R.string.subscription_premium_service_has_subscription_title)
            btnShowSubscription.gone()

            subTitle.text = timeLeft(
                (timeEnd - System.currentTimeMillis()) / 1000
            )
        } else {
            subTitle.text = getString(R.string.profile_you_have_subscription)
            btnShowSubscription.gone()
        }
    }

    private fun timeLeft(secondsLeft: Long): String =
        getString(
            R.string.subscription_time_left, requireContext().relativeDateSubscription(secondsLeft)
        )


    override fun onDestroy() {
        super.onDestroy()
    }
}