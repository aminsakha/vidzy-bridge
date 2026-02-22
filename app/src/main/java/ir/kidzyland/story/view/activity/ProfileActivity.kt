@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.children
import androidx.lifecycle.asLiveData
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityProfileBinding
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.downloader.DownloadMetadata
import ir.kidzyland.story.util.downloader.getProgressPercent
import ir.kidzyland.story.view.adapter.ProfileDownloadedStoriesAdapter
import ir.kidzyland.story.view.adapter.ProfileGridFavListAdapter
import ir.kidzyland.story.view.adapter.SwitchChildrenAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.UiState
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadCircleImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.toEditable
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.ProfileViewModel

@AndroidEntryPoint
class ProfileActivity : BaseActivity() {

    override fun activityName(): String = "ProfileActivity"

    private lateinit var binding: ActivityProfileBinding

    companion object {
        const val EXTRA_PROFILE_LISTS_CHANGED = "extra_profile_lists_changed"
        const val EXTRA_CHANGED_SECTION = "extra_changed_section"
        const val EXTRA_SCROLL_TO_DOWNLOADS = "extra_scroll_to_downloads"
        const val SECTION_DOWNLOADS = "downloads"
        const val SECTION_FAVOURITES = "favourites"

        fun showProfile(context: Context, scrollToDownloads: Boolean = false) {
            val intent =
                Intent(context, ProfileActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                    if (scrollToDownloads) {
                        putExtra(EXTRA_SCROLL_TO_DOWNLOADS, true)
                    }
                }
            context.startActivity(intent)
        }
    }

    private val viewModel: ProfileViewModel by viewModels()

    private val rowItemCount by lazy { resources.getInteger(R.integer.profile_row_item_count) }

    private lateinit var downloadsLauncher: ActivityResultLauncher<Intent>
    private lateinit var favouritesLauncher: ActivityResultLauncher<Intent>
    private var shouldScrollToDownloads = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initLaunchers()
        initViews()
        initObservers()
        handleScrollToDownloadsIfNeeded()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleScrollToDownloadsIfNeeded()
    }

    private fun initLaunchers() {
        downloadsLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (
                    result.resultCode == RESULT_OK &&
                        result.data?.getBooleanExtra(EXTRA_PROFILE_LISTS_CHANGED, false) == true
                ) {
                    val section =
                        result.data?.getStringExtra(EXTRA_CHANGED_SECTION) ?: SECTION_DOWNLOADS
                    AppLog.d("${SECTION_DOWNLOADS} =>> result received, refreshing $section")
                    handleRefreshForSection(section)
                }
            }

        favouritesLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (
                    result.resultCode == RESULT_OK &&
                        result.data?.getBooleanExtra(EXTRA_PROFILE_LISTS_CHANGED, false) == true
                ) {
                    val section =
                        result.data?.getStringExtra(EXTRA_CHANGED_SECTION) ?: SECTION_FAVOURITES
                    AppLog.d("${SECTION_FAVOURITES} =>> result received, refreshing $section")
                    handleRefreshForSection(section)
                }
            }
    }

    private fun handleRefreshForSection(section: String) {
        when (section) {
            SECTION_FAVOURITES -> viewModel.getFavouriteStories()
            SECTION_DOWNLOADS -> viewModel.refreshDownloadedStories()
            else -> {
                viewModel.getFavouriteStories()
                viewModel.refreshDownloadedStories()
            }
        }
    }

    private fun initViews() =
        with(binding) {
            initFavouritesViews()

            btnLogout.setStoryClickListener { showConfirmLogoutDialog() }

            btnBack.setStoryClickListener { onBackPressed() }

            btnSetting.setStoryClickListener { SettingActivity.showSetting(this@ProfileActivity) }

            listOf(moreChildrenIcon, moreChildrenTextView).forEach { item ->
                item.setStoryClickListener {
                    viewModel.clickOnSwitchAccountEvent()
                    handleMoreChildrenViewState()
                }
            }

            listOf(moreFavouritesIcon, moreFavouritesTextView).forEach { view ->
                view.setStoryClickListener { showFavouritesActivity() }
            }

            listOf(moreDownloadsIcon, moreDownloadsTextView).forEach { view ->
                view.setStoryClickListener { showDownloadsActivity() }
            }

            listOf(tryAgainTextView, tryAgainButton).forEach { view ->
                view.setStoryClickListener { viewModel.getFavouriteStories() }
            }
        }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.dialog_logout_message),
            onPositive = { viewModel.logout() },
            onNegative = {
                // just dismiss dialog, do nothing
            },
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun initObservers() {

        viewModel.isNightMode.observe(this) { nightMode ->
            binding.root.background =
                if (nightMode) getDrawable(R.drawable.bg_profile_night)
                else getDrawable(R.drawable.bg_profile_day)
        }

        viewModel.pageState.observe(this) { pageState ->
            when (pageState) {
                ProfileViewModel.ProfileState.LOADING -> {
                    showLoadingDialog()
                }

                ProfileViewModel.ProfileState.NOT_LOGIN -> {
                    hideLoadingDialog()
                    showLoginActivity(showToast = true)
                }

                ProfileViewModel.ProfileState.CHILD_LOGIN -> {
                    hideLoadingDialog()
                    initChildrenData()
                }

                ProfileViewModel.ProfileState.PARENT_LOGIN -> {
                    hideLoadingDialog()
                    initParentData()
                }

                ProfileViewModel.ProfileState.NOT_LOADING -> {
                    hideLoadingDialog()
                }
            }
        }

        viewModel.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        viewModel.errorEvent.observe(this) { error -> error.showToast(this) }

        viewModel.loading.observe(this) { loading ->
            if (loading) showLoadingDialog() else hideLoadingDialog()
        }

        viewModel.childrenIsLoading.observe(this) {
            if (it) binding.childrenLoading.show() else binding.childrenLoading.gone()
        }

        viewModel.authorizedChildrenList.observe(this) { initAuthorizedChildrenList(it) }

        viewModel.emptyNameError.observe(this) { emptyNameError ->
            if (emptyNameError) {
                YoYo.with(Techniques.Shake).duration(700).playOn(binding.usernameTextView)
                Toaster.message(this, getString(R.string.activity_profile_enter_name))
                viewModel.emptyNameError.value = false
            }
        }

        viewModel.zeroAgeError.observe(this) { zeroAgeError ->
            if (zeroAgeError) {
                Toaster.message(this, getString(R.string.activity_profile_enter_age))
                viewModel.zeroAgeError.value = false
            }
        }

        viewModel.profileNoDataViewStateCause.observe(this) { state ->
            when (state) {
                EmptyStateCauseUiModel.Internet ->
                    showInternetError {
                        viewModel.profileNoDataViewStateCause.value = EmptyStateCauseUiModel.None
                        viewModel.getChildProfile()
                    }

                EmptyStateCauseUiModel.Server ->
                    showServerError {
                        viewModel.profileNoDataViewStateCause.value = EmptyStateCauseUiModel.None
                        viewModel.getChildProfile()
                    }

                else -> hideNoData()
            }
        }

        viewModel.closeProfileActivity.observe(this) { dismiss ->
            if (dismiss) {
                super.onBackPressed()
            }
        }

        viewModel.name.observe(this) { name ->
            name?.let { binding.usernameTextView.text = name.toEditable() }
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.userSwitched.observe(this) {
            if (it) {
                handleUserSwitchedChild()
            }
        }

        viewModel.favouritesState.asLiveData().observe(this) { state ->
            when (state) {
                is UiState.Data<*> -> {
                    state.getDataOrNull()?.let { handleFavouritesData(it.toMutableList()) }
                    maybeScrollToDownloads()
                }

                is UiState.Error -> {
                    hideLoadingDialog()
                    handleFavouritesErrorView()
                    state.getErrorEventOrNull()?.showToast(this)
                    maybeScrollToDownloads()
                }

                UiState.Loading -> {
                    if (!hasFavouritesData()) {
                        binding.mainRoot.gone()
                        showLoadingDialog()
                    }
                }

                UiState.NotLoading -> {
                    if (!hasFavouritesData()) {
                        binding.mainRoot.show()
                    }
                    hideLoadingDialog()
                    maybeScrollToDownloads()
                }
            }
        }

        viewModel.storyModelUnFaved.observe(this) { handleUnFavOneStoryModel(it) }

        viewModel.downloadsState.asLiveData().observe(this) { state ->
            when (state) {
                is UiState.Data<*> -> {
                    binding.mainRoot.show()
                    hideLoadingDialog()
                    state.getDataOrNull()?.let { handleDownloadsData(it.toMutableList()) }
                    maybeScrollToDownloads()
                }

                is UiState.Error -> {
                    binding.mainRoot.show()
                    hideLoadingDialog()
                    if (state.error is Error.EmptyResult) showEmptyDownloadsState()
                    else state.getErrorEventOrNull()?.showToast(this)
                }

                UiState.Loading -> {
                    if (!hasDownloadsData()) {
                        binding.mainRoot.gone()
                        showLoadingDialog()
                    }
                }

                UiState.NotLoading -> {
                    if (!hasDownloadsData()) {
                        binding.mainRoot.show()
                    }
                    hideLoadingDialog()
                }

                else -> {}
            }
        }

        viewModel.downloadingStory.observe(this) { download -> handleDownloadingStory(download) }
    }

    private fun handleScrollToDownloadsIfNeeded() {
        shouldScrollToDownloads = intent.getBooleanExtra(EXTRA_SCROLL_TO_DOWNLOADS, false)
        if (!shouldScrollToDownloads) return
        intent.putExtra(EXTRA_SCROLL_TO_DOWNLOADS, false)
        maybeScrollToDownloads()
    }

    private fun maybeScrollToDownloads() {
        if (!shouldScrollToDownloads) return
        val scrollView = binding.root
        scrollView.post {
            if (!shouldScrollToDownloads) return@post
            if (!scrollView.canScrollVertically(1)) return@post
            val targetTop = binding.downloadsIcon.top
            if (targetTop <= 0) return@post
            scrollView.smoothScrollTo(0, targetTop)
            shouldScrollToDownloads = false
        }
    }

    override fun onResume() {
        super.onResume()

        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
        viewModel.refreshDownloadedStories()
    }

    /** children info */
    private fun handleMoreChildrenViewState() =
        with(binding) {
            if (!viewModel.isChildrenHolderClose()) {
                viewModel.setChildrenHolderState(shouldClose = true)
                return@with
            }

            viewModel.getAuthorizedChildren()
            viewModel.authorizedChildrenHolderIsClosed.observe(this@ProfileActivity) {
                if (it) {
                    emptyChildrenTextView.animate().alpha(0f).setDuration(500).withEndAction {
                        emptyChildrenTextView.text = ""
                        emptyChildrenTextView.gone()
                        moreChildrenIcon.rotation = 180f
                    }

                    childrenListRecyclerview.animate().alpha(0f).setDuration(500).withEndAction {
                        childrenListRecyclerview.children.forEach { item -> item.gone() }
                        childrenListRecyclerview.gone()
                        moreChildrenIcon.rotation = 180f
                    }
                } else {
                    childrenListRecyclerview.children.forEach { item -> item.show() }
                    moreChildrenIcon.rotation = 0f
                }
            }
        }

    private fun initChildrenData() =
        with(binding) {
            moreChildrenGroup.show()
            childrenAvatarHolder.show()
            userAvatar.loadCircleImage(
                imageUrl = viewModel.getUserAvatar(),
                placeholder = R.drawable.ic_placeholder_avatar,
            )
            usernameTextView.text = buildString {
                append(viewModel.getUserName())
                append("      ")
                append(viewModel.getUserAge().toString())
                append(getString(R.string.activity_profile_age_prefix))
            }
        }

    private fun initParentData() =
        with(binding) {
            childrenAvatarHolder.hide()
            moreChildrenGroup.gone()
            usernameTextView.text =
                getString(R.string.activity_profile_number, viewModel.getUserPhoneNumber())

            // change constraint of usernameTextView programmatically
            if (binding.usernameTextView.layoutParams is ConstraintLayout.LayoutParams) {
                val params = binding.usernameTextView.layoutParams as ConstraintLayout.LayoutParams
                params.rightToLeft = ConstraintLayout.LayoutParams.UNSET
                params.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                params.leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                binding.usernameTextView.layoutParams = params
            }
        }

    private fun initAuthorizedChildrenList(authorizedChildren: List<UserUiModel>) =
        with(binding) {
            if (authorizedChildren.isEmpty()) {
                emptyChildrenTextView.show()
                emptyChildrenTextView.text =
                    getString(R.string.activity_profile_no_other_authorized_children)
                childrenListRecyclerview.gone()
            } else {
                emptyChildrenTextView.gone()
                childrenListRecyclerview.show()
                childrenListRecyclerview.layoutManager =
                    RtlGridLayoutManager(this@ProfileActivity, 2)
                val dependentUsersAdapter =
                    SwitchChildrenAdapter(authorizedChildren.toMutableList()) { user ->
                        showSwitchAccountDialog(user.ssoId, user.name ?: "")
                    }
                childrenListRecyclerview.adapter = dependentUsersAdapter
            }
        }

    private fun showSwitchAccountDialog(ssoId: Long, childName: String) {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.profile_activity_switch_confirm, childName),
            onNegative = {},
            onPositive = { viewModel.switchAuthorizedChild(ssoId) },
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun handleUserSwitchedChild() =
        with(binding) {
            childrenListRecyclerview.gone()
            emptyChildrenTextView.gone()
            moreChildrenIcon.rotation = 0f
            (childrenListRecyclerview.adapter as SwitchChildrenAdapter).clear()
        }

    /** Error in ui */
    private fun showInternetError(action: () -> Unit) {
        binding.childProfileNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry,
        ) {
            binding.childProfileNoData.gone()
            action()
        }
        binding.childProfileNoData.show()
    }

    private fun showServerError(action: () -> Unit) {
        binding.childProfileNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry,
        ) {
            binding.childProfileNoData.gone()
            action()
        }
        binding.childProfileNoData.show()
    }

    private fun hideNoData() {
        binding.childProfileNoData.gone()
    }

    /** favourites */
    private fun initFavouritesViews() =
        with(binding) {
            val layoutManager =
                LinearLayoutManager(this@ProfileActivity, LinearLayoutManager.HORIZONTAL, true)
            favouritesRecyclerView.layoutManager = layoutManager
            favouritesRecyclerView.itemAnimator =
                DefaultItemAnimator().apply { supportsChangeAnimations = false }
            favouritesRecyclerView.setHasFixedSize(true)
            favouritesRecyclerView.post {
                favouritesRecyclerView.adapter =
                    ProfileGridFavListAdapter(
                        arrayListOf(),
                        onClick = { story ->
                            StoryDetailsActivity.showStory(
                                this@ProfileActivity,
                                story.entityId,
                                EventManager.StoryStationType.FROM_FAV_ACTIVITY,
                            )
                        },
                        totalSlots = rowItemCount,
                        onUnFavClick = {
                            showDeleteConfirmationDialog(it) { viewModel.unFaveStory(it) }
                        },
                    )
            }
        }

    private fun showFavouritesActivity() {
        favouritesLauncher.launch(Intent(this, FavouritesActivity::class.java))
    }

    private fun handleFavouritesData(stories: MutableList<StoryUiModel>) =
        with(binding) {
            favouritesTryAgainGroup.gone()

            if (stories.isEmpty()) {
                (favouritesRecyclerView.adapter as? ProfileGridFavListAdapter)?.clear()
                moreFavouritesIcon.gone()
                moreFavouritesTextView.gone()
                favouritesRecyclerView.fade()
                noFavouritesImageView.show()
                return@with
            }

            // decide about 'more items' button visibility
            if (stories.size < rowItemCount) {
                moreFavouritesIcon.gone()
                moreFavouritesTextView.gone()
            } else {
                moreFavouritesIcon.show()
                moreFavouritesTextView.show()
            }

            favouritesRecyclerView.adapter?.let {
                (it as ProfileGridFavListAdapter).clear()
                (it as ProfileGridFavListAdapter).addAll(stories)
            }
        }

    private fun handleFavouritesErrorView() =
        with(binding) {
            noFavouritesImageView.gone()
            favouritesRecyclerView.fade()
            favouritesTryAgainGroup.show()
        }

    private fun handleUnFavOneStoryModel(storyModel: StoryUiModel) {
        (binding.favouritesRecyclerView.adapter as ProfileGridFavListAdapter).remove(storyModel)
        if (
            (binding.favouritesRecyclerView.adapter as ProfileGridFavListAdapter).allItems.isEmpty()
        )
            handleFavouritesData(arrayListOf())
    }

    private fun hasFavouritesData(): Boolean =
        (binding.favouritesRecyclerView.adapter as? ProfileGridFavListAdapter)
            ?.allItems
            ?.isNotEmpty() == true

    private fun hasDownloadsData(): Boolean =
        (binding.downloadsRecyclerView.adapter as? ProfileDownloadedStoriesAdapter)
            ?.getStories()
            ?.isNotEmpty() == true

    /** download */
    @OptIn(UnstableApi::class)
    private fun handleDownloadingStory(download: Download) {
        var position: Int? = null
        val downloadAdapter =
            binding.downloadsRecyclerView.adapter as? ProfileDownloadedStoriesAdapter ?: return
        val metadata = DownloadMetadata.fromRequestData(download.request.data) ?: return
        val entityId = metadata.entityId
        for (i in 0 until downloadAdapter.getStories().size) {
            if (downloadAdapter.getStories()[i].entityId == entityId) {
                position = i
            }
        }

        position?.let {
            val percent = download.getProgressPercent() ?: return@let
            updateRecyclerAdapter(it, percent)
        }
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent)
    }

    private fun getRecyclerViewHolder(
        position: Int
    ): ProfileDownloadedStoriesAdapter.DownloadListViewHolder? {
        val holder = binding.downloadsRecyclerView.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as ProfileDownloadedStoriesAdapter.DownloadListViewHolder
        else null
    }

    private fun showDeleteConfirmationDialog(
        story: StoryUiModel,
        onDeleteConfirmed: () -> Unit = { viewModel.deleteDownloadedStory(story) },
    ) {
        DialogManager.showConfirmationDialog(
            context = this@ProfileActivity,
            message = resources.getString(R.string.delete_story),
            onPositive = { onDeleteConfirmed() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun showDownloadsActivity() {
        downloadsLauncher.launch(Intent(this, DownloadActivity::class.java))
    }

    private fun handleDownloadsData(stories: MutableList<StoryUiModel>) =
        with(binding) {
            if (stories.isEmpty()) {
                // Handle empty state
                (downloadsRecyclerView.adapter as? ProfileDownloadedStoriesAdapter)?.replaceItems(
                    emptyList()
                )
                showEmptyDownloadsState()
                return@with
            }

            noDownloadsImageView.gone()
            downloadsRecyclerView.show()
            downloadsRecyclerView.unFade()

            // Show/hide "more downloads" indicator based on item count
            if (stories.size < rowItemCount) {
                moreDownloadsGroup.gone()
            } else {
                moreDownloadsGroup.show()
            }

            if (downloadsRecyclerView.layoutManager == null) {
                initDownloadsRecyclerView()
            }

            crossFadeDownloadsList {
                downloadsRecyclerView.adapter?.let {
                    (it as ProfileDownloadedStoriesAdapter).replaceItems(stories)
                }
                    ?: run {
                        downloadsRecyclerView.adapter =
                            ProfileDownloadedStoriesAdapter(
                                objects = stories,
                                onClick = { story ->
                                    StoryDetailsActivity.showStory(
                                        this@ProfileActivity,
                                        story,
                                        storyStationType =
                                            EventManager.StoryStationType.FROM_DOWNLOAD_ACTIVITY,
                                        submitted = story.submitted,
                                    )
                                },
                                onDeleteClicked = { story -> showDeleteConfirmationDialog(story) },
                                onPauseDownloadClicked = { story -> pauseDownloadingStory(story) },
                                onResumeDownloadClicked = { story -> resumePausedStory(story) },
                                totalSlots = rowItemCount,
                            )
                    }
            }
        }

    private fun initDownloadsRecyclerView() =
        with(binding) {
            val layoutManager =
                LinearLayoutManager(this@ProfileActivity, LinearLayoutManager.HORIZONTAL, true)
            downloadsRecyclerView.layoutManager = layoutManager
            downloadsRecyclerView.itemAnimator =
                DefaultItemAnimator().apply { supportsChangeAnimations = false }
            downloadsRecyclerView.setHasFixedSize(true)
        }

    private fun crossFadeDownloadsList(updateAction: () -> Unit) {
        val list = binding.downloadsRecyclerView
        list.animate().cancel()
        list
            .animate()
            .alpha(0f)
            .setDuration(120)
            .withEndAction {
                updateAction()
                maybeScrollToDownloads()
                list.animate().alpha(1f).setDuration(120).start()
            }
            .start()
    }

    private fun showEmptyDownloadsState() =
        with(binding) {
            moreDownloadsIcon.gone()
            moreDownloadsTextView.gone()
            (downloadsRecyclerView.adapter as? ProfileDownloadedStoriesAdapter)?.replaceItems(
                emptyList()
            )
            downloadsRecyclerView.gone()
            downloadsRecyclerView.unFade()
            noDownloadsImageView.show()
        }

    private fun resumePausedStory(storyModel: StoryUiModel) {
        Toaster.message(this, R.string.single_download_is_started)
        viewModel.resumeDownload(storyModel)
    }

    private fun pauseDownloadingStory(storyModel: StoryUiModel) {
        viewModel.pauseDownload(storyModel)
    }
}
