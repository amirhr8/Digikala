package ir.truelearn.digikala.feature.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val store: SessionStore,
    private val repository: ProfileRepository,
) : ViewModel() {
    val state = store.state

    fun initialize() {
        if (state.value.initialized || restoring) return
        restoring = true
        viewModelScope.launch {
            try {
                val credentials = store.restore() ?: return@launch
                repository.login(LoginRequest(credentials.phone, credentials.password)).data?.let {
                    store.saveRefresh(it, credentials)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep the locally restored session. The user can retry by signing in again.
            } finally {
                restoring = false
            }
        }
    }

    private var restoring = false
}
