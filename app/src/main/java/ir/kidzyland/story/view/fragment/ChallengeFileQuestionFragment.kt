package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.*
import android.view.animation.AnimationUtils
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentChallengeFileQuestionBinding
import ir.kidzyland.story.model.FileReadStateUiModel
import ir.kidzyland.story.model.challenge.ChallengeQuestionUiModel
import ir.kidzyland.story.ui.components.audiowaveform.AudioWaveform
import ir.kidzyland.story.ui.components.audiowaveform.model.AmplitudeType
import ir.kidzyland.story.ui.components.audiowaveform.model.WaveformAlignment
import ir.kidzyland.story.util.recordAudio.AudioRecorderManager
import ir.kidzyland.story.view.adapter.ChallengeFileRulesAdapter
import ir.kidzyland.story.view.utils.extension.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChallengeFileQuestionFragment : BaseFragment() {

    override fun fragmentTag(): String = "ChallengeFileQuestionFragment"

    private lateinit var binding: FragmentChallengeFileQuestionBinding
    private var counterClick: Int = 0
    private var isFirstRecordingAction: Boolean = true
    private var isRecoding: Boolean = false
    private var isPlayAudio: Boolean = false
    private var isSubmitAnswerState: Boolean = false
    private var recorderManager: AudioRecorderManager? = null
    private var audioPlayTimer: MutableLiveData<Int> = MutableLiveData()
    private var audioDuration: MutableLiveData<Int> = MutableLiveData()
    private var isAudioPlayed: MutableLiveData<Boolean> = MutableLiveData()
    private var onAudioProgressChanged: ((Float) -> Unit)? = null
    private var question: MutableLiveData<ChallengeQuestionUiModel> = MutableLiveData()
    private var fileReadState: MutableLiveData<FileReadStateUiModel> = MutableLiveData()
    private var onStartRecordVoiceClick: (() -> Unit)? = null
    private var onStopRecordVoiceClick: (() -> Unit)? = null
    private var onPauseRecordVoiceClick: (() -> Unit)? = null
    private var onResumeRecordVoiceClick: (() -> Unit)? = null
    private var onPlayAudioClick: (() -> Unit)? = null
    private var onPauseAudioClick: (() -> Unit)? = null
    private var onStopAudioClick: (() -> Unit)? = null
    private var onSubmitAudioClick: (() -> Unit)? = null
    private var onRerecordAgainClick: (() -> Unit)? = null
    private var onSendFileClick: (() -> Unit)? = null
    private var onRemoveUploadedFileClick: (() -> Unit)? = null

    // upload file
    private var onSelectFileClick: (() -> Unit)? = null

    fun setValue(
        question: MutableLiveData<ChallengeQuestionUiModel>,
        recorderManager: AudioRecorderManager,
        audioPlayTimer: MutableLiveData<Int>,
        audioDuration: MutableLiveData<Int>,
        fileReadState: MutableLiveData<FileReadStateUiModel>,
        isAudioPlayed: MutableLiveData<Boolean>,
        onAudioProgressChanged: ((Float) -> Unit)?,
        onStartRecordVoiceClick: (() -> Unit)?,
        onPauseRecordVoiceClick: (() -> Unit)?,
        onResumeRecordVoiceClick: (() -> Unit)?,
        onStopRecordVoiceClick: (() -> Unit)?,
        onPlayAudioClick: (() -> Unit)?,
        onPauseAudioClick: (() -> Unit)?,
        onStopAudioClick: (() -> Unit)?,
        onSubmitAudioClick: (() -> Unit)?,
        onRerecordAgainClick: (() -> Unit)?,
        onSelectFileClick: (() -> Unit)?,
        onSendFileClick: (() -> Unit)?,
        onRemoveUploadedFileClick: (() -> Unit)?,
    ): ChallengeFileQuestionFragment {
        this.question = question
        this.recorderManager = recorderManager
        this.audioDuration = audioDuration
        this.audioPlayTimer = audioPlayTimer
        this.fileReadState = fileReadState
        this.isAudioPlayed = isAudioPlayed
        this.onAudioProgressChanged = onAudioProgressChanged
        this.onStartRecordVoiceClick = onStartRecordVoiceClick
        this.onPauseRecordVoiceClick = onPauseRecordVoiceClick
        this.onResumeRecordVoiceClick = onResumeRecordVoiceClick
        this.onStopRecordVoiceClick = onStopRecordVoiceClick
        this.onPlayAudioClick = onPlayAudioClick
        this.onPauseAudioClick = onPauseAudioClick
        this.onStopAudioClick = onStopAudioClick
        this.onSubmitAudioClick = onSubmitAudioClick
        this.onRerecordAgainClick = onRerecordAgainClick
        this.onSelectFileClick = onSelectFileClick
        this.onSendFileClick = onSendFileClick
        this.onRemoveUploadedFileClick = onRemoveUploadedFileClick
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentChallengeFileQuestionBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObserver()
    }

    private fun initView() =
        with(binding) {
            btnRecordVoice.setStoryClickListener { handleVoiceRecordClick() }

            recorder.btnRecordingActions.setStoryClickListener {
                when {
                    isFirstRecordingAction -> startRecording()
                    isRecoding -> pauseRecording()
                    !isRecoding -> resumeRecording()
                }
            }

            btnRerecordingAgain.setStoryClickListener { handleRecordAgain() }

            btnSubmitAudio.setStoryClickListener { showAudioPlayerAndSubmitAnswer() }

            btnUploadFile.setStoryClickListener { handleUploadFileClick() }

            btnSendFile.setStoryClickListener { onSendFileClick?.invoke() }

            btnRetryUploadFile.setStoryClickListener { onSelectFileClick?.invoke() }

            btnRemoveUploadedFile.setStoryClickListener {
                hideAllUploadFileUi()
                onRemoveUploadedFileClick?.invoke()
            }

            audioPlayer.btnAudioControl.setStoryClickListener { handleAudioPlayerAction() }

            hideAllUploadFileUi()
            initAudioWaveform()
            initRulesList()
        }

    /** Record Voice */
    private fun handleVoiceRecordClick() =
        with(binding) {
            titleAndDescGroup.gone()
            rulesGroup.show()
            btnUploadFile.gone()
            btnRecordVoice.gone()
            bgUploadFileStatus.show()
            recorderGroup.show()
            audioPlayerGroup.gone()
            btnSubmitAudio.apply {
                text = getString(R.string.challenge_listen_audio_text)
                show()
                disable()
            }
            btnRerecordingAgain.apply {
                show()
                disable()
            }
        }

    private fun pauseRecording() =
        with(binding) {
            isRecoding = false
            recorder.recodingAnimation.clearAnimation()
            recorder.recodingAnimation.gone()
            btnRerecordingAgain.enable(false)
            btnSubmitAudio.enable()
            recorder.btnRecordingActions.setImageResource(R.drawable.ic_recording)
            onPauseRecordVoiceClick?.invoke()
        }

    private fun resumeRecording() =
        with(binding) {
            isRecoding = true
            recorder.recodingAnimation.show()
            btnRerecordingAgain.disable()
            btnSubmitAudio.disable()
            recorder.btnRecordingActions.setImageResource(R.drawable.ic_pause_recording)
            startRecordingAnimation()
            onResumeRecordVoiceClick?.invoke()
        }

    private fun startRecording() =
        with(binding) {
            isRecoding = true
            isFirstRecordingAction = false
            recorder.recodingAnimation.show()

            lifecycleScope.launch {
                delay(500)
                recorder.btnRecordingActions.setImageResource(R.drawable.ic_pause_recording)
            }

            startRecordingAnimation()
            onStartRecordVoiceClick?.invoke()
        }

    private fun startRecordingAnimation() =
        with(binding.recorder) {
            val pulseAnim = AnimationUtils.loadAnimation(context, R.anim.scale_pulse)
            recodingAnimation.apply {
                startAnimation(pulseAnim)
                show()
            }
        }

    private fun showAudioPlayerAndSubmitAnswer() =
        with(binding) {
            if (isSubmitAnswerState) {
                onSubmitAudioClick?.invoke()
                return@with
            }
            recorderGroup.gone()
            audioPlayerGroup.show()
            btnSubmitAudio.apply { text = getString(R.string.challenge_send_audio_button_text) }
            isSubmitAnswerState = true
            onStopRecordVoiceClick?.invoke()
        }

    private fun handleRecordAgain() =
        with(binding) {
            recorder.btnRecordingActions.setImageResource(R.drawable.ic_recording)
            recorder.txtRecordTimer.text = "00:00"
            isFirstRecordingAction = true
            onRerecordAgainClick?.invoke()
            isPlayAudio = false
            isRecoding = false
            isSubmitAnswerState = false
            counterClick = 0
            recorderGroup.show()
            audioPlayerGroup.gone()
            btnSubmitAudio.apply { text = getString(R.string.challenge_listen_audio_text) }
            audioPlayer.btnAudioControl.setImageResource(R.drawable.ic_play_audio)
            handleVoiceRecordClick()
        }

    private fun handleAudioPlayerAction() =
        with(binding.audioPlayer) {
            if (isPlayAudio) onPauseAudioClick?.invoke() else onPlayAudioClick?.invoke()
        }

    private fun initAudioWaveform() =
        with(binding.audioPlayer) {
            audioWaveformSeekbar.setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            audioWaveformSeekbar.setContent { ProvideParandeTheme { ChallengeAudioWaveform() } }
        }

    @Composable
    private fun ChallengeAudioWaveform() {
        var waveformProgress by remember { mutableFloatStateOf(0f) }
        val combined = MediatorLiveData<Pair<Int?, Int?>>()

        combined.addSource(audioPlayTimer) { value1 ->
            combined.value = Pair(value1, audioDuration.value)
        }

        combined.addSource(audioDuration) { value2 ->
            combined.value = Pair(audioPlayTimer.value, value2)
        }

        combined.observe(viewLifecycleOwner) { (current, total) ->
            val c = current ?: return@observe
            val t = total ?: return@observe
            if (t == 0) return@observe

            waveformProgress = c.toFloat() / t.toFloat()
            binding.audioPlayer.txtAudioTimer.text = formatTime(current.toLong())
        }

        AudioWaveform(
            modifier = Modifier.fillMaxSize(),
            style = Fill,
            waveformAlignment = WaveformAlignment.Center,
            amplitudeType = AmplitudeType.Min,
            progressBrush =
                Brush.verticalGradient(
                    listOf(
                        ParandeTheme.colors.brandPrimary,
                        ParandeTheme.colors.onPrimaryContainer,
                        ParandeTheme.colors.brandPrimary,
                    )
                ),
            waveformBrush = SolidColor(ParandeTheme.colors.borderDivider),
            spikeWidth = 4.dp,
            spikePadding = 2.dp,
            spikeRadius = 4.dp,
            progress = waveformProgress,
            amplitudes =
                listOf(
                    0,
                    0,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                    4,
                    7,
                    10,
                    7,
                    4,
                    7,
                    4,
                ),
            onProgressChange = {
                waveformProgress = it
                onAudioProgressChanged?.invoke(it)
            },
            onProgressChangeFinished = {},
        )
    }

    private fun initRulesList() =
        with(binding) {
            val rules = resources.getStringArray(R.array.challenge_file_rules).toMutableList()
            val rulesAdapter = ChallengeFileRulesAdapter(rules)

            rvRules.apply {
                adapter = rulesAdapter
                layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, true)
            }

            lifecycleScope.launch {
                val dataSize = rules.size
                var counter = 0
                while (true) {
                    delay(5000)
                    counter += 1
                    if (counter == dataSize) counter = 0
                    rvRules.smoothScrollToPosition(counter)
                }
            }
        }

    private fun initObserver() =
        with(binding) {
            recorderManager?.audioTime?.observe(viewLifecycleOwner) {
                if (it >= 300000) showAudioPlayerAndSubmitAnswer()
                recorder.txtRecordTimer.text = formatTime(it)
            }

            audioPlayTimer.observe(viewLifecycleOwner) {
                audioPlayer.txtAudioTimer.text = formatTime(it.toLong())
            }

            question.observe(viewLifecycleOwner) { txtTitle.text = it.title }

            isAudioPlayed.observe(viewLifecycleOwner) {
                if (it) {
                    audioPlayer.btnAudioControl.setImageResource(R.drawable.ic_puase_audio)
                    isPlayAudio = it
                } else {
                    audioPlayer.btnAudioControl.setImageResource(R.drawable.ic_play_audio)
                    isPlayAudio = it
                }
            }

            fileReadState.observe(viewLifecycleOwner) { state ->
                when (state) {
                    is FileReadStateUiModel.Start -> {
                        showUploadingFileUi(0)
                    }

                    is FileReadStateUiModel.Progress -> {
                        showUploadingFileUi(state.percent)
                    }

                    is FileReadStateUiModel.Completed -> {
                        showUploadFileSuccessUi()
                    }

                    is FileReadStateUiModel.Error -> {
                        showUploadFileFailedUi(state.message)
                    }

                    is FileReadStateUiModel.Canceled -> {}
                }
            }
        }

    /** Upload File */
    private fun handleUploadFileClick() =
        with(binding) {
            counterClick += 1

            if (counterClick == 1) {
                titleAndDescGroup.gone()
                rulesGroup.show()
                btnUploadFile.setBackgroundResource(R.drawable.bg_challenge_selected_add_file)
                btnRecordVoice.gone()
                btnSubmitAudio.gone()
                btnRerecordingAgain.gone()
                recorderGroup.gone()
                audioPlayerGroup.gone()
                counterClick += 1
                return@with
            }
            onSelectFileClick?.invoke()
        }

    private fun showUploadFileFailedUi(message: String) =
        with(binding) {
            txtUploadStatusTitle.apply {
                text = getString(R.string.challenge_resend_file_title_text)
                show()
            }
            txtUploadStatus.apply {
                text = message
                setTextColor(ContextCompat.getColor(context, R.color.helper_error))
                show()
            }
            imgUploadStatus.apply {
                setColorFilter(ContextCompat.getColor(context, R.color.helper_error))
                show()
            }
            btnRetryUploadFile.show()
            txtResendDescription.show()
            btnRemoveUploadedFile.show()
            bgUploadFileStatus.show()

            hideUploadingFileUi()
            hideUploadFileSuccessUi()
        }

    private fun hideUploadFileFailedUi() =
        with(binding) {
            btnRetryUploadFile.gone()
            txtResendDescription.gone()
        }

    private fun showUploadingFileUi(percent: Int) =
        with(binding) {
            txtUploadStatusTitle.apply {
                text = getString(R.string.challenge_uploading_file_title_text)
                show()
            }
            txtUploadStatus.apply {
                text = getString(R.string.challenge_uploading_file_text)
                setTextColor(ContextCompat.getColor(context, R.color.primary_color_500))
                show()
            }
            imgUploadStatus.apply {
                setColorFilter(ContextCompat.getColor(context, R.color.primary_color_500))
                show()
            }
            txtUploadProgressPercent.apply {
                text = "$percent%"
                show()
            }
            uploadProgressbar.apply {
                show()
                setSmoothProgress(percent.toFloat(), 100)
            }
            btnRemoveUploadedFile.show()
            bgUploadFileStatus.show()

            hideUploadFileSuccessUi()
            hideUploadFileFailedUi()
        }

    private fun hideUploadingFileUi() =
        with(binding) {
            txtUploadProgressPercent.gone()
            uploadProgressbar.gone()
        }

    private fun showUploadFileSuccessUi() =
        with(binding) {
            txtUploadStatusTitle.apply {
                text = getString(R.string.challenge_file_ready_title_text)
                show()
            }
            txtUploadStatus.apply {
                text = getString(R.string.challenge_file_ready_text)
                setTextColor(ContextCompat.getColor(context, R.color.helper_success))
                show()
            }
            imgUploadStatus.apply {
                setColorFilter(ContextCompat.getColor(context, R.color.helper_success))
                show()
            }

            btnSendFile.show()

            hideUploadingFileUi()
            hideUploadFileFailedUi()
        }

    private fun hideUploadFileSuccessUi() = with(binding) { btnSendFile.gone() }

    private fun hideAllUploadFileUi() =
        with(binding) {
            bgUploadFileStatus.gone()
            txtUploadStatusTitle.gone()
            txtUploadStatus.gone()
            imgUploadStatus.gone()
            btnRemoveUploadedFile.gone()

            hideUploadFileSuccessUi()
            hideUploadingFileUi()
            hideUploadFileFailedUi()
        }

    fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        onRemoveUploadedFileClick?.invoke()
        onStopAudioClick?.invoke()
        super.onDestroy()
    }
}
