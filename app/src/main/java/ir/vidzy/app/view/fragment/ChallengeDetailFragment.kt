package ir.vidzy.app.view.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.CountDownTimer
import android.view.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentChallengeDetailBinding
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.model.toSlider
import ir.vidzy.app.util.extension.getCurrentTimeMillis
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.toPersianDateText
import ir.vidzy.app.util.extension.toPersianEndDate
import ir.vidzy.app.view.activity.PlayVideoActivity
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import javax.inject.Inject
import org.imaginativeworld.whynotimagecarousel.listener.CarouselListener
import org.imaginativeworld.whynotimagecarousel.listener.CarouselOnScrollListener
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

@AndroidEntryPoint
class ChallengeDetailFragment : BaseFragment() {

    override fun fragmentTag(): String = "challengeDetailFragment"

    @Inject lateinit var isUserLogInUseCase: IsUserLogInUseCase

    private lateinit var binding: FragmentChallengeDetailBinding
    private var challengeDetail: MutableLiveData<ChallengeUiModel> = MutableLiveData()
    private var hasUserParticipated: MutableLiveData<Boolean> = MutableLiveData()
    private var onClick: (() -> Unit)? = null

    fun setValue(
        challengeDetail: MutableLiveData<ChallengeUiModel>,
        hasUserParticipated: MutableLiveData<Boolean>,
        onClick: () -> Unit,
    ): ChallengeDetailFragment {
        this.challengeDetail = challengeDetail
        this.hasUserParticipated = hasUserParticipated
        this.onClick = onClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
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
            txtAnnouncementDate.text =
                getString(
                    R.string.challenge_announcement_date_text,
                    data.winnersAnnouncementDateTime.toPersianDateText(),
                )

            btnStartChallenge.setVidzyClickListener { onClick?.invoke() }

            imageSlider(data.targetProducts.map { it.toSlider() })
            startChallengeTimer(data.toDateTime, data.fromDateTime)
        }

    private fun imageSlider(data: List<CarouselItem>) =
        with(binding) {
            if (data.size <= 1) {
                bannersList.gone()
                dotsIndicator.hide()
                showSingleBanner(data.firstOrNull())
                return@with
            }

            bannersList.setData(data)
            dotsIndicator.initDots(data.size)
            bannersList.carouselListener =
                object : CarouselListener {

                    override fun onClick(position: Int, carouselItem: CarouselItem) {
                        handleChallengeVideoClick(caption = carouselItem.caption)
                    }

                    override fun onLongClick(position: Int, carouselItem: CarouselItem) {
                        // ...
                    }
                }

            bannersList.onScrollListener =
                object : CarouselListener, CarouselOnScrollListener {
                    @SuppressLint("StringFormatMatches")
                    override fun onScrollStateChanged(
                        recyclerView: RecyclerView,
                        newState: Int,
                        position: Int,
                        carouselItem: CarouselItem?,
                    ) {
                        super.onScrollStateChanged(recyclerView, newState, position, carouselItem)

                        binding.txtVideoNumber.text =
                            getString(R.string.challenge_film_number_text, position + 1)
                        dotsIndicator.setDotSelection(position)
                    }
                }
        }

    private fun showSingleBanner(data: CarouselItem?) =
        with(binding) {
            imgSingleVideo.apply {
                show()
                setOnClickListener { handleChallengeVideoClick(caption = data?.caption) }
                loadImage(data?.imageUrl)
            }
            txtVideoNumber.gone()
        }

    private fun handleChallengeVideoClick(caption: String?) {
        val hostActivity = activity as? AppCompatActivity ?: return
        val videoId = caption?.toLongOrNull() ?: return

        if (!isUserLogInUseCase()) {
            DialogManager.showInformationDialog(
                context = hostActivity,
                message = getString(R.string.challenge_video_need_login_dialog_text),
                positiveButtonTextRes = R.string.challenge_need_login_button_text,
                onPositive = { showLoginActivity(hostActivity, showToast = false) },
            )
            return
        }

        PlayVideoActivity.showChallengeVideo(hostActivity, videoId)
    }

    private fun startChallengeTimer(toDateTime: Long, fromDateTime: Long) =
        with(binding) {
            if (getCurrentTimeMillis >= fromDateTime) {
                challengeIsStarted(toDateTime)
                return@with
            }

            challengeIsNotStarted(fromDateTime)

            val diff = fromDateTime - getCurrentTimeMillis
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

    private fun challengeIsStarted(toDateTime: Long) =
        with(binding) {
            timerGroup.gone()
            btnStartChallenge.apply {
                setBackgroundColor(
                    ContextCompat.getColor(context, R.color.secondary_color_yellow_500)
                )
                setTextColor(ContextCompat.getColor(context, R.color.primary_color_purple_500))
                isEnabled = true
                setMargins(
                    topMarginPx = resources.getDimensionPixelSize(R.dimen.margin_padding_xLarge)
                )
            }
            txtStartEndChallengeTime.text =
                getString(R.string.challenge_end_date_text, toDateTime.toPersianEndDate())
        }

    private fun challengeIsNotStarted(fromDateTime: Long) =
        with(binding) {
            txtStartEndChallengeTime.text =
                getString(R.string.challenge_start_date_text, fromDateTime.toPersianEndDate())

            announcementDateGroup.gone()
            btnStartChallenge.apply {
                setBackgroundColor(
                    ContextCompat.getColor(context, R.color.primary_color_purple_200)
                )
                setTextColor(ContextCompat.getColor(context, R.color.primary_color_purple_100))
                isEnabled = false
            }
        }

    private fun updateUserParticipationUi(hasUserParticipated: Boolean) =
        with(binding) {
            if (hasUserParticipated) {
                alreadyParticipatedGroup.show()
                imgShapes.gone()
                btnStartChallenge.gone()
                timerGroup.gone()
                announcementDateGroup.show()
            } else {
                alreadyParticipatedGroup.gone()
                imgShapes.show()
                btnStartChallenge.show()
            }
        }
}
