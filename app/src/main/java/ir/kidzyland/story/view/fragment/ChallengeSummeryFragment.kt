package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentChallengeSummeryBinding
import ir.kidzyland.story.model.challenge.ChallengeUiModel
import ir.kidzyland.story.view.utils.extension.currentTimeMillis
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.toDayAndMonth

class ChallengeSummeryFragment : BaseFragment() {

    override fun fragmentTag(): String = "ChallengeSummeryFragment"

    private lateinit var binding: FragmentChallengeSummeryBinding
    private var challengeSummery: MutableLiveData<ChallengeUiModel> = MutableLiveData()
    private var onShowWinnerClick: ((String) -> Unit)? = null
    private var onRemindMeClick: (() -> Unit)? = null

    fun setValue(
        challengeSummery: MutableLiveData<ChallengeUiModel>,
        onShowWinnerClick: (String) -> Unit,
        onRemindMeClick: () -> Unit
    ): ChallengeSummeryFragment {
        this.challengeSummery = challengeSummery
        this.onShowWinnerClick = onShowWinnerClick
        this.onRemindMeClick = onRemindMeClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChallengeSummeryBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() = with(binding) {

        challengeSummery.observe(viewLifecycleOwner) {

            if (it.winnersAnnouncementDateTime < currentTimeMillis) {
                showCurrentChallengeWinner()
            } else {
                showPreviousChallengeWinner(it.winnersAnnouncementDateTime)
            }

            it.winnersPageUrl?.let { url ->
                btnShowWinner.setStoryClickListener {
                    onShowWinnerClick?.invoke(url)
                }

                btnShowLastWinner.setStoryClickListener {
                    onShowWinnerClick?.invoke(url)
                }
            }

            btnRemindNextChallenge.setStoryClickListener {
                onRemindMeClick?.invoke()
            }
        }

    }

    private fun showCurrentChallengeWinner() = with(binding) {
        txtChallengeWinnerDate.hide()
        showWinnerButtonGroup.show()
        btnShowLastWinner.hide()
    }

    private fun showPreviousChallengeWinner(winnersAnnouncementDateTime: Long) = with(binding) {
        txtChallengeWinnerDate.show()
        showWinnerButtonGroup.gone()
        btnShowLastWinner.show()
        txtChallengeWinnerDate.text = getString(
            R.string.challenge_announcement_winner_date_text,
            winnersAnnouncementDateTime.toDayAndMonth()
        )
    }

}