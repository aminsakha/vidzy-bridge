package ir.kidzyland.story.feature.login.phonenumber

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.auth.OTP
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.auth.RequestOTPForParentUseCase
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.story.feature.login.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneNumberViewModelTest {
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
    fun `phone validation accepts only an exact Iranian mobile number`() {
        assertEquals(PhoneNumberContract.ValidationError.EMPTY, validatePhoneNumber(""))
        assertEquals(PhoneNumberContract.ValidationError.INVALID, validatePhoneNumber("9123456789"))
        assertEquals(PhoneNumberContract.ValidationError.INVALID, validatePhoneNumber("0912345678a"))
        assertEquals(PhoneNumberContract.ValidationError.INVALID, validatePhoneNumber("08123456789"))
        assertNull(validatePhoneNumber("09123456789"))
    }

    @Test
    fun `submit is disabled until the initial configuration is loaded`() = runTest(testDispatcher) {
        val viewModel = createViewModel(FakeAuthRepository())

        assertFalse(viewModel.uiState.value.canSubmit)
        viewModel.onAction(PhoneNumberContract.Action.InitialDataRequested)
        runCurrent()
        viewModel.onAction(PhoneNumberContract.Action.MobileNumberChanged("09123456789"))

        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `duplicate submit starts only one OTP request`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        val requestResult = CompletableDeferred<Result<OTP>>()
        repository.requestOtpBlock = { requestResult.await() }
        val viewModel = createViewModel(repository)
        viewModel.onAction(PhoneNumberContract.Action.InitialDataRequested)
        runCurrent()
        viewModel.onAction(PhoneNumberContract.Action.MobileNumberChanged("09123456789"))

        val effect = async { viewModel.sideEffect.first() }
        runCurrent()
        viewModel.onAction(PhoneNumberContract.Action.SubmitClicked)
        viewModel.onAction(PhoneNumberContract.Action.SubmitClicked)
        runCurrent()

        assertEquals(1, repository.requestOtpCalls)
        requestResult.complete(Result.Success(OTP(keyId = "secret-key", expiresIn = 75)))
        runCurrent()
        assertEquals(
            PhoneNumberContract.Effect.NavigateToOtp("09123456789", 75),
            effect.await(),
        )
    }

    private fun createViewModel(repository: FakeAuthRepository) =
        PhoneNumberViewModel(
            getSavedMobileNumberUseCase = GetSavesMobileNumberUseCase(repository),
            getRemoteConfigUseCase = GetRemoteConfigUseCase(FakeBaseInfoRepository()),
            requestOtpForParentUseCase = RequestOTPForParentUseCase(repository),
            sendEventUseCase = RecordingEventUseCase(),
        )
}
