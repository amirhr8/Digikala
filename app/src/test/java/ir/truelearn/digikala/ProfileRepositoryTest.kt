package ir.truelearn.digikala

import ir.truelearn.digikala.data.model.ResponseResult
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.remote.ProfileApiInterface
import ir.truelearn.digikala.repository.ProfileRepository
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import retrofit2.Response
import java.io.IOException

class ProfileRepositoryTest {

    // Mock ProfileApiInterface
    private val mockApiInterface = mock(ProfileApiInterface::class.java)

    // Create an instance of ProfileRepository using the mocked ProfileApiInterface
    private val repository = ProfileRepository(mockApiInterface)

    @Test
    fun `login() should return Success when API call is successful`() = runTest {
        // Prepare test data
        val loginRequest = LoginRequest("test_phone", "test_password")
        val loginResponse = LoginResponse("test_phone", "test_id", "test_name", "test_role", "test_token")
        val responseResult = ResponseResult("success_message", loginResponse, true)
        val successResponse = Response.success(responseResult)

        // Mock the API call
        `when`(mockApiInterface.login(loginRequest)).thenReturn(successResponse)

        // Perform the actual login() call
        val result = repository.login(loginRequest)

        // Verify the result
        assertTrue(result is NetworkResult.Success)
        assertEquals("success_message", result.message)
        assertEquals(loginResponse, result.data)
    }

    @Test
    fun `login() should return Error when API call is not successful`() = runTest {
        // Prepare test data
        val loginRequest = LoginRequest("test_phone", "test_password")
        val errorResponse =
            Response.error<ResponseResult<LoginResponse>>(400, "".toResponseBody())

        // Mock the API call
        `when`(mockApiInterface.login(loginRequest)).thenReturn(errorResponse)

        // Perform the actual login() call
        val result = repository.login(loginRequest)

        // Verify the result
        assertTrue(result is NetworkResult.Error)
        assertEquals(FailureKind.Http, (result as NetworkResult.Error).kind)
        assertEquals("Request failed (HTTP 400)", result.message)
    }

    @Test
    fun `login() should return Error when the network is unavailable`() = runTest {
        val loginRequest = LoginRequest("test_phone", "test_password")
        `when`(mockApiInterface.login(loginRequest)).thenAnswer {
            throw IOException("Network unavailable")
        }

        val result = repository.login(loginRequest)

        assertTrue(result is NetworkResult.Error)
        assertEquals(FailureKind.Network, (result as NetworkResult.Error).kind)
        assertEquals("Request failed", result.message)
    }
}
