package ir.vidzy.app.feature.download

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentDownloadVideoBinding
import ir.vidzy.app.feature.download.model.DownloadStateUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.Toaster

@AndroidEntryPoint
class DownloadVideoFragment : BaseFragment() {

    override fun fragmentTag(): String = "DownloadVideoFragment"

    lateinit var binding: FragmentDownloadVideoBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentDownloadVideoBinding.inflate(layoutInflater)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.composeView.setContent {
            ProvideVidzyTheme {
                DownloadScreenRoot()
            }
        }
    }

    private fun clickOnRemoveDownloadVideo(video: VideoUiModel) {
        if (video.download?.downloadState == DownloadStateUiModel.IS_DOWNLOADING) {
            context?.let {
                Toaster.message(
                    it,
                    getString(R.string.activity_download_remove_impossible),
                    Toast.LENGTH_LONG,
                )
            }
            return
        }
        activity?.let {
            DialogManager.showConfirmationDialog(
                it,
                getString(R.string.activity_download_remove_video),
                onPositive = { removeDownloadVideo(video) },
                onNegative = {},
            )
        }
    }

    private fun removeDownloadVideo(video: VideoUiModel) {
//        viewModel.removeDownloadVideo(video)
    }

}