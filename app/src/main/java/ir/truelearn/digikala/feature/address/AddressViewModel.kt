package ir.truelearn.digikala.feature.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.address.AddAddressRequest
import ir.truelearn.digikala.data.model.address.UserAddress
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.AddressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(private val repository: AddressRepository) : ViewModel() {
    private val _userAddressList = MutableStateFlow<NetworkResult<List<UserAddress>>>(NetworkResult.Loading())
    val userAddressList = _userAddressList.asStateFlow()
    private val _addNewAddressResponse = MutableStateFlow<NetworkResult<String>>(NetworkResult.Loading())
    val addNewAddressResponse = _addNewAddressResponse.asStateFlow()
    private var listJob: Job? = null
    private var saveJob: Job? = null

    fun getUserAddressList(token: String) {
        listJob?.cancel()
        if (token.isBlank()) return
        listJob = viewModelScope.launch {
            val result = repository.getUserAddressList(token)
            ensureActive()
            _userAddressList.value = result
        }
    }

    fun setNewAddress(address: AddAddressRequest) {
        if (saveJob?.isActive == true || address.token == "null") return
        saveJob = viewModelScope.launch {
            _addNewAddressResponse.value = repository.setNewAddress(address)
        }
    }
}
