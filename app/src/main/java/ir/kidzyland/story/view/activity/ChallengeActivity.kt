package ir.kidzyland.story.view.activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityChallengeBinding
import ir.kidzyland.story.playback.ui.activity.StoryPlaybackActivity
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.fragment.BaseFragment
import ir.kidzyland.story.view.fragment.ChallengeDetailFragment
import ir.kidzyland.story.view.fragment.ChallengeFileQuestionFragment
import ir.kidzyland.story.view.fragment.ChallengeQuestionsFragment
import ir.kidzyland.story.view.fragment.ChallengeSummeryFragment
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.openUrlInBrowser
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.showFragment
import ir.kidzyland.story.viewmodel.ChallengeViewModel
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

@AndroidEntryPoint
class ChallengeActivity : BaseActivity() {

    override fun activityName(): String = "ChallengeActivity"

    private lateinit var binding: ActivityChallengeBinding
    private val vm: ChallengeViewModel by viewModels()
    private val isCancelled = AtomicBoolean(false)
    private var dialogManager: DialogManager? = null

    companion object {
        private const val EXTRA_DEEPLINK_NAVIGATION = "extra_deeplink_navigation"

        fun showChallenge(context: Context, isDeepLinkNavigation: Boolean = false) {
            context.startActivity(
                Intent(context, ChallengeActivity::class.java)
                    .putExtra(EXTRA_DEEPLINK_NAVIGATION, isDeepLinkNavigation)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/
        handleIntent()
        initView()
        iniObserver()
    }

    private fun handleIntent() {
        intent?.extras?.apply { vm.setDeepLinkNavigation(getBoolean(EXTRA_DEEPLINK_NAVIGATION)) }
    }

    override fun onStop() {
        if (!musicPreferenceViewModel.isBackgroundMusicMuted()) {
            MusicManager.getInstance().unMuteMusic()
        }
        super.onStop()
    }

    private fun initView() =
        with(binding) {
            onBackPressedDispatcher.addCallback(this@ChallengeActivity) { handleBackPressClick() }

            btnBack.setStoryClickListener { handleBackPressClick() }
        }

    private fun handleBackPressClick() {
        if (vm.isChallengeQuestionState() || vm.isChallengeFileState()) {
            showBackConfirmDialog()
            return
        }

        vm.backToTheLastState()
    }

    private fun iniObserver() {

        vm.closeActivity.observe(this) { finish() }

        vm.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        vm.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        vm.currentState.observe(this) { state ->
            when (state) {
                ChallengeViewModel.ChallengeState.CHALLENGE_DETAIL -> showChallengeDetailFragment()
                ChallengeViewModel.ChallengeState.CHALLENGE_SUMMERY ->
                    showChallengeSummeryFragment()
                ChallengeViewModel.ChallengeState.CHALLENGE_QUESTIONS ->
                    showChallengeQuestionFragment()
                ChallengeViewModel.ChallengeState.CHALLENGE_FILE ->
                    showChallengeFileQuestionFragment()
            }
        }

        vm.toolbarName.observe(this) { toolbarName ->
            binding.toolBar.txtToolbarTitle.text = toolbarName
        }

        vm.notLoggedIn.observe(this) { notLogin ->
            if (notLogin) {
                showNeedLoginDialog()
            }
        }

        vm.isChildLoginRequired.observe(this) { isChildLoginRequired ->
            if (isChildLoginRequired) showMustLogoutDialog() else dialogManager = null
        }

        vm.loading.observe(this) { isLoading -> binding.loading.changeState(isLoading) }

        vm.hasUnverifiedChild.observe(this) { hasUnverified ->
            if (hasUnverified) showUnverifiedDialog()
        }

        vm.isChallengeExpired.observe(this) { hasEnded -> if (hasEnded) showEndChallengeDialog() }

        vm.isChallengeListEmpty.observe(this) { isEmpty -> if (isEmpty) showNoChallengeDialog() }
    }

    private fun showChallengeDetailFragment() {
        binding.bgChallenge.setImageResource(R.drawable.bg_login_info)
        showFragment(
            ChallengeDetailFragment()
                .setValue(
                    challengeDetail = vm.challengeDetail,
                    hasUserParticipated = vm.hasUserParticipated,
                    onStartClick = {
                        MusicManager.getInstance().muteMusic()
                        vm.checkUserCanParticipateInChallenge()
                    },
                    onLastChallengeWinnerClick = { link -> openUrlInBrowser(link) },
                    onOpenStoryClick = { id ->
                        StoryPlaybackActivity.playStory(
                            context = this@ChallengeActivity,
                            entityId = id,
                        )
                    },
                )
        )
    }

    private fun showChallengeQuestionFragment() {
        showFragment(
            ChallengeQuestionsFragment()
                .setValue(
                    challengeQuestionsList = vm.challengeQuestions,
                    singleChallengeQuestion = vm.singleChallengeQuestions,
                    selectedAnswerIds = vm.selectedAnswerIds,
                    firstQuestion = vm.isFirstQuestion,
                    lastQuestion = vm.isLastQuestion,
                    questionNum = vm.questionNum,
                    isSubmitAnswerSuccessful = vm.isSubmitAnswerSuccessful,
                    onNextQuestionClick = vm::handleNextQuestionClick,
                    onPreviousQuestionClick = { vm.handlePreviousQuestionClick() },
                    onRegisterQuestionClick = {
                        vm.handleNextQuestionClick(it)
                        showSubmitAnswerDialog()
                    },
                )
        )
    }

    @SuppressLint("MissingPermission")
    private fun showChallengeFileQuestionFragment() {
        binding.bgChallenge.setImageResource(R.drawable.bg_challenge)
        showFragment(
            ChallengeFileQuestionFragment()
                .setValue(
                    question = vm.singleChallengeQuestions,
                    recorderManager = vm.getRecorderManager(),
                    audioPlayTimer = vm.audioPlayTimer,
                    audioDuration = vm.audioDuration,
                    isAudioPlayed = vm.isAudioPlayed,
                    fileReadState = vm.fileReadState,
                    onStartRecordVoiceClick = {
                        MusicManager.getInstance().muteMusic()
                        checkAudioPermissionAndStart(this) {
                            vm.startRecording(this@ChallengeActivity)
                        }
                    },
                    onPauseRecordVoiceClick = { vm.pauseRecording() },
                    onResumeRecordVoiceClick = { vm.resumeRecording() },
                    onStopRecordVoiceClick = { vm.stopRecording() },
                    onPlayAudioClick = { vm.handlePlayOrPauseClick() },
                    onPauseAudioClick = { vm.handlePlayOrPauseClick() },
                    onStopAudioClick = { vm.stopAudio() },
                    onAudioProgressChanged = { vm.seekToSelectedPosition(it) },
                    onSubmitAudioClick = { showSubmitAudioAnswerDialog() },
                    onRerecordAgainClick = { vm.removeAudioAnswer() },
                    onSelectFileClick = { openFilePicker() },
                    onSendFileClick = { showSubmitFileAnswerDialog() },
                    onRemoveUploadedFileClick = { vm.removeAudioAnswer() },
                )
        )
    }

    private fun showChallengeSummeryFragment() {
        showFragment(
            ChallengeSummeryFragment()
                .setValue(
                    challengeSummery = vm.challengeDetail,
                    onShowWinnerClick = { link -> openUrlInBrowser(link) },
                    onRemindMeClick = {
                        // Disabled: reminder API trigger from summary screen is intentionally off.
                        // vm.remindNextChallenge()
                    },
                )
        )
    }

    private fun showSubmitAnswerDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            titleRes = R.string.challenge_submit_answer_dialog_title_text,
            message = getString(R.string.challenge_submit_answer_dialog_desc_text),
            positiveButtonTextRes = R.string.challenge_submit_answer_positive_button_text,
            negativeButtonTextRes = R.string.challenge_negative_button_text,
            onPositive = { vm.submitAnswer() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = vm.isNightMode(),
        )
    }

    private fun showSubmitAudioAnswerDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            titleRes = R.string.challenge_submit_audio_answer_dialog_title_text,
            message = getString(R.string.challenge_submit_audio_answer_dialog_desc_text),
            positiveButtonTextRes = R.string.challenge_submit_answer_positive_button_text,
            negativeButtonTextRes = R.string.challenge_negative_button_text,
            onPositive = { vm.uploadAnswerFile() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = vm.isNightMode(),
        )
    }

    private fun showSubmitFileAnswerDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            titleRes = R.string.challenge_submit_file_answer_dialog_title_text,
            message = getString(R.string.challenge_submit_file_answer_dialog_desc_text),
            positiveButtonTextRes = R.string.challenge_submit_answer_positive_button_text,
            negativeButtonTextRes = R.string.challenge_negative_button_text,
            onPositive = { vm.uploadAnswerFile() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = vm.isNightMode(),
        )
    }

    private fun showBackConfirmDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.challenge_back_to_last_state_dialog_text),
            positiveButtonTextRes = R.string.challenge_back_to_last_state_positive_button_text,
            negativeButtonTextRes = R.string.challenge_negative_button_text,
            onPositive = { vm.backToTheLastState() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = vm.isNightMode(),
        )
    }

    private fun showUnverifiedDialog() {
        DialogManager.showInformationDialog(
            context = this@ChallengeActivity,
            message = getString(R.string.challenge_has_unverified_dialog_text),
            positiveButtonTextRes = R.string.challenge_has_unverified_button_text,
            onPositive = { openUrlInBrowser("https://zypod.ir/") },
        )
    }

    private fun showMustLogoutDialog() {
        dialogManager = DialogManager
        dialogManager?.showLogOutDialog(
            this,
            getString(R.string.activity_home_must_logout_authorized_children),
            onPositive = {},
            onDismiss = { vm.logout() },
            closeDialogWhenClickOutside = false,
            nightMode = false,
        )
    }

    private fun showNeedLoginDialog() {
        dialogManager = DialogManager
        dialogManager?.showConfirmationDialog(
            context = this,
            message = getString(R.string.challenge_need_login_text),
            positiveButtonTextRes = R.string.button_login_text,
            negativeButtonTextRes = R.string.button_not_now_text,
            onPositive = { showLoginActivity(false) },
            onNegative = {
                if (!musicPreferenceViewModel.isBackgroundMusicMuted()) {
                    MusicManager.getInstance().unMuteMusic()
                }
            },
            closeDialogWhenClickOutside = true,
            nightMode = vm.isNightMode(),
        )
    }

    private fun showEndChallengeDialog() {
        DialogManager.showInformationDialog(
            context = this@ChallengeActivity,
            titleRes = R.string.challenge_has_ended_title_text,
            message = getString(R.string.challenge_has_ended_desc_text),
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }

    private fun showNoChallengeDialog() {
        DialogManager.showInformationDialog(
            context = this@ChallengeActivity,
            message = getString(R.string.challenge_empty_list_text),
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.challengeContainer, false)
    }

    // audio permission
    fun checkAudioPermissionAndStart(activity: Activity, startRecording: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (
                ActivityCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO) !=
                    PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    1001,
                )
            } else {
                startRecording()
            }
        } else {
            startRecording()
        }
    }

    @SuppressLint("MissingPermission")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                vm.startRecording(this)
            }
        }
    }

    // file permission
    fun openFilePicker() {
        clearAllPersistedPermissions()
        pickAudioFile.launch(arrayOf("audio/*"))
    }

    private val pickAudioFile =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) {
                vm.onFileReadCanceled()
                return@registerForActivityResult
            }

            val fileSize = getFileSize(uri)

            if (fileSize > vm.getMaxSizeBytes()) {
                vm.onFileReadError(getString(R.string.challenge_file_size_error_text))
                return@registerForActivityResult
            }

            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            val currentPerms = contentResolver.persistedUriPermissions

            if (currentPerms.none { it.uri == uri }) {
                try {
                    contentResolver.takePersistableUriPermission(uri, flags)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            readFileWithProgressState(uri)
        }

    fun clearAllPersistedPermissions() {
        val pm = contentResolver.persistedUriPermissions
        pm.forEach {
            try {
                contentResolver.releasePersistableUriPermission(
                    it.uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun readFileWithProgressState(uri: Uri) {
        try {
            vm.onFileReadStart()

            val inputStream =
                contentResolver.openInputStream(uri)
                    ?: run {
                        vm.onFileReadError(getString(R.string.challenge_open_file_error_text))
                        return
                    }

            val fileSize = contentResolver.openFileDescriptor(uri, "r")?.statSize ?: -1

            if (fileSize <= 0) {
                vm.onFileReadCompleted(inputStream.readBytes())
                return
            }

            val buffer = ByteArray(4096)
            val output = ByteArrayOutputStream()

            var totalRead = 0L
            var read: Int
            var lastPercent = -1

            while (inputStream.read(buffer).also { read = it } != -1) {

                if (isCancelled.get()) {
                    vm.onFileReadCanceled()
                    return
                }

                output.write(buffer, 0, read)
                totalRead += read

                val percent = ((totalRead * 100) / fileSize).toInt()

                if (percent != lastPercent) {
                    vm.onFileReadProgress(
                        percent = percent,
                        bytesRead = totalRead,
                        totalSize = fileSize,
                    )
                    lastPercent = percent
                }
            }

            vm.onFileReadCompleted(output.toByteArray())
            vm.setAnswerFile(byteArrayToFile(output.toByteArray(), "challenge.mp3", this))
        } catch (e: Exception) {
            vm.onFileReadError(getString(R.string.challenge_resend_file_text))
        }
    }

    private fun byteArrayToFile(bytes: ByteArray, fileName: String, context: Context): File {
        val file = File(context.cacheDir, fileName)

        FileOutputStream(file).use { fos ->
            fos.write(bytes)
            fos.flush()
        }

        return file
    }

    private fun Context.getFileSize(uri: Uri): Long =
        contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex != -1 && cursor.moveToFirst()) {
                cursor.getLong(sizeIndex)
            } else {
                -1L
            }
        } ?: -1L

    override fun onDestroy() {
        super.onDestroy()
        vm.removeAudioAnswer()
    }
}
