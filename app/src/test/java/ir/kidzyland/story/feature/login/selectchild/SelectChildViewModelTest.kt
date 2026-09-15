package ir.kidzyland.story.feature.login.selectchild

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.profile.ChildLogin
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.story.feature.login.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SelectChildViewModelTest {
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
    fun `selection uses SSO identity and falls back to username`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = createViewModel(repository)
        viewModel.onAction(
            SelectChildContract.Action.Initialize(
                listOf(user(7, name = null, username = "fallback-name"))
            )
        )
        runCurrent()

        assertEquals("fallback-name", viewModel.uiState.value.authorizedChildren.single().name)
        viewModel.onAction(SelectChildContract.Action.ChildClicked(7))
        viewModel.onAction(SelectChildContract.Action.SubmitClicked)
        runCurrent()

        assertEquals(7L, repository.requestedChildSsoId)
        assertEquals("device-token", repository.requestedDeviceId)
    }

    @Test
    fun `loading disables selection and duplicate submit`() = runTest(testDispatcher) {
        val repository = FakeAuthRepository()
        val loginResult = CompletableDeferred<Result<ChildLogin>>()
        repository.childLoginBlock = { _, _ -> loginResult.await() }
        val viewModel = createViewModel(repository)
        viewModel.onAction(SelectChildContract.Action.Initialize(listOf(user(1), user(2))))
        runCurrent()
        viewModel.onAction(SelectChildContract.Action.ChildClicked(1))
        viewModel.onAction(SelectChildContract.Action.SubmitClicked)
        viewModel.onAction(SelectChildContract.Action.ChildClicked(2))
        viewModel.onAction(SelectChildContract.Action.SubmitClicked)
        runCurrent()

        assertEquals(1, repository.childLoginCalls)
        assertEquals(1L, viewModel.uiState.value.selectedChildSsoId)
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `child login error remains retryable and emits mapped message`() =
        runTest(testDispatcher) {
            val repository = FakeAuthRepository()
            repository.childLoginBlock = { _, _ -> Result.Error(Error.Internet) }
            val viewModel = createViewModel(repository)
            viewModel.onAction(SelectChildContract.Action.Initialize(listOf(user(9))))
            runCurrent()
            viewModel.onAction(SelectChildContract.Action.ChildClicked(9))
            val effect = async { viewModel.sideEffect.first() }
            runCurrent()

            viewModel.onAction(SelectChildContract.Action.SubmitClicked)
            runCurrent()

            assertTrue(effect.await() is SelectChildContract.Effect.ShowMessage)
            assertTrue(viewModel.uiState.value.errorMessage is UiText.StringResource)
            assertTrue(viewModel.uiState.value.canSubmit)
        }

    private fun createViewModel(repository: FakeAuthRepository) =
        SelectChildViewModel(
            loginAuthorizedChildUseCase = LoginAuthorizedChildUseCase(repository),
            loginDeviceTokenProvider = FakeLoginDeviceTokenProvider(),
            sendEventUseCase = RecordingEventUseCase(),
        )
}
