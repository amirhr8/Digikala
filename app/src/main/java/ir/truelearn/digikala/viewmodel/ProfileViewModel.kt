package ir.truelearn.digikala.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.checkout.OrderFullDetail
import ir.truelearn.digikala.data.model.home.AmazingItem
import ir.truelearn.digikala.data.model.home.MainCategory
import ir.truelearn.digikala.data.model.home.Slider
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.model.prfile.SetUserNameRequest
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.HomeRepository
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.ui.screens.profile.ProfileScreenState
import ir.truelearn.digikala.util.Constants
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repository: ProfileRepository) :
    ViewModel() {
    //sharedViewModel
    var screenState by mutableStateOf(ProfileScreenState.LOGIN_STATE)

    var inputPhoneState by mutableStateOf("")
    var inputPasswordState by mutableStateOf("")
    var loadingState by mutableStateOf(false)

    val loginResponse = MutableStateFlow<NetworkResult<LoginResponse>>(NetworkResult.Loading())

    val setUserNameResponse = MutableStateFlow<NetworkResult<String>>(NetworkResult.Loading())



    val orderItems =
        MutableStateFlow<NetworkResult<List<OrderFullDetail>>>(NetworkResult.Loading())


    private var loginJob: Job? = null

    fun login() {
        if (loginJob?.isActive == true) return
        loginJob = viewModelScope.launch {
            loadingState = true
            val loginRequest = LoginRequest(inputPhoneState, inputPasswordState)
            try {
                loginResponse.emit(repository.login(loginRequest))
            } finally {
                loadingState = false
            }
        }
    }


    suspend fun refreshToken(phone: String, password: String): NetworkResult<LoginResponse> =
        repository.login(LoginRequest(phone, password))

    fun finishLogout(clear: suspend () -> Unit) {
        loginJob?.cancel()
        viewModelScope.launch {
            inputPasswordState = ""
            inputPhoneState = ""
            loginResponse.value = NetworkResult.Loading()
            clear()
        }
    }

    fun setUserName (newUserName: SetUserNameRequest){
        viewModelScope.launch {
            setUserNameResponse.emit(repository.setUserName(newUserName))
        }
    }

    fun getUserOrders() {
        viewModelScope.launch {
            orderItems.emit(repository.getUserOrders(Constants.USER_TOKEN))
        }
    }

}
