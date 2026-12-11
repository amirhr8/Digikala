package ir.truelearn.digikala

import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.viewmodel.ProfileViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
}
