package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentProfileBinding
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.util.extension.callToNumber
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.isTVDevice
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.topToBottomOf
import ir.vidzy.app.view.adapter.FavouritesVideoAdapter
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

    fun setValues(zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean>): ProfileFragment {
        this.zypodCollaborationSubscriptionActivated = zypodCollaborationSubscriptionActivated
        return this
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUserProfile()
        viewModel.updateActiveSubscriptionStatus()
        viewModel.initializeBackgroundMusicState(context)
        viewModel.getFavourites()
    }


    private fun initViews() {

        // init recycler view
        initFavoriteList()


        binding.withoutSubscriptionLayout.purchaseHistoryTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.withoutSubscriptionLayout.moreSubscriptionTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.withoutSubscriptionLayout.moreSubscriptionItemsButton.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.withSubscriptionLayout.moreSubscriptionTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.withSubscriptionLayout.purchaseHistoryTextView.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.withSubscriptionLayout.moreSubscriptionItemsButton.setVidzyClickListener {
            showPurchaseHistoryActivity()
        }

        binding.editAvatar.setVidzyClickListener {
            viewModel.sendClickOnEditProfile()
            showEditProfileActivity()
        }

        binding.moreOptionButton.setVidzyClickListener {
            viewModel.clickOnMenuProfileEvent()
            showMoreOptionsDialog()
        }

        binding.withoutSubscriptionLayout.btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            showSubscriptionActivity()
        }

        binding.btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        // toggle bg song
        binding.playMuteMusic.setVidzyClickListener {
            viewModel.toggleMainIntro()
        }

        binding.supportBtn.gone()
        binding.supportImage.gone()
        binding.supportBtn.setVidzyClickListener {
            showSupportLogin()
        }

        binding.btnSetting.setVidzyClickListener {
            viewModel.sendClickOnSetting()
            showSettingActivity()
        }

        binding.moreItemTextView.setVidzyClickListener {
            showFavouritesActivity()
        }

        binding.moreFavItemsButton.setVidzyClickListener {
            showFavouritesActivity()
        }

        binding.mustLoginLayout.goToLoginButton.setVidzyClickListener {
            context?.let {
                showLoginActivity(it, showToast = false)
            }
        }

    }

    private fun initObservers() {

        this.zypodCollaborationSubscriptionActivated.observe(viewLifecycleOwner) {
            if (it)
                viewModel.updateActiveSubscriptionStatus()
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (it)
                loadingDialog =
                    activity?.let { DialogManager.showLoadingDialog(it) } ?: kotlin.run { null }
            else
                loadingDialog?.dismiss()
        }

        viewModel.isUserLoggedIn.observe(viewLifecycleOwner) { isUserLoggedIn ->
            if (isUserLoggedIn) {
                binding.profileScrollView.show()
                binding.mustLoginLayout.root.gone()
            } else {
                binding.profileScrollView.gone()
                binding.mustLoginLayout.root.show()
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
                binding.withoutSubscriptionLayout.root.topToBottomOf(
                    binding.userFavouritesHolder,
                    binding.withoutSubscriptionLayout.root
                )
                binding.withoutSubscriptionLayout.root.topToBottomOf(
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

        viewModel.profile.observe(viewLifecycleOwner) { user ->
            setUserData()
        }


        viewModel.userLoggedOut.observe(viewLifecycleOwner) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

    }


    /**
     * show activities
     */
    private fun showPurchaseHistoryActivity() {
        activity?.let {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(it)
        }
    }

    private fun showEditProfileActivity() {
        activity?.let {
            EditProfileActivity.showEditProfileActivity(it)
        }
    }

    private fun showSingleActivity(video: Video) {
        activity?.let {
            SingleVideoActivity.showVideo(
                context = it,
                video = video.toPresentation()
            )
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

        binding.shimmerFrameLayout.startShimmer()

        favouritesRecyclerView.layoutManager =
            LinearLayoutManager(favouritesRecyclerView.context)
        favouritesRecyclerView.itemAnimator = DefaultItemAnimator().apply {
            addDuration = 1000
            removeDuration = 200
            moveDuration = 250
        }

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
        profileScrollViewHolder.topToBottomOf(userFavouritesHolder, withoutSubscriptionLayout.root)
        profileScrollViewHolder.topToBottomOf(noFavouritesHolder, withoutSubscriptionLayout.root)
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
        userNameTextView.text = viewModel.getUserName(userNameTextView.context)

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

    /**
     * song
     */
    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMuteMusic.setIcon(R.drawable.ic_mute_bg_song)
        else
            binding.playMuteMusic.setIcon(R.drawable.ic_play_bg_song)
    }


    fun resetApp() {
        activity?.apply {
            val intent = Intent(this, SplashActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finish()
        }
    }

}