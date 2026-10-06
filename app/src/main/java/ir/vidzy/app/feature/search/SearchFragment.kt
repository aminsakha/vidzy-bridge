package ir.vidzy.app.feature.search

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.compose.content
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.fragment.BaseFragment

@AndroidEntryPoint
class SearchFragment : BaseFragment() {

    override fun fragmentTag(): String = "SearchFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        val viewModel: SearchViewModel = viewModel()
        val hostActivity = requireActivity() as MainActivity

        ProvideVidzyTheme {
            SearchScreenRoot(
                viewModel = viewModel,
                onNavigateToVideo = hostActivity::navigateFromHomeFilm,
                onNavigateToSerial = hostActivity::navigateFromHomeSerial,
                onNavigateToSeason = hostActivity::navigateFromSearchSeason,
                onShowError = hostActivity::showHomeError,
            )
        }
    }
}

internal fun createVoiceSearchIntent(prompt: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }
