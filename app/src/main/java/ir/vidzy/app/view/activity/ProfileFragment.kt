package ir.vidzy.app.view.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.compose.content
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.favorite.FavouritesActivity
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.feature.profile.ProfileScreenRoot
import ir.vidzy.app.feature.profile.ProfileViewModel
import ir.vidzy.app.feature.splash.SplashActivity
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.Video

@AndroidEntryPoint
class ProfileFragment : BaseFragment() {

    override fun fragmentTag(): String = "ProfileFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        val viewModel: ProfileViewModel = viewModel()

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
                onInitializeMusic = { initializeBackgroundMusic(it) },
                onSetMusicMuted = { applyBackgroundMusicState(it) },
                onShowError = { Toaster.error(requireActivity(), it) },
                onShowMessage = { Toaster.message(requireActivity(), it) },
            )
        }
    }

    private fun showSingleActivity(video: Video) {
        activity?.let {
            SingleMoviesActivity.showVideo(
                context = it,
                videoId = video.entityId,
                SourceScreens.PROFILE
            )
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
