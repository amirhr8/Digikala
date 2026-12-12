package ir.truelearn.digikala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.core.session.SessionStore
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DataStoreViewModel @Inject constructor(private val store: SessionStore) : ViewModel() {
    fun saveUserLanguage(value: String) = viewModelScope.launch { store.setLanguage(value) }

    fun saveUserAddressIndex(index: Int) = viewModelScope.launch { store.setAddressIndex(index) }

    fun saveUserName(name: String) {
        val account = store.state.value.account
        viewModelScope.launch { store.setName(account, name) }
    }
}
