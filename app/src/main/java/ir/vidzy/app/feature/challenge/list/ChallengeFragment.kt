package ir.vidzy.app.feature.challenge.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.compose.content
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.view.activity.ChallengeActivity
import ir.vidzy.app.view.fragment.BaseFragment

@AndroidEntryPoint
class ChallengeFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        ProvideVidzyTheme {
            ChallengeListScreenRoot(
                onNavigateToChallenge = { challenge ->
                    ChallengeActivity.showChallengeDetail(context, challenge)
                },
            )
        }
    }
}
