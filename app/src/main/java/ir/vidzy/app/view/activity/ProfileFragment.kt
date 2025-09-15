package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentProfileBinding
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.extension.callToNumber
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.topToBottomOf
import ir.vidzy.app.view.adapter.FavouritesVideoAdapter
import ir.vidzy.app.view.adapter.SwitchChildrenAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.ProfileViewModel
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class ProfileFragment : BaseFragment() {


    override fun fragmentTag(): String = "ProfileFragment"


    private var loadingDialog: DialogFragment? = null
    private val viewModel: ProfileViewModel by viewModels()

    private lateinit var binding: FragmentProfileBinding

    var zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    private lateinit var userSwitched: () -> Unit


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    fun setValues(
        zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean>,
        userSwitched: () -> Unit
    ): ProfileFragment {
        this.zypodCollaborationSubscriptionActivated = zypodCollaborationSubscriptionActivated
        this.userSwitched = userSwitched
        return this
    }

    override fun onResume() {
        super.onResume()
        viewModel.getChildProfile()
        viewModel.updateActiveSubscriptionStatus()
        viewModel.initializeBackgroundMusicState(context)
        viewModel.getFavourites()
    }


    private fun initViews() = with(binding) {

        // init recycler view
        initFavoriteList()


        withoutSubscriptionLayout.purchaseHistoryTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        withoutSubscriptionLayout.moreSubscriptionTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        withoutSubscriptionLayout.moreSubscriptionItemsButton.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        withSubscriptionLayout.moreSubscriptionTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        withSubscriptionLayout.purchaseHistoryTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        withSubscriptionLayout.moreSubscriptionItemsButton.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        moreOptionButton.setVidzyClickListener {
            viewModel.clickOnMenuProfileEvent()
            showMoreOptionsDialog()
        }

        withoutSubscriptionLayout.btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            showSubscriptionActivity()
        }

        btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        // toggle bg song
        playMuteMusic.setVidzyClickListener {
            viewModel.toggleMainIntro()
        }

        supportBtn.gone()
        supportImage.gone()
        supportBtn.setVidzyClickListener {
            showSupportLogin()
        }

        btnSetting.setVidzyClickListener {
            viewModel.sendClickOnSetting()
            showSettingActivity()
        }

        moreItemTextView.setVidzyClickListener {
            showFavouritesActivity()
        }

        moreFavItemsButton.setVidzyClickListener {
            showFavouritesActivity()
        }

        mustLoginLayout.goToLoginButton.setVidzyClickListener {
            showLoginActivity(requireActivity(), showToast = false)
        }

        listOf(moreChildrenIcon, moreChildrenTextView).forEach { view ->
            viewModel.clickOnSwitchAccountEvent()
            view.setVidzyClickListener { handleClickOnShowingMoreChildren(binding.childrenListRecyclerview.isShown) }
        }

    }

    private fun initObservers() {

        this.zypodCollaborationSubscriptionActivated.observe(viewLifecycleOwner) {
            if (it)
                viewModel.updateActiveSubscriptionStatus()
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading)
                loadingDialog =
                    activity?.let { DialogManager.showLoadingDialog(it) } ?: kotlin.run { null }
            else
                loadingDialog?.dismiss()
        }

        viewModel.otherChildrenState.asLiveData().observe(viewLifecycleOwner) { childrenState ->
            when {
                childrenState.isLoading() -> {
                    binding.childrenLoading.show()
                }

                childrenState.isData() -> {
                    binding.childrenLoading.gone()
                    childrenState.getDataOrNull()?.let {
                        //set data
                        initAuthorizedChildrenList(it)
                    }
                }

                childrenState.isError() -> {
                    binding.childrenLoading.gone()
                    activity?.let { activity ->
                        childrenState.getErrorEventOrNull()?.showToast(activity)
                    }
                }

                childrenState.isNotLoading() -> {
                    binding.childrenLoading.gone()
                }
            }
        }

        viewModel.favouritesVideos.observe(viewLifecycleOwner) { list ->
            Logger.d("favourites", "favouritesVideos size is : ${list.size} ")
            binding.shimmerFrameLayout.stopShimmer()
            binding.shimmerFrameLayout.gone()
            if (list.isNotEmpty()) {
                setFavoritesData(list)
            } else {
                initEmptyFavoritesList()
            }
        }

        // background music
        viewModel.isMute.observe(viewLifecycleOwner) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

        viewModel.subscriptionTimeEnds.observe(viewLifecycleOwner) { timeEnd ->
            if (viewModel.hasSubscription()) {
                Logger.d("profile sub", "has sub")
                changeSubscriptionStatus(timeEnd)
            } else {
                Logger.d("profile sub", "has not sub")
                binding.withSubscriptionLayout.root.gone()
                binding.withoutSubscriptionLayout.root.show()
                binding.zypodCollaborationSubscription.root.gone()
                binding.profileScrollViewHolder.topToBottomOf(
                    binding.userFavouritesHolder,
                    binding.withoutSubscriptionLayout.root
                )
                binding.profileScrollViewHolder.topToBottomOf(
                    binding.noFavouritesHolder,
                    binding.withoutSubscriptionLayout.root
                )
            }
        }

        viewModel.remainTimer.observe(viewLifecycleOwner) { remainTimer ->
            if (remainTimer.isPositive()) {
                binding.withSubscriptionLayout.timerWidget.timerProgramCountdown.startCountDown(
                    remainTimer.getTimeMilSec()
                )

                lifecycleScope.launch {
                    delay(1000)
                    viewModel.decreaseRemainingTimer()
                }
            } else {
                binding.withSubscriptionLayout.timerWidget.root.gone()
            }
        }

        viewModel.purchasedSubscriptionName.observe(viewLifecycleOwner) {
            binding.withSubscriptionLayout.subscriptionName.text = it
            binding.withSubscriptionLayout.purchaseState.show()
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { messageEvent ->
            activity?.let {
                messageEvent.showToast(it)
            }
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            activity?.let {
                error.showToast(it)
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
/*            if (loading)
                showLoadingDialog()
            else
                hideLoadingDialog()*/
        }

        viewModel.pageState.observe(viewLifecycleOwner) { pageState ->
            when (pageState) {
                ProfileViewModel.ProfileState.LOADING -> {
                    activity.let { loadingDialog = DialogManager.showLoadingDialog(it) }
                }

                ProfileViewModel.ProfileState.NOT_LOGIN -> {
                    loadingDialog?.dismiss()
                    initMustLoginView()
                }

                ProfileViewModel.ProfileState.CHILD_LOGIN -> {
                    loadingDialog?.dismiss()
                    initLoginView()
                    initChildUserProfileData()
                }

                ProfileViewModel.ProfileState.PARENT_LOGIN -> {
                    loadingDialog?.dismiss()
                    initLoginView()
                    initParentData()
                }

                ProfileViewModel.ProfileState.NOT_LOADING -> {
                    loadingDialog?.dismiss()
                }
            }
        }

        viewModel.userLoggedOut.observe(viewLifecycleOwner) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        viewModel.userSwitched.observe(viewLifecycleOwner) {
            if (it) {
                handleUserSwitchedChild()
                userSwitched()
            }
        }

        viewModel.loggedInChildProfile.observe(viewLifecycleOwner) {
            setUserData()
        }

    }


    /**
     * init views
     */

    private fun initChildUserProfileData() = with(binding) {
        // set current name and avatar
        userNameTextView.text = viewModel.getUserName()

        userAvatar.loadAvatar(viewModel.getUserAvatar())
        if (viewModel.getUserAge() > 0) {
            userAgeTextView.text = viewModel.getUserAge().toString() + " ساله "
            userAgeTextView.show()
        } else {
            userAgeTextView.gone()
        }

        moreChildrenGroup.show()
    }

    private fun handleUserSwitchedChild() {
        binding.childrenListRecyclerview.gone()
        binding.moreChildrenIcon.rotation = 0f
        (binding.childrenListRecyclerview.adapter as SwitchChildrenAdapter).clear()
    }

    private fun handleClickOnShowingMoreChildren(show: Boolean) {
        if (show) {
            binding.childrenListRecyclerview.gone()
            binding.noChildrenTextView.gone()
            binding.moreChildrenIcon.rotation = 0f
        } else {
            binding.childrenListRecyclerview.show()
            binding.noChildrenTextView.hide()
            binding.moreChildrenIcon.rotation = 180f
            if (!viewModel.authorizedChildrenListIsLoaded())
                viewModel.getAuthorizedChildren()
        }
    }

    private fun initMustLoginView() = with(binding) {
        profileScrollView.gone()
        mustLoginLayout.root.show()
    }

    private fun initLoginView() = with(binding) {
        profileScrollView.show()
        mustLoginLayout.root.gone()
    }

    private fun initParentData() = with(binding) {
        userAvatarParent.gone()
        moreChildrenGroup.gone()
        userNameTextView.text = getString(R.string.fragment_profile_phone_number)
        userAgeTextView.text = viewModel.getParentPhoneNumber()
        userAgeTextView.show()

    }


    /**
     * show activities
     */

    private fun showSingleActivity(video: Video) {
        activity?.let {
            SingleVideoActivity.showVideo(
                context = it,
                video = video.toPresentation()
            )
        }
    }

    private fun showPurchaseHistoryActivity() {
        activity?.let {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(it)
        }
    }

    private fun showSubscriptionActivity() {
        activity?.let {
            SubscriptionActivity.showSubscription(
                it,
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }
    }

    private fun showSettingActivity() {
        activity?.let {
            SettingActivity.showSettingActivity(
                it,
                SettingActivity.SETTING_TYPE_WITH_PASS
            )
        }
    }

    private fun showFavouritesActivity() {
        activity?.let {
            FavouritesActivity.openFavouritesActivity(it)
        }
    }

    private fun showAboutUsActivity() {
        activity?.let {
            VidzyInformationActivity.showAboutUsActivity(it)
        }
    }

    private fun showPrivacyActivity() {
        activity?.let {
            VidzyInformationActivity.showPrivacyActivity(it)
        }
    }


    /**
     * favourites data
     */
    private fun initFavoriteList() = with(binding) {
        favouritesRecyclerView.layoutManager =
            RtlGridLayoutManager(requireContext(), 1, LinearLayoutManager.VERTICAL, false)
        favouritesRecyclerView.itemAnimator = DefaultItemAnimator()
        favouritesRecyclerView.setHasFixedSize(true)
        val adapter =
            FavouritesVideoAdapter(
                isActionNeed = true,
                objects = arrayListOf(), onItemClick = { video, i ->
                    showSingleActivity(video)
                }, onRemoveClick = { video, i ->
                    showUnFaveDialog(video)
                }, isTvDevice = isTvDevice()
            )

        favouritesRecyclerView.adapter = adapter
    }

    private fun initAuthorizedChildrenList(authorizedChildren: List<UserModel>) =
        with(binding) {
            if (authorizedChildren.isNotEmpty()) {
                childrenListRecyclerview.show()
                noChildrenTextView.gone()
                childrenListRecyclerview.layoutManager =
                    LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
                val dependentUsersAdapter =
                    SwitchChildrenAdapter(authorizedChildren.toMutableList()) { dependentUser ->
                        showSwitchAccountDialog(dependentUser.ssoId, dependentUser.name ?: "")
                    }
                childrenListRecyclerview.adapter = dependentUsersAdapter
            } else {
                noChildrenTextView.show()
            }
        }

    private fun initEmptyFavoritesList() = with(binding) {
        favouritesRecyclerView.hide()
        moreFavItemsButton.gone()
        moreItemTextView.gone()
        emptyFavoritesGroup.show()
    }

    private fun setFavoritesData(list: MutableList<Video>) = with(binding) {
        favoritesGroup.show()
        emptyFavoritesGroup.gone()
        if (favouritesRecyclerView.adapter is FavouritesVideoAdapter)
            (favouritesRecyclerView.adapter as FavouritesVideoAdapter).updateFavouritesListItems(
                list
            )

        //for better ux
        adjustRecyclerViewHeight(list)

    }

    private fun adjustRecyclerViewHeight(list: MutableList<Video>) {
        if (list.size == 3) {
            val itemSize =
                resources.getDimensionPixelSize(R.dimen.download_item_height) + 2 * resources.getDimensionPixelSize(
                    R.dimen.margin_padding_xTiny
                )
            val decreaseValue = itemSize / 3
            val recyclerviewHeight = list.size * itemSize - decreaseValue
            binding.favouritesRecyclerView.post {
                val layoutParams = binding.favouritesRecyclerView.layoutParams
                layoutParams.height = recyclerviewHeight

            }
        }
    }


    /**
     * subscription status
     */

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            handleWithSubscriptionUserStatus()
        } else {
            handleWithOutSubscriptionStatus()
        }
    }

    private fun handleWithOutSubscriptionStatus() = with(binding) {
        withSubscriptionLayout.root.gone()
        withoutSubscriptionLayout.root.show()
        profileScrollViewHolder.topToBottomOf(
            userFavouritesHolder,
            withoutSubscriptionLayout.root
        )
        profileScrollViewHolder.topToBottomOf(
            noFavouritesHolder,
            withoutSubscriptionLayout.root
        )
    }

    private fun handleWithSubscriptionUserStatus() = with(binding) {
        val isZypodSubscription = viewModel.isZypodCollaborationSubscription()
        withSubscriptionLayout.root.show()
        withoutSubscriptionLayout.root.gone()
        profileScrollViewHolder.topToBottomOf(
            userFavouritesHolder,
            withSubscriptionLayout.root
        )
        profileScrollViewHolder.topToBottomOf(
            noFavouritesHolder,
            withSubscriptionLayout.root
        )

        if (isZypodSubscription) {
            withSubscriptionLayout.timerWidget.root.gone()
            zypodCollaborationSubscription.root.show()
            profileScrollViewHolder.topToBottomOf(
                withSubscriptionLayout.root,
                zypodCollaborationSubscription.root
            )
            profileScrollViewHolder.topToBottomOf(
                withSubscriptionLayout.root,
                zypodCollaborationSubscription.root
            )
        } else {
            profileScrollViewHolder.topToBottomOf(
                withSubscriptionLayout.root,
                userInformationHolder
            )
            profileScrollViewHolder.topToBottomOf(
                withSubscriptionLayout.root,
                userInformationHolder
            )
            zypodCollaborationSubscription.root.gone()
        }
    }


    /**
     * user profile
     */
    private fun setUserData() = with(binding) {
        // set current name and avatar
        userNameTextView.text = viewModel.getUserName()

        userAvatar.loadAvatar(viewModel.getUserAvatar())

        if (viewModel.getUserAge() > 0)
            userAgeTextView.text = buildString {
                append(viewModel.getUserAge().toString())
                append(" ساله ")
            }
    }

    /**
     * show dialogs
     */

    private fun showUnFaveDialog(video: Video) {
        activity?.let {
            DialogManager.showUnFavDialog(
                it,
                video.thumbnail,
                onRemoveClick = {
                    viewModel.removeFromFavourites(video.entityId, video.postId)
                })
        }
    }

    private fun showConfirmLogoutDialog() {
        activity?.let {
            DialogManager.showConfirmationDialog(
                it,
                getString(R.string.dialog_logout_message),
                onPositive = {
                    viewModel.logout()
                }, onNegative = {})
        }
    }

    private fun showLogOutDialog() {
        activity?.let {
            DialogManager.showLogOutDialog(
                it,
                onActionClick = {
                    viewModel.logout()
                },
                onRemoveClick = {

                })

        }
    }

    private fun showMoreOptionsDialog() {
        activity?.let {
            DialogManager.showProfileMoreOptions(
                it,
                onSettingClick = {
                    viewModel.sendClickOnSettingParent()
                    showSettingActivity()
                },
                onLogOutClick = { showLogOutDialog() },
                onCloseClick = {

                },
                onAboutUsClick = {
                    showAboutUsActivity()
                },
                onPrivacyClick = {
                    showPrivacyActivity()
                })
        }
    }

    private fun showSupportLogin() {
        activity?.let {
            DialogManager.showSupportDialog(it) {
                it.callToNumber(viewModel.getSupportNumber())
            }
        }
    }

    private fun showSwitchAccountDialog(ssoId: Long, childName: String) {
        activity?.let {
            DialogManager.showConfirmationDialog(
                it,
                message = getString(
                    R.string.activity_profile_switch_children_confirm,
                    childName
                ),
                onNegative = {},
                onPositive = {
                    viewModel.switchAuthorizedChild(ssoId)
                }
            )
        }
    }


    /**
     * song
     */
    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMuteMusic.setIcon(R.drawable.ic_mute_bg_song)
        else
            binding.playMuteMusic.setIcon(R.drawable.ic_play_bg_song)
    }


    /**
     * reset
     */
    private fun resetApp() {
        activity?.apply {
            val intent = Intent(this, SplashActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finish()
        }
    }

}