package ir.truelearn.digikala

import androidx.lifecycle.viewModelScope
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.feature.profile.ProfileViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.doSuspendableAnswer

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login() should update loginResponse on successful login`() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val viewModel = ProfileViewModel(repository, SessionStore(SessionRegressionTest.MemoryPreferences()))
        val loginRequest = LoginRequest("test_phone", "test_password")
        val loginResponse = LoginResponse("test_phone", "test_id", "test_name", "test_role", "test_token")
        val successResult = NetworkResult.Success("success_message", loginResponse)
        val pendingResponse = CompletableDeferred<NetworkResult<LoginResponse>>()
        `when`(repository.login(loginRequest)).doSuspendableAnswer { pendingResponse.await() }

        viewModel.onPhoneChange(loginRequest.phone)
        viewModel.onPasswordChange(loginRequest.password)
        viewModel.login()
        runCurrent()

        assertTrue(viewModel.signIn.value.submitting)
        assertTrue(viewModel.signIn.value.result is NetworkResult.Loading)

        pendingResponse.complete(successResult)
        runCurrent()
        assertFalse(viewModel.signIn.value.submitting)
        assertEquals(successResult, viewModel.signIn.value.result)
    }

    @Test
    fun rejectedLoginClearsLoadingAndAllowsRetry() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val request = LoginRequest("fixture-phone", "fixture-password")
        val rejected = NetworkResult.Error<LoginResponse>("rejected")
        val accepted = NetworkResult.Success("ok", LoginResponse("fixture-phone", "u1", "Fixture", "buyer", "session-fixture"))
        `when`(repository.login(request)).thenReturn(rejected, accepted)
        val viewModel = ProfileViewModel(repository, SessionStore(SessionRegressionTest.MemoryPreferences()))
        viewModel.onPhoneChange(request.phone)
        viewModel.onPasswordChange(request.password)

        viewModel.login()
        runCurrent()
        assertEquals(rejected, viewModel.signIn.value.result)
        assertFalse(viewModel.signIn.value.submitting)
        viewModel.login()
        runCurrent()
        assertEquals(accepted, viewModel.signIn.value.result)
        assertFalse(viewModel.signIn.value.submitting)
    }

    @Test
    fun cancellationClearsLoadingWithoutPublishingAResponse() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val request = LoginRequest("fixture-phone", "fixture-password")
        val result = CompletableDeferred<NetworkResult<LoginResponse>>()
        `when`(repository.login(request)).doSuspendableAnswer { result.await() }
        val viewModel = ProfileViewModel(repository, SessionStore(SessionRegressionTest.MemoryPreferences()))
        viewModel.onPhoneChange(request.phone)
        viewModel.onPasswordChange(request.password)
        viewModel.login()
        runCurrent()
        assertTrue(viewModel.signIn.value.submitting)

        viewModel.viewModelScope.cancel()
        runCurrent()
        assertFalse(viewModel.signIn.value.submitting)
        assertTrue(viewModel.signIn.value.result is NetworkResult.Loading)
    }

    @Test
    fun editingIdentifierCancelsTheSinglePendingRequestAndDiscardsPassword() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val store = SessionStore(SessionRegressionTest.MemoryPreferences())
        val request = LoginRequest("sample@example.invalid", " example-only ")
        val accepted = NetworkResult.Success("fixture", LoginResponse(request.phone, "u1", "Fixture", "buyer", "session-fixture"))
        val response = CompletableDeferred<NetworkResult<LoginResponse>>()
        var calls = 0
        `when`(repository.login(request)).doSuspendableAnswer {
            calls++
            response.await()
        }
        val model = ProfileViewModel(repository, store)
        model.onPhoneChange(request.phone)
        model.showPasswordForm()
        model.onPasswordChange(request.password)
        model.login()
        model.login()
        runCurrent()
        assertEquals(1, calls)
        model.editSignInIdentifier()
        response.complete(accepted)
        runCurrent()
        assertEquals(request.phone, model.signIn.value.phone)
        assertEquals("", model.signIn.value.password)
        assertFalse(model.signIn.value.showPassword)
        assertFalse(model.signIn.value.submitting)
        assertFalse(store.state.value.signedIn)
    }
}
