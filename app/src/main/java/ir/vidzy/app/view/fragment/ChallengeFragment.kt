package ir.vidzy.app.view.fragment

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.view.*
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeBinding
import ir.vidzy.app.model.ChallengeBannerUiModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.activity.ChallengeActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.adapter.ChallengesListPagingAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.viewmodel.ChallengeTabViewModel
import ir.vidzy.domain.base.Error
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChallengeFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeFragment"

    private val vm: ChallengeTabViewModel by viewModels()
    private lateinit var binding: FragmentChallengeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentChallengeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObserver()
    }

    private fun initObserver() =
        with(binding) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    vm.challengeBanner.collect { banner -> initBannerImage(banner) }
                }
            }
        }

    private fun initView() =
        with(binding) {
            imgChallengeBanner.setOnClickListener { vm.clickOnChallengeBanner("bannerId") }
            lottieChallengeBanner.setOnClickListener { vm.clickOnChallengeBanner("bannerId") }

            initChallengesList()
        }

    private fun initBannerImage(banner: ChallengeBannerUiModel?) =
        with(binding) {
            val jsonAnimationHash = banner?.jsonAnimationHash?.takeIf { it.isNotBlank() }
            if (!jsonAnimationHash.isNullOrBlank()) {
                imgChallengeBanner.show()
                imgChallengeBanner.setImageResource(R.drawable.ic_image_placeholder)
                lottieChallengeBanner.show()
                lottieChallengeBanner.setFallbackResource(R.drawable.ic_image_placeholder)
                lottieChallengeBanner.setFailureListener {
                    imgChallengeBanner.setImageResource(R.drawable.ic_image_placeholder)
                    imgChallengeBanner.show()
                    lottieChallengeBanner.gone()
                }
                lottieChallengeBanner.removeAllAnimatorListeners()
                lottieChallengeBanner.addAnimatorListener(
                    object : AnimatorListenerAdapter() {
                        override fun onAnimationStart(animation: Animator) {
                            imgChallengeBanner.gone()
                        }
                    }
                )
                // lottieChallengeBanner.setAnimationFromUrl(createFileUrlFromHash(jsonAnimationHash))
                lottieChallengeBanner.setAnimationFromUrl(jsonAnimationHash)
                lottieChallengeBanner.playAnimation()
                return@with
            }

            lottieChallengeBanner.setFailureListener(null)
            lottieChallengeBanner.removeAllAnimatorListeners()
            lottieChallengeBanner.cancelAnimation()
            lottieChallengeBanner.gone()
            imgChallengeBanner.show()

            banner
                ?.imageHash
                ?.takeIf { it.isNotBlank() }
                ?.let { imageHash ->
                    imgChallengeBanner.loadImage(hash = createImageUrl(imageHash))
                } ?: imgChallengeBanner.setImageResource(R.drawable.ic_image_placeholder)
        }

    private fun initChallengesList() =
        with(binding) {
            val adapter =
                ChallengesListPagingAdapter(
                        recyclerView = rvChallengesList,
                        onClick = {
                            ChallengeActivity.showChallengeDetail(context, it)
                            vm.clickOnChallengeItem(it.entityId.toString())
                        },
                    )
                    .apply {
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
                                        },
                                    )
                                }
                            }
                        }
                    }

            rvChallengesList.adapter = adapter
            rvChallengesList.layoutManager =
                LinearLayoutManager(context, RecyclerView.VERTICAL, false)

            /** Header animation triggered by list scroll */
            rvChallengesList.addOnScrollListener(
                object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                        val offset = rv.computeVerticalScrollOffset()
                        imgChallengeBanner.translationY = -offset * 0.5f
                        lottieChallengeBanner.translationY = -offset * 0.5f
                        gradientView.translationY = -offset * 0.5f
                        imgChallengeBanner.alpha = 1f - (offset / 500f).coerceAtMost(1f)
                        lottieChallengeBanner.alpha = 1f - (offset / 500f).coerceAtMost(1f)
                        gradientView.alpha = 1f - (offset / 500f).coerceAtMost(1f)
                    }
                }
            )

            lifecycleScope.launch {
                vm.challengesList.collectLatest { pagingData -> adapter.submitData(pagingData) }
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
                onTryAgainAction = onTryAgainAction,
            )
        }
    }

    private fun showSeverErrorView(onTryAgainAction: () -> Unit) =
        with(binding) {
            challengeListNoData.setData(
                icon = R.drawable.bg_problem_purple,
                title = R.string.server_error_layout_description,
                buttonText = R.string.Button_retry_text,
                buttonClickListener = { onTryAgainAction() },
            )

            if (challengeListNoData.isFade()) {
                challengeListNoData.showWithAnimation()
            }
        }

    private fun hideNoDataView() =
        with(binding) {
            initBannerImage(vm.challengeBanner.value)
            rvChallengesList.show()
            challengeListNoData.fade()
        }

    private fun showNoDataView() =
        with(binding) {
            imgChallengeBanner.gone()
            lottieChallengeBanner.gone()
            rvChallengesList.gone()
            challengeListNoData.show()
        }
}
