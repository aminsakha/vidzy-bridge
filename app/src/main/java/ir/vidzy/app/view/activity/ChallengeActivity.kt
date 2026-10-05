package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityChallengeBinding
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.*
import ir.vidzy.app.viewmodel.ChallengeViewModel

@AndroidEntryPoint
class ChallengeActivity : BaseActivity() {

    private lateinit var binding: ActivityChallengeBinding
    private val vm: ChallengeViewModel by viewModels()
    private var dialogManager: DialogManager? = null

    companion object {

        private const val CHALLENGE_ID_EXTRA = "challenge_id_extra"
        private const val CHALLENGE_MODEL_EXTRA = "challenge_model_extra"
        private const val CHALLENGE_SOURCE_EXTRA = "challenge_source_extra"

        fun showChallengeDetail(
            context: Context?,
            entityId: Long,
            source: SourceScreens = SourceScreens.NAVIGATION,
        ) {
            context?.let { ctx ->
                val intent =
                    Intent(ctx, ChallengeActivity::class.java).apply {
                        putExtra(CHALLENGE_ID_EXTRA, entityId)
                        putExtra(CHALLENGE_SOURCE_EXTRA, source.name)
                    }
                ctx.startActivity(intent)
            }
        }

        fun showChallengeDetail(context: Context?, challenge: ChallengeUiModel) {
            context?.let { ctx ->
                val intent =
                    Intent(ctx, ChallengeActivity::class.java).apply {
                        putExtra(CHALLENGE_MODEL_EXTRA, challenge)
                    }
                ctx.startActivity(intent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        handleIntent()
        initView()
        initObserver()

        onBackPressedDispatcher.addCallback(this) { handleBackPressClick() }
    }

    private fun handleIntent() {
        vm.entryPoint = intent.getStringExtra(CHALLENGE_SOURCE_EXTRA)
            ?.let { name -> SourceScreens.entries.firstOrNull { it.name == name } }
            ?: SourceScreens.NAVIGATION
        intent.extras?.let { ext ->
            when {
                ext.containsKey(CHALLENGE_ID_EXTRA) ->
                    vm.setChallengeId(ext.getLong(CHALLENGE_ID_EXTRA))

                ext.containsKey(CHALLENGE_MODEL_EXTRA) ->
                    vm.setChallengeDataAndShowDetail(ext.getParcelable(CHALLENGE_MODEL_EXTRA))

                else -> finish()
            }
        }
    }

    private fun initView() =
        with(binding) { toolBar.backButton.setOnClickListener { handleBackPressClick() } }

    private fun handleBackPressClick() {
        if (vm.isChallengeQuestionState()) {
            showBackConfirmDialog()
            return
        }

        vm.backToTheLastState()
    }

    private fun initObserver() {

        vm.closeActivity.observe(this) { finish() }

        vm.challengeEnabled.observe(this) { enabled -> if (!enabled) showChallengeDisabledDialog() }

        vm.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        vm.successEvent.observe(this) { successEvent -> successEvent.showToast(this) }

        vm.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        vm.currentState.observe(this) { state ->
            when (state) {
                ChallengeViewModel.ChallengeState.CHALLENGE_DETAIL -> showChallengeDetailFragment()
                ChallengeViewModel.ChallengeState.CHALLENGE_SUMMERY ->
                    showChallengeSummeryFragment()

                ChallengeViewModel.ChallengeState.CHALLENGE_QUESTIONS_CARD ->
                    showChallengeCardQuestion()

                ChallengeViewModel.ChallengeState.CHALLENGE_QUESTIONS_CLASSIC ->
                    showChallengeClassicQuestion()
            }
        }

        vm.toolbarName.observe(this) { toolbarName ->
            binding.toolBar.titleTextView.text = toolbarName
        }

        vm.notLoggedIn.observe(this) { notLogin ->
            if (notLogin) {
                showLoginRequiredDialog()
            }
        }

        vm.loading.observe(this) { isLoading -> binding.challengeLoading.changeState(isLoading) }

        vm.hasUnverifiedChild.observe(this) { hasUnverified ->
            if (hasUnverified) showUnverifiedDialog()
        }

        vm.isChildLoginRequired.observe(this) { isChildLoginRequired ->
            if (isChildLoginRequired) showLoginWithChildRequiredDialog() else dialogManager = null
        }

        vm.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

        vm.isChallengeExpired.observe(this) { hasEnded -> if (hasEnded) showEndChallengeDialog() }
    }

    private fun showChallengeDetailFragment() {
        showFragment(
            ChallengeDetailFragment()
                .setValue(
                    challengeDetail = vm.challengeDetail,
                    hasUserParticipated = vm.hasUserParticipated,
                    onClick = { vm.checkUserCanParticipateInChallenge() },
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
                        // Disabled by product request: "Remind Me Next One" flow should not be
                        // callable.
                        // vm.remindChallengeMe()
                    },
                )
        )
    }

    private fun showChallengeCardQuestion() {
        showFragment(
            ChallengeCardQuestionsFragment()
                .setValue(
                    challengeQuestionsList = vm.challengeQuestions,
                    singleChallengeQuestion = vm.singleChallengeQuestions,
                    selectedAnswerIds = vm.selectedAnswerIds,
                    firstQuestion = vm.isFirstQuestion,
                    lastQuestion = vm.isLastQuestion,
                    questionNum = vm.questionNum,
                    isSubmitAnswerSuccessful = vm.isSubmitAnswerSuccessful,
                    invalidTextQuestionId = vm.invalidTextQuestionId,
                    onNextQuestionClick = vm::handleNextQuestionClick,
                    onPreviousQuestionClick = { vm.handlePreviousQuestionClick() },
                    onRegisterQuestionClick = {
                        vm.handleNextQuestionClick(it)
                        showSubmitAnswerDialog()
                    },
                    onValidateTextAnswer = vm::validateCurrentQuestionTextAnswer,
                )
        )
    }

    private fun showChallengeClassicQuestion() {
        showFragment(
            ChallengeClassicQuestionsFragment()
                .setValue(
                    challengeQuestionsList = vm.challengeQuestions,
                    invalidTextQuestionId = vm.invalidTextQuestionId,
                    onAddAnswer = vm::addAnswerToList,
                    onSubmitAnswerClick = ::showSubmitAnswerDialog,
                    onValidateAnswers = vm::validateClassicTextAnswers,
                )
        )
    }

    private fun showSubmitAnswerDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.challenge_submit_answer_dialog_text),
            positiveButtonTextRes = R.string.challenge_submit_answer_positive_button_text,
            negativeButtonTextRes = R.string.challenge_negative_button_text,
            onPositive = { vm.registerAnswer() },
            onNegative = {},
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

    private fun showLoginWithChildRequiredDialog() {
        dialogManager = DialogManager
        dialogManager?.showMustLogOutDialog(
            this,
            getString(R.string.activity_main_must_logout_authorized_children),
            onLogoutClicked = {},
            onDismiss = vm::logout,
        )
    }

    private fun showEndChallengeDialog() {
        DialogManager.showInformationDialog(
            context = this@ChallengeActivity,
            message = getString(R.string.challenge_has_ended_text),
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }

    private fun showChallengeDisabledDialog() {
        DialogManager.showInformationDialog(
            context = this@ChallengeActivity,
            message = getString(R.string.feature_disabled_dialog_text),
            positiveButtonTextRes = R.string.ok,
            onPositive = { finish() },
            onDismiss = { finish() },
        )
    }

    private fun showLoginRequiredDialog() {
        dialogManager = DialogManager
        dialogManager?.showInformationDialog(
            context = this@ChallengeActivity,
            message = getString(R.string.challenge_need_login_dialog_text),
            positiveButtonTextRes = R.string.challenge_need_login_button_text,
            onPositive = { showLoginActivity(false) },
        )
    }

    private fun showFragment(fragment: BaseFragment) {
        showFragment(fragment, R.id.challengeContainer, false)
    }
}
