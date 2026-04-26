package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.os.CountDownTimer
import android.view.*
import androidx.core.view.doOnLayout
import androidx.lifecycle.MutableLiveData
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentChallengeDetailBinding
import ir.kidzyland.story.model.challenge.ChallengeUiModel
import ir.kidzyland.story.view.utils.extension.*

class ChallengeDetailFragment : BaseFragment() {

    override fun fragmentTag(): String = "ChallengeDetailFragment"

    private lateinit var binding: FragmentChallengeDetailBinding
    private var challengeDetail: MutableLiveData<ChallengeUiModel> = MutableLiveData()
    private var hasUserParticipated: MutableLiveData<Boolean> = MutableLiveData()
    private var onStartClick: (() -> Unit)? = null
    private var onLastChallengeWinnerClick: ((String) -> Unit)? = null
    private var onOpenStoryClick: ((Long) -> Unit)? = null

    fun setValue(
        challengeDetail: MutableLiveData<ChallengeUiModel>,
        hasUserParticipated: MutableLiveData<Boolean>,
        onStartClick: () -> Unit,
        onLastChallengeWinnerClick: (String) -> Unit,
        onOpenStoryClick: (Long) -> Unit,
    ): ChallengeDetailFragment {
        this.challengeDetail = challengeDetail
        this.hasUserParticipated = hasUserParticipated
        this.onStartClick = onStartClick
        this.onLastChallengeWinnerClick = onLastChallengeWinnerClick
        this.onOpenStoryClick = onOpenStoryClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentChallengeDetailBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObserver()
    }

    private fun initObserver() {
        hasUserParticipated.observe(viewLifecycleOwner) { updateUserParticipationUi(it) }

        challengeDetail.observe(viewLifecycleOwner) { initView(it) }
    }

    private fun initView(data: ChallengeUiModel) =
        with(binding) {
            txtChallengePrize.text = data.prize
            txtConditions.text = data.termsAndConditions

            val bannerImageUrl =
                data.targetProducts.firstOrNull()?.imageHash?.let { createImageUrlFromHash(it) }
            imgBanner.doOnLayout {
                if (bannerImageUrl.isNullOrBlank()) {
                    imgBanner.setImageResource(R.drawable.ic_image_placeholder)
                } else {
                    imgBanner.loadImageWithRetry(
                        imageUrl = bannerImageUrl,
                        placeholder = R.drawable.ic_image_placeholder,
                    )
                }
            }

            btnStartChallenge.setStoryClickListener { onStartClick?.invoke() }

            data.targetProducts.firstOrNull()?.entityId?.toLong()?.let { id ->
                btnOpenStory.setStoryClickListener { onOpenStoryClick?.invoke(id) }
            }

            data.targetProducts.firstOrNull()?.entityId?.toLong()?.let { id ->
                imgBanner.setOnClickListener { onOpenStoryClick?.invoke(id) }
            }

            btnShowWinner.setStoryClickListener {
                data.winnersPageUrl?.let { onLastChallengeWinnerClick?.invoke(it) }
            }

            startChallengeTimer(
                data.toDateTime,
                data.fromDateTime,
                data.winnersAnnouncementDateTime,
            )
        }

    private fun startChallengeTimer(toDateTime: Long, fromDateTime: Long, winnersDateTime: Long) =
        with(binding) {
            if (currentTimeMillis >= fromDateTime) {
                challengeIsStarted(toDateTime, winnersDateTime)
                return@with
            }

            challengeIsNotStarted()

            val diff = fromDateTime - currentTimeMillis
            object : CountDownTimer(diff, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val totalSeconds = millisUntilFinished / 1000
                        val hours = totalSeconds / 3600
                        val minutes = (totalSeconds % 3600) / 60
                        val seconds = totalSeconds % 60

                        txtStartChallengeTimer.text =
                            String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    }

                    override fun onFinish() {
                        txtStartChallengeTimer.text = "00:00:00"
                    }
                }
                .start()
        }

    private fun challengeIsStarted(toDateTime: Long, winnersDateTime: Long) =
        with(binding) {
            timerGroup.gone()
            txtStartEndChallengeTime.show()
            btnStartChallenge.apply {
                setBackgroundResource(R.drawable.bg_button_gradient_primary)
                isEnabled = true
            }
            txtStartEndChallengeTime.text =
                getString(R.string.challenge_end_date_text, toDateTime.toPersianEndDate())

            txtAnnouncementDate.text =
                getString(
                    R.string.challenge_announcement_date_text,
                    winnersDateTime.toPersianDateText(),
                )
        }

    private fun challengeIsNotStarted() =
        with(binding) {
            txtStartEndChallengeTime.gone()
            timerGroup.show()
            btnStartChallenge.apply {
                setBackgroundResource(R.drawable.bg_button_disable)
                isEnabled = false
            }
        }

    private fun updateUserParticipationUi(hasUserParticipated: Boolean) =
        with(binding) {
            val challengeIsActive =
                (challengeDetail.value?.fromDateTime ?: Long.MAX_VALUE) <= currentTimeMillis
            if (hasUserParticipated) {
                userParticipatedGroup.show()
                userNotParticipatedGroup.gone()
                timerGroup.gone()
            } else {
                userParticipatedGroup.gone()
                userNotParticipatedGroup.show()
                if (challengeIsActive) timerGroup.gone() else timerGroup.show()
            }
        }
}
