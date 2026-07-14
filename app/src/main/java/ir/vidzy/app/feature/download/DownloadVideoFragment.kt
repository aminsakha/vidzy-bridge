package ir.vidzy.app.feature.download

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.compose.content
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster

@AndroidEntryPoint
class DownloadVideoFragment : BaseFragment() {

    override fun fragmentTag(): String = "DownloadVideoFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = content {
        ProvideVidzyTheme {
            DownloadListScreenRoot(
                onShowMessage = { Toaster.message(requireActivity(), it) }
            )
        }
    }
}