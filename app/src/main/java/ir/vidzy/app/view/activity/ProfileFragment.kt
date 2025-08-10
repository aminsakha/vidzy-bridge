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


    private fun initViews() {

        // init recycler view
        initFavoriteList()


        binding.withoutSubscriptionLayout.purchaseHistoryTextView?.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.withoutSubscriptionLayout.moreSubscriptionTextView?.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.withoutSubscriptionLayout.moreSubscriptionItemsButton?.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.withSubscriptionLayout.moreSubscriptionTextView.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.withSubscriptionLayout.purchaseHistoryTextView.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.withSubscriptionLayout.moreSubscriptionItemsButton.setVidzyClickListener {
            PurchaseHistoryActivity.openPurchaseHistoryActivity(requireActivity())
        }

        binding.editAvatar.setVidzyClickListener {
            viewModel.sendClickOnEditProfile()
            EditProfileActivity.showEditProfileActivity(requireActivity())
        }

        binding.moreOptionButton.setVidzyClickListener {
            viewModel.clickOnMenuProfileEvent()
            DialogManager.showProfileMoreOptions(
                requireActivity(),
                onSettingClick = {
                    viewModel.sendClickOnSettingParent()
                    SettingActivity.showSettingActivity(
                        requireActivity(), SettingActivity.SETTING_TYPE_WITH_PASS
                    )
                },
                onLogOutClick = {
                    DialogManager.showLogOutDialog(
                        requireActivity(),
                        onActionClick = {
                            viewModel.logout()
                        },
                        onRemoveClick = {

                        })
                },
                onCloseClick = {

                },
                onAboutUsClick = {
                    VidzyInformationActivity.showAboutUsActivity(requireActivity())
                },
                onPrivacyClick = {
                    VidzyInformationActivity.showPrivacyActivity(requireActivity())
                })
        }

        binding.withoutSubscriptionLayout.btnBuySubscription.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromProfilePage()
            SubscriptionActivity.showSubscription(
                requireActivity(),
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }

        binding.btnLogout.setVidzyClickListener { showConfirmLogoutDialog() }

        // toggle bg song
        binding.playMuteMusic.setVidzyClickListener {
            viewModel.toggleMainIntro()
        }

        binding.supportBtn.gone()
        binding.supportImage.gone()
        binding.supportBtn.setVidzyClickListener {
            DialogManager.showSupportDialog(requireActivity()) {
                requireActivity().callToNumber(viewModel.getSupportNumber())
            }
        }

        binding.btnSetting.setVidzyClickListener {
            viewModel.sendClickOnSetting()
            SettingActivity.showSettingActivity(
                requireActivity(),
                SettingActivity.SETTING_TYPE_WITH_PASS
            )
        }

        binding.moreItemTextView.setVidzyClickListener {
            FavouritesActivity.openFavouritesActivity(requireActivity())
        }

        binding.moreFavItemsButton.setVidzyClickListener {
            FavouritesActivity.openFavouritesActivity(requireActivity())
        }

        binding.mustLoginLayout.goToLoginButton.setVidzyClickListener {
            showLoginActivity(requireActivity(), showToast = false)
        }

    }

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
                }, isTvDevice = activity?.isTVDevice() ?: false
            )
        favouritesRecyclerView.adapter = adapter
    }

    private fun showSingleActivity(video: Video) {
        activity?.let {
            SingleVideoActivity.showVideo(
                context = it,
                video = video.toPresentation()
            )
        }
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

    private fun changeSubscriptionStatus(timeEnd: Long) {
        if (timeEnd - System.currentTimeMillis() > 0) {
            Logger.d("profile sub", "timeEnd - System.currentTimeMillis() > 0")
            val isZypodSubscription = viewModel.isZypodCollaborationSubscription()
            binding.withSubscriptionLayout?.root?.show()
            binding.withoutSubscriptionLayout?.root?.gone()
            binding.userFavouritesHolder.topToBottomOf(binding.withSubscriptionLayout.root)
            binding.noFavouritesHolder.topToBottomOf(binding.withSubscriptionLayout.root)

            if (isZypodSubscription) {
                binding.withSubscriptionLayout.timerWidget.root.gone()
                binding.zypodCollaborationSubscription?.root?.show()
                binding.zypodCollaborationSubscription?.root.let {
                    binding.withSubscriptionLayout.root.topToBottomOf(binding.zypodCollaborationSubscription!!.root)
                    binding.withSubscriptionLayout.root.topToBottomOf(binding.zypodCollaborationSubscription!!.root)
                }
            } else {
                binding.withSubscriptionLayout.root.topToBottomOf(binding.userInformationHolder)
                binding.withSubscriptionLayout.root.topToBottomOf(binding.userInformationHolder)
                binding.zypodCollaborationSubscription?.root?.gone()
            }
        } else {
            Logger.d("profile sub", "timeEnd - System.currentTimeMillis() < 0")
            binding.withSubscriptionLayout?.root?.gone()
            binding.withoutSubscriptionLayout?.root?.show()
            binding.userFavouritesHolder.topToBottomOf(binding.withoutSubscriptionLayout.root)
            binding.noFavouritesHolder.topToBottomOf(binding.withoutSubscriptionLayout.root)
        }
    }

    private fun setUserData() {
        // set current name and avatar
        if (!TextUtils.isEmpty(viewModel.getUserName(requireActivity())))
            binding.userNameTextView.text = viewModel.getUserName(requireActivity())
        binding.userAvatar.loadAvatar(viewModel.getUserAvatar())
        if (viewModel.getUserAge() > 0)
            binding.userAgeTextView.text = viewModel.getUserAge().toString() + " ساله "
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
                binding.zypodCollaborationSubscription?.root?.gone()
                binding.userFavouritesHolder.topToBottomOf(binding.withoutSubscriptionLayout.root)
                binding.noFavouritesHolder.topToBottomOf(binding.withoutSubscriptionLayout.root)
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
            messageEvent.showToast(requireActivity())
        }

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            error.showToast(requireActivity())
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

    private fun initEmptyFavoritesList() {
        binding.favouritesRecyclerView.hide()
        binding.moreFavItemsButton.gone()
        binding.moreItemTextView.gone()
        binding.emptyFavoritesGroup.show()
    }

    private fun setFavoritesData(list: MutableList<Video>) {
        binding.favoritesGroup.show()
        binding.emptyFavoritesGroup.gone()
        (binding.favouritesRecyclerView.adapter as FavouritesVideoAdapter).updateFavouritesListItems(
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

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMuteMusic.setIcon(R.drawable.ic_mute_bg_song)
        else
            binding.playMuteMusic.setIcon(R.drawable.ic_play_bg_song)
    }


    override fun onResume() {
        super.onResume()
        viewModel.getUserProfile()
        viewModel.updateActiveSubscriptionStatus()
        viewModel.initializeBackgroundMusicState(requireActivity())
        viewModel.getFavourites()
    }

    fun resetApp() {
        lifecycleScope.launch {
            val intent = Intent(requireActivity(), SplashActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            requireActivity().finish()
        }
    }

}