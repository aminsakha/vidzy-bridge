package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeBinding
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isFade
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.activity.ChallengeActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.adapter.ChallengesListPagingAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.ChallengeTabViewModel
import ir.vidzy.domain.base.Error
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChallengeFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeFragment"
    private val vm: ChallengeTabViewModel by viewModels()
    private lateinit var binding: FragmentChallengeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChallengeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObserver()
    }

    private fun initObserver() = with(binding) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.challengeBanner
                    .drop(1)
                    .collect { image ->
                        initBannerImage(image)
                    }
            }
        }
    }

    private fun initView() = with(binding) {

        imgChallengeBanner.setOnClickListener {
            vm.clickOnChallengeBanner("bannerId")
        }

        initChallengesList()
    }

    private fun initBannerImage(image: String?) = with(binding) {
        image?.let {
            imgChallengeBanner.loadImage(
                hash = image
            )
        } ?: run {
            imgChallengeBanner.setImageResource(R.drawable.ic_image_placeholder)
        }
    }

    private fun initChallengesList() = with(binding) {

        val adapter = ChallengesListPagingAdapter(
            recyclerView = rvChallengesList, onClick = {
                ChallengeActivity.showChallengeDetail(context, it)
                vm.clickOnChallengeItem(it.entityId.toString())
            }).apply {
            loadStateListener {
                when (val refreshState = it.refresh) {
                    is LoadState.Loading -> {}

                    is LoadState.NotLoading -> {}

                    is LoadState.Error -> {
                        showNoDataView()
                        handleNoData(
                            refreshState = refreshState,
                            onTryAgainAction = {
                                hideNoDataView()
                                retry()
                            }
                        )
                    }
                }
            }
        }

        rvChallengesList.adapter = adapter
        rvChallengesList.layoutManager =
            LinearLayoutManager(context, RecyclerView.VERTICAL, false)

        /** Header animation triggered by list scroll */
        rvChallengesList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                val offset = rv.computeVerticalScrollOffset()
                imgChallengeBanner.translationY = -offset * 0.5f
                gradientView.translationY = -offset * 0.5f
                imgChallengeBanner.alpha = 1f - (offset / 500f).coerceAtMost(1f)
                gradientView.alpha = 1f - (offset / 500f).coerceAtMost(1f)
            }
        })


        lifecycleScope.launch {
            vm.challengesList.collectLatest { pagingData ->
                adapter.submitData(pagingData)
            }
        }

    }

    private fun handleNoData(refreshState: LoadState.Error, onTryAgainAction: () -> Unit) =
        with(binding) {
            when (refreshState.error) {
                is Error.Internet -> showOfflineDialog(onTryAgainAction = onTryAgainAction)
                else -> showSeverErrorView(onTryAgainAction = onTryAgainAction)
            }
        }

    private fun showOfflineDialog(onTryAgainAction: () -> Unit) {
        activity?.let {
            DialogManager.showOfflineDialog(
                it,
                onDownloadsAction = { MainActivity.showDownloadPage(it) },
                onTryAgainAction = onTryAgainAction
            )
        }
    }

    private fun showSeverErrorView(onTryAgainAction: () -> Unit) = with(binding) {
        challengeListNoData.setData(
            icon = R.drawable.bg_problem_purple,
            title = R.string.server_error_layout_description,
            buttonText = R.string.Button_retry_text,
            buttonClickListener = { onTryAgainAction() }
        )

        if (challengeListNoData.isFade()) {
            challengeListNoData.showWithAnimation()
        }
    }

    private fun hideNoDataView() = with(binding) {
        imgChallengeBanner.show()
        rvChallengesList.show()
        challengeListNoData.fade()
    }

    private fun showNoDataView() = with(binding) {
        imgChallengeBanner.gone()
        rvChallengesList.gone()
        challengeListNoData.show()
    }

    override fun onResume() {
        super.onResume()
        vm.onLaunch()
    }

}