package ir.truelearn.digikala.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.checkout.OrderFullDetail
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.model.prfile.SetUserNameRequest
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SignInUiState(
    val phone: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val submitting: Boolean = false,
    val result: NetworkResult<LoginResponse> = NetworkResult.Loading(),
) {
    override fun toString(): String = "SignInUiState(showPassword=$showPassword, submitting=$submitting)"
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val session: SessionStore,
) : ViewModel() {
    private val _signIn = MutableStateFlow(SignInUiState())
    val signIn = _signIn.asStateFlow()

    private val _setUserNameResponse = MutableStateFlow<NetworkResult<String>>(NetworkResult.Loading())
    val setUserNameResponse = _setUserNameResponse.asStateFlow()

    private val _orderItems = MutableStateFlow<NetworkResult<List<OrderFullDetail>>>(NetworkResult.Loading())
    val orderItems = _orderItems.asStateFlow()
    private var loginJob: Job? = null
    private var loginAttempt = 0
    private var ordersJob: Job? = null
    private var nameJob: Job? = null

    fun onPhoneChange(value: String) = _signIn.update { it.copy(phone = value) }
    fun onPasswordChange(value: String) = _signIn.update {
        if (it.submitting || it.password == value) it else it.copy(password = value, result = NetworkResult.Loading())
    }

    fun editSignInIdentifier() {
        val identifier = _signIn.value.phone
        dismissSignIn()
        _signIn.value = SignInUiState(phone = identifier)
    }

    fun dismissSignIn() {
        loginAttempt++
        loginJob?.cancel()
        loginJob = null
        _signIn.value = SignInUiState()
    }
    fun showPasswordForm() = _signIn.update { it.copy(showPassword = true) }

    fun login() {
        if (loginJob?.isActive == true) return
        val credentials = LoginRequest(_signIn.value.phone, _signIn.value.password)
        val attempt = ++loginAttempt
        loginJob = viewModelScope.launch {
            _signIn.update { it.copy(submitting = true, result = NetworkResult.Loading()) }
            try {
                val result = repository.login(credentials)
                ensureActive()
                val user = result.data
                if (result is NetworkResult.Success && user != null) {
                    if (session.saveLogin(user, credentials.password)) {
                        _signIn.update { it.copy(password = "", result = result) }
                    } else {
                        _signIn.update { it.copy(result = NetworkResult.Error("Invalid session", kind = FailureKind.Authentication)) }
                    }
                } else {
                    _signIn.update { it.copy(result = result) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _signIn.update { it.copy(result = NetworkResult.Error("Session unavailable", kind = FailureKind.Storage)) }
            } finally {
                if (attempt == loginAttempt) _signIn.update { it.copy(submitting = false) }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        dismissSignIn()
        ordersJob?.cancel()
        nameJob?.cancel()
        viewModelScope.launch {
            session.clear()
            _signIn.value = SignInUiState()
            _orderItems.value = NetworkResult.Loading()
            onComplete()
        }
    }

    fun setUserName(firstName: String, lastName: String) {
        if (nameJob?.isActive == true) return
        val identity = session.state.value
        val token = identity.token ?: return
        val name = "$firstName - $lastName"
        nameJob = viewModelScope.launch {
            val result = repository.setUserName(SetUserNameRequest(token = token, name = name))
            ensureActive()
            if (result is NetworkResult.Success) session.setName(identity.account, name)
            _setUserNameResponse.value = result
        }
    }

    fun getUserOrders() {
        ordersJob?.cancel()
        val token = session.state.value.token
        _orderItems.value = NetworkResult.Loading()
        if (token == null) return
        ordersJob = viewModelScope.launch {
            val result = repository.getUserOrders(token)
            ensureActive()
            _orderItems.value = result
        }
    }
}
