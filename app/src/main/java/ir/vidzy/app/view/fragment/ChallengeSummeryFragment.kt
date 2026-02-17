package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeSummeryBinding
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.toPersianDateText

class ChallengeSummeryFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeSummeryFragment"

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

        btnRemindNextChallenge.setOnClickListener {
            onRemindMeClick?.invoke()
        }

        challengeSummery.observe(viewLifecycleOwner) {

            txtChallengePrize.text = getString(
                R.string.challenge_announcement_winner_date_text,
                it.winnersAnnouncementDateTime.toPersianDateText()
            )

            it.winnersPageUrl?.let { url ->
                showWinnerButtonGroup.show()
                announcementWinnerDateGroup.hide()
                imgShapes.setMargins(topMarginPx = resources.getDimensionPixelSize(R.dimen.margin_padding_xLarge))

                btnShowWinner.setOnClickListener {
                    onShowWinnerClick?.invoke(url)
                }

            }

        }

    }

}
