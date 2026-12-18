package id.my.jvm.customerregistration.ui.success

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import id.my.jvm.customerregistration.ui.navigation.Success
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.57
 */

/**
 * Membaca argumen navigasi [Success.customerId] dari [SavedStateHandle] lalu mengambil
 * data customer dari repository (kirim id, bukan objek besar).
 */
@HiltViewModel
class SuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    customerRepository: CustomerRepository,
) : ViewModel() {

    private val customerId = savedStateHandle.toRoute<Success>().customerId

    val uiState: StateFlow<SuccessUiState> = flow {
        emit(
            when (val result = customerRepository.getCustomer(customerId)) {
                is AppResult.Ok -> SuccessUiState.Loaded(result.data)
                is AppResult.Err -> SuccessUiState.NotFound
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuccessUiState.Loading)
}
