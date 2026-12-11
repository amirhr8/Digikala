package ir.truelearn.digikala

import androidx.lifecycle.viewModelScope
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.viewmodel.ProfileViewModel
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
        val viewModel = ProfileViewModel(repository)
        val loginRequest = LoginRequest("test_phone", "test_password")
        val loginResponse = LoginResponse("test_phone", "test_id", "test_name", "test_role", "test_token")
        val successResult = NetworkResult.Success("success_message", loginResponse)
        val pendingResponse = CompletableDeferred<NetworkResult<LoginResponse>>()
        `when`(repository.login(loginRequest)).doSuspendableAnswer { pendingResponse.await() }

        viewModel.inputPhoneState = loginRequest.phone
        viewModel.inputPasswordState = loginRequest.password
        viewModel.login()
        runCurrent()

        assertTrue(viewModel.loadingState)
        assertTrue(viewModel.loginResponse.value is NetworkResult.Loading)

        pendingResponse.complete(successResult)
        runCurrent()
        assertFalse(viewModel.loadingState)
        assertEquals(successResult, viewModel.loginResponse.value)
    }

    @Test
    fun rejectedLoginClearsLoadingAndAllowsRetry() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val request = LoginRequest("fixture-phone", "fixture-password")
        val rejected = NetworkResult.Error<LoginResponse>("rejected")
        val accepted = NetworkResult.Success("ok", LoginResponse("fixture-phone", "u1", "Fixture", "buyer", "session-fixture"))
        `when`(repository.login(request)).thenReturn(rejected, accepted)
        val viewModel = ProfileViewModel(repository)
        viewModel.inputPhoneState = request.phone
        viewModel.inputPasswordState = request.password

        viewModel.login()
        runCurrent()
        assertEquals(rejected, viewModel.loginResponse.value)
        assertFalse(viewModel.loadingState)
        viewModel.login()
        runCurrent()
        assertEquals(accepted, viewModel.loginResponse.value)
        assertFalse(viewModel.loadingState)
    }

    @Test
    fun cancellationClearsLoadingWithoutPublishingAResponse() = runTest {
        val repository = mock(ProfileRepository::class.java)
        val request = LoginRequest("fixture-phone", "fixture-password")
        val result = CompletableDeferred<NetworkResult<LoginResponse>>()
        `when`(repository.login(request)).doSuspendableAnswer { result.await() }
        val viewModel = ProfileViewModel(repository)
        viewModel.inputPhoneState = request.phone
        viewModel.inputPasswordState = request.password
        viewModel.login()
        runCurrent()
        assertTrue(viewModel.loadingState)

        viewModel.viewModelScope.cancel()
        runCurrent()
        assertFalse(viewModel.loadingState)
        assertTrue(viewModel.loginResponse.value is NetworkResult.Loading)
    }
}
