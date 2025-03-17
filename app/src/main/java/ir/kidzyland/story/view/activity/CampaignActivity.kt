package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewOutlineProvider
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityCampaignBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.fragment.BaseFragment
import ir.kidzyland.story.view.fragment.CampaignGuidFragment
import ir.kidzyland.story.view.fragment.CampaignListFragment
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.showFragment
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.CampaignViewModel

@AndroidEntryPoint
class CampaignActivity : BaseActivity() {

    override fun activityName(): String = "CampaignActivity"

    companion object {
        fun showCampaign(context: Context) {
            context.startActivity(Intent(context, CampaignActivity::class.java))
        }
    }

    private lateinit var binding: ActivityCampaignBinding
    private val viewModel: CampaignViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCampaignBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
        loadData()
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
    }

    private fun handleBackPressed() {
        if (viewModel.isLisState()) {
            viewModel.showGuid()
        } else {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = MusicManager.getInstance().isMute

        if (applicationContext.isMyServiceRunning(
                MediaPlaybackService::class.java
            )
        ) {
            MusicManager.getInstance().muteMusic()
        }

        if (viewModel.isLisState())
            viewModel.campaignTagTreeId?.let {
                viewModel.getUserStoryStatics(it)
            }

        viewModel.sendScreenViewEvent(activityName())
    }

    private fun loadData() {
        if (viewModel.isLisState()) {
            viewModel.getUserStoryStatics(viewModel.campaignTagTreeId)
        } else {
            viewModel.getGuid()
        }
    }

    private fun initViews() {
        setupBlurView()

        binding.btnBack.setStoryClickListener {
            handleBackPressed()
        }
    }

    private fun setupBlurView() {
        binding.apply {
            blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            blurView.clipToOutline = true
            blurView.setupWith(campaignParent)
                .setBlurAlgorithm(RenderScriptBlur(this@CampaignActivity))
                .setBlurRadius(4f)
                .setBlurEnabled(false)
                .setBlurAutoUpdate(true)
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            hideNoData()
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        viewModel.currentState.observe(this) { state ->
            when (state) {
                CampaignViewModel.CampaignState.GUID -> showGuidFragment()
                CampaignViewModel.CampaignState.LIST -> showCampaignListFragment()
                else -> {}
            }
        }

//        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
//            if (notLoggedIn) {
//                viewModel.showList()
//
//            } else {
//                showLoginActivity(
//                    true,
//                    notLoginText = getString(R.string.dialog_campaign_login)
//                )
//            }
//        }

        viewModel.campaignEmptyStateCause.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showInternetError()
                EmptyStateCause.Data -> Toaster.error(
                    this,
                    getString(R.string.error_no_story_found_for_this_category) // todo error text
                )

                EmptyStateCause.None -> hideNoData()
                else -> showServerError()
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }
    }

    private fun showGuidFragment() {
        showFragment(
            CampaignGuidFragment().setInitialData(
                campaignGuidDescription = viewModel.campaignDescription,
                campaignButtonText = viewModel.campaignButtonTitle,
                onConfirm = {

                    if (viewModel.isUserLogin()) {
                        viewModel.showList()

                    } else {
                        Toaster.message(this@CampaignActivity, R.string.dialog_campaign_login)
                        LoginActivity.openActivityForCampaign(this@CampaignActivity, hideFreePlayButton = true)
                    }
                }
            )
        )
    }

    private fun showCampaignListFragment() {
        showFragment(
            CampaignListFragment().setInitialData(
                viewModel.campaignTitle,
                viewModel.userStoryDoneCount,
                viewModel.userStoryDoneListIds,
                viewModel.storyDoubleDialogShowedList,
                viewModel.campaignStories,
                viewModel.doneStoryEntityId,
                onDoublePlay = { showDoublePlayDialog() },
                onCampaignDone = { showCampaignDoneDialog() },
                onLoadMoreStories = { viewModel.getAllCampaignStories() },
            )
        )
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.contentFrame, false)
    }

    private fun hideLoading() {
        binding.loading.stop()
    }

    private fun showLoading() {
        binding.loading.start()
    }

    private fun showDoublePlayDialog() {
        DialogManager.showCampaignDoubleWarningDialog(
            this,
            getString(R.string.dialog_campaign_warning_title),
            getString(R.string.dialog_campaign_warning_description),
            onDismiss = {
            },
            true,
        )
    }

    private fun showCampaignDoneDialog() {
        if (!viewModel.campaignDoneShowed){
            viewModel.campaignDoneShowed = true

            DialogManager.showCampaignDoneDialog(
                this,
                getString(R.string.dialog_campaign_done_title),
                getString(R.string.dialog_campaign_done_description),
                onDismiss = {
                },
                true,
            )
        }
    }

    private fun showInternetError() {
        binding.storyListNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network_try_again,
            R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
    }

    private fun showServerError() {
        binding.storyListNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            hideNoData()
            loadData()
        }
        binding.storyListNoData.show()
    }

    private fun hideNoData() {
        binding.storyListNoData.gone()
    }
}
