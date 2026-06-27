package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.runtime.DisposableEffect
import androidx.fragment.compose.content
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileScreenRoot
import ir.vidzy.app.feature.profile.ui.ProfileViewModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.domain.model.Video

@AndroidEntryPoint
class ProfileFragment : BaseFragment() {

    override fun fragmentTag(): String = "ProfileFragment"

    private var userSwitched: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        val viewModel: ProfileViewModel = viewModel()
        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner, viewModel) {
            val observer =
                LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.onAction(Action.Resumed)
                    }
                }

            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        ProvideVidzyTheme {
            ProfileScreenRoot(
                viewModel = viewModel,
                onNavigateToLogin = {
                    showLoginActivity(requireActivity(), showToast = false)
                },
                onNavigateToSubscription = { showSubscriptionActivity() },
                onNavigateToFavourites = { showFavouritesActivity() },
                onNavigateToVideo = { showSingleActivity(it) },
                onNavigateToAbout = { showAboutUsActivity() },
                onNavigateToPrivacy = { showPrivacyActivity() },
                onRestartApp = { resetApp() },
                onUserSwitched = { userSwitched?.invoke() },
                onShowMoreOptionsDialog = { showMoreOptionsDialog(viewModel) },
                onShowLogoutDialog = { showLogOutDialog(viewModel) },
                onShowRemoveFavouriteDialog = { showUnFaveDialog(it, viewModel) },
                onShowSwitchChildDialog = { showSwitchAccountDialog(it, viewModel) },
                onInitializeMusic = { initializeBackgroundMusic(it) },
                onSetMusicMuted = { applyBackgroundMusicState(it) },
            )
        }
    }

    fun setValues(userSwitched: () -> Unit): ProfileFragment {
        this.userSwitched = userSwitched
        return this
    }

    private fun showSingleActivity(video: Video) {
        activity?.let {
            SingleVideoActivity.showVideo(context = it, video = video.toPresentation())
        }
    }

    private fun showSubscriptionActivity() {
        activity?.let {
            SubscriptionActivity.showSubscription(it, BuildConfig.PAYMENT_REDIRECT_URL)
        }
    }

    private fun showFavouritesActivity() {
        activity?.let { FavouritesActivity.openFavouritesActivity(it) }
    }

    private fun showAboutUsActivity() {
        activity?.let { VidzyInformationActivity.showAboutUsActivity(it) }
    }

    private fun showPrivacyActivity() {
        activity?.let { VidzyInformationActivity.showPrivacyActivity(it) }
    }

    private fun showUnFaveDialog(
        video: Video,
        viewModel: ProfileViewModel,
    ) {
        activity?.let {
            DialogManager.showUnFavDialog(
                context = it,
                imageHash = video.thumbnail,
                onRemoveClick = {
                    viewModel.onAction(Action.RemoveFavouriteConfirmed(video))
                },
            )
        }
    }

    private fun showLogOutDialog(viewModel: ProfileViewModel) {
        activity?.let {
            DialogManager.showLogOutDialog(
                context = it,
                onActionClick = { viewModel.onAction(Action.LogoutConfirmed) },
                onRemoveClick = {},
            )
        }
    }

    private fun showMoreOptionsDialog(viewModel: ProfileViewModel) {
        activity?.let {
            DialogManager.showProfileMoreOptions(
                context = it,
                onLogOutClick = { viewModel.onAction(Action.LogoutClicked) },
                onAboutUsClick = { viewModel.onAction(Action.AboutClicked) },
                onPrivacyClick = { viewModel.onAction(Action.PrivacyClicked) },
            )
        }
    }

    private fun showSwitchAccountDialog(
        child: UserUiModel,
        viewModel: ProfileViewModel,
    ) {
        activity?.let {
            DialogManager.showConfirmationDialog(
                context = it,
                message =
                    getString(
                        R.string.activity_profile_switch_children_confirm,
                        child.name.orEmpty(),
                    ),
                onNegative = {},
                onPositive = { viewModel.onAction(Action.SwitchChildConfirmed(child.ssoId)) },
            )
        }
    }

    private fun initializeBackgroundMusic(isMuted: Boolean) {
        context?.let {
            MusicManager.getInstance().initializeMediaPlayer(it, R.raw.home_audio, true)
            applyBackgroundMusicState(isMuted)
        }
    }

    private fun applyBackgroundMusicState(isMuted: Boolean) {
        if (isMuted) {
            MusicManager.getInstance().muteMusic()
        } else {
            MusicManager.getInstance().unMuteMusic()
        }
    }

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
