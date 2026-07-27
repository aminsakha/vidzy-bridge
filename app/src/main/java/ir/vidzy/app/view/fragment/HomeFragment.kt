package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.compose.content
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.feature.home.HomeScreenRoot
import ir.vidzy.app.feature.home.HomeViewModel
import ir.vidzy.app.view.activity.MainActivity

@AndroidEntryPoint
class HomeFragment : BaseFragment() {

    override fun fragmentTag(): String = "HomeFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        val viewModel: HomeViewModel = viewModel()
        val hostActivity = requireActivity() as MainActivity

        ProvideVidzyTheme {
            HomeScreenRoot(
                viewModel = viewModel,
                onNavigateToBanner = hostActivity::navigateFromHomeBanner,
                onNavigateToCharacter = hostActivity::navigateFromHomeCharacter,
                onNavigateToFilm = hostActivity::navigateFromHomeFilm,
                onNavigateToSerial = hostActivity::navigateFromHomeSerial,
                onNavigateToContent = hostActivity::navigateFromHomeContent,
                onNavigateToFilms = hostActivity::navigateFromHomeToFilms,
                onNavigateToSerials = hostActivity::navigateFromHomeToSerials,
                onNavigateToSubscription = hostActivity::navigateFromHomeToSubscription,
                onNavigateToContentList = hostActivity::navigateFromHomeToContentList,
                onShowError = hostActivity::showHomeError,
            )
        }
    }
}
