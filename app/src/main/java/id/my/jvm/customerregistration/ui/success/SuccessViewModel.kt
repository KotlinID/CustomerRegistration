package id.my.jvm.customerregistration.ui.success

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import id.my.jvm.customerregistration.App
import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import id.my.jvm.customerregistration.ui.navigation.Success
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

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
class SuccessViewModel(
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

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SuccessViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    customerRepository = (this[APPLICATION_KEY] as App).container.customerRepository,
                )
            }
        }
    }
}
