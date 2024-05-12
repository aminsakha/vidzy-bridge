package ir.vidzy.app.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.DialogEndEpisodeOrMovieFreemiumBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.viewmodel.SingleVideoViewModel


class EndEpisodeOrMovieFreemiumDialog : BaseDialog() {

    private lateinit var onCancelDialog: () -> Unit
    private lateinit var onBuyingSubscriptionClicked: () -> Unit
    private lateinit var onAction: () -> Unit
    private lateinit var finishedFreemiumStatus: SingleVideoViewModel.FinishedFreemiumState
    private lateinit var binding: DialogEndEpisodeOrMovieFreemiumBinding

    fun setValues(
        finishedFreemiumStatus: SingleVideoViewModel.FinishedFreemiumState,
        onActionClicked: () -> Unit,
        onBuyingSubscriptionClicked: () -> Unit,
        onCloseClicked: () -> Unit
    ): EndEpisodeOrMovieFreemiumDialog {
        this.onCancelDialog = onCloseClicked
        this.finishedFreemiumStatus = finishedFreemiumStatus
        this.onBuyingSubscriptionClicked = onBuyingSubscriptionClicked
        this.onAction = onActionClicked
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogEndEpisodeOrMovieFreemiumBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.dialogParent.postDelayed({
            try {
                binding.dialogParent.unFade()
                YoYo.with(Techniques.BounceInUp).duration(700).playOn(binding.dialogParent)
            } catch (e: Exception) {
                binding.dialogParent.unFade()
                Logger.e(e)
            }
        }, 500)

        if (::finishedFreemiumStatus.isInitialized) {
            when (finishedFreemiumStatus) {
                SingleVideoViewModel.FinishedFreemiumState.FINISHED_EPISODE -> {
                    binding.txtTittle.text = getString(R.string.dialog_end_episode_freemium_title)
                    binding.dialogDescription.text =
                        getString(R.string.dialog_end_episode_freemium_description)
                    binding.btnAction.text = getString(R.string.film_page_title_dialog)
                }

                SingleVideoViewModel.FinishedFreemiumState.FINISHED_MOVIE -> {
                    binding.txtTittle.text = getString(R.string.dialog_end_movie_freemium_title)
                    binding.dialogDescription.text =
                        getString(R.string.dialog_end_movie_freemium_description)
                    binding.btnAction.text = getString(R.string.collection_page_title_dialog)
                }
            }
        }

        //click listeners
        binding.btnAction.setVidzyClickListener {
            if (::onAction.isInitialized)
                onAction()
            dismiss()
        }

        binding.btnBuySubscription.setVidzyClickListener {
            if (::onBuyingSubscriptionClicked.isInitialized)
                onBuyingSubscriptionClicked()
            dismiss()
        }

        binding.btnClose.setVidzyClickListener {
            if (::onCancelDialog.isInitialized)
                onCancelDialog()
            dismiss()
        }

    }
}