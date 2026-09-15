package ir.kidzyland.story.feature.login.otp

import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.auth.VerifyOtpForParent
import ir.kidzyland.domain.usecases.auth.*
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.feature.login.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OtpViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `OTP validation requires exactly six digits`() {
        assertTrue(validateOtpCode("123456"))
        assertTrue(!validateOtpCode("12345"))
        assertTrue(!validateOtpCode("12345a"))
        assertEquals("01 : 37", formatOtpCountdown(97))
    }

    @Test
    fun `authorized children classify zero one and multiple branches`() {
        assertTrue(resolveAuthorizedChildren(emptyList()) is OtpContract.AuthorizedChildrenResolution.Parent)
        assertTrue(
            resolveAuthorizedChildren(listOf(user(1))) is
                OtpContract.AuthorizedChildrenResolution.SingleChild
        )
        assertTrue(
            resolveAuthorizedChildren(listOf(user(1), user(2))) is
                OtpContract.AuthorizedChildrenResolution.SelectChildren
        )
    }

    @Test
    fun `sixth digit auto submits once and EmptyResult completes parent login`() =
        runTest(testDispatcher) {
            val repository = FakeAuthRepository()
            repository.authorizedChildrenResult = Result.Success(emptyList())
            val viewModel = createViewModel(repository)
            viewModel.onAction(OtpContract.Action.InitializeOtpSession("09123456789", 120))
            runCurrent()
            val effect = async { viewModel.sideEffect.first { it is OtpContract.Effect.FinishLogin } }
            runCurrent()

            viewModel.onAction(OtpContract.Action.OtpCodeChanged("123456"))
            viewModel.onAction(OtpContract.Action.SubmitClicked)
            runCurrent()

            assertEquals(1, repository.verifyOtpCalls)
            assertTrue(effect.await() is OtpContract.Effect.FinishLogin)
        }

    @Test
    fun `countdown unlocks resend and backend expiry restarts it`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        repository.requestOtpBlock = { Result.Success(ir.kidzyland.domain.models.auth.OTP("key", 5)) }
        val events = RecordingEventUseCase()
        val viewModel = createViewModel(repository, events)
        viewModel.onAction(OtpContract.Action.InitializeOtpSession("09123456789", 2))
        runCurrent()

        advanceTimeBy(2_000)
        runCurrent()
        assertTrue(viewModel.uiState.value.canResend)

        viewModel.onAction(OtpContract.Action.OtpCodeChanged("123"))
        viewModel.onAction(OtpContract.Action.ResendClicked)
        runCurrent()

        assertEquals(1, repository.requestOtpCalls)
        assertEquals(5, viewModel.uiState.value.remainingSeconds)
        assertEquals("", viewModel.uiState.value.otpCode)
        assertTrue(events.events.any { it is AppAnalyticsEvents.RequestOtp })
    }

    @Test
    fun `one authorized child logs in with its SSO id and current device token`() =
        runTest(testDispatcher) {
            val repository = FakeAuthRepository()
            repository.authorizedChildrenResult = Result.Success(listOf(user(42, name = "سارا")))
            val viewModel = createViewModel(repository)
            viewModel.onAction(OtpContract.Action.InitializeOtpSession("09123456789", 120))
            runCurrent()
            val effect = async { viewModel.sideEffect.first { it is OtpContract.Effect.FinishLogin } }
            runCurrent()

            viewModel.onAction(OtpContract.Action.OtpCodeChanged("123456"))
            runCurrent()

            assertEquals(42L, repository.requestedChildSsoId)
            assertEquals("device-token", repository.requestedDeviceId)
            assertEquals(OtpContract.Effect.FinishLogin("سارا"), effect.await())
        }

    @Test
    fun `verification error clears loading and emits a message`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        repository.verifyOtpBlock = { _, _ -> Result.Error(Error.ServerError("wrong code")) }
        val viewModel = createViewModel(repository)
        viewModel.onAction(OtpContract.Action.InitializeOtpSession("09123456789", 120))
        runCurrent()
        val effect = async { viewModel.sideEffect.first { it is OtpContract.Effect.ShowMessage } }
        runCurrent()

        viewModel.onAction(OtpContract.Action.OtpCodeChanged("123456"))
        runCurrent()

        assertTrue(!viewModel.uiState.value.isLoading)
        assertTrue(effect.await() is OtpContract.Effect.ShowMessage)
    }

    @Test
    fun `in-flight auto submit cannot verify twice`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        val verification = CompletableDeferred<Result<VerifyOtpForParent>>()
        repository.verifyOtpBlock = { _, _ -> verification.await() }
        val viewModel = createViewModel(repository)
        viewModel.onAction(OtpContract.Action.InitializeOtpSession("09123456789", 120))
        runCurrent()

        viewModel.onAction(OtpContract.Action.OtpCodeChanged("123456"))
        viewModel.onAction(OtpContract.Action.SubmitClicked)
        runCurrent()

        assertEquals(1, repository.verifyOtpCalls)
    }

    private fun createViewModel(
        repository: FakeAuthRepository,
        events: RecordingEventUseCase = RecordingEventUseCase(),
    ) =
        OtpViewModel(
            requestOtpForParentUseCase = RequestOTPForParentUseCase(repository),
            verifyOtpForParentUseCase = VerifyOtpForParentUseCase(repository),
            getAuthorizedChildrenUseCase =
                GetAuthorizedChildrenUseCase(
                    repository,
                    GetUserProfileUseCase(FakeProfileRepository()),
                ),
            loginAuthorizedChildUseCase = LoginAuthorizedChildUseCase(repository),
            loginDeviceTokenProvider = FakeLoginDeviceTokenProvider(),
            sendEventUseCase = events,
        )
}
