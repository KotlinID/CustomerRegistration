package id.my.jvm.customerregistration.ui.registration

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.my.jvm.customerregistration.App
import id.my.jvm.customerregistration.domain.model.AppError
import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.domain.model.toCustomer
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import id.my.jvm.customerregistration.domain.repository.RegionRepository
import id.my.jvm.customerregistration.domain.validation.CustomerFormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.51
 */

/**
 * State holder alur pendaftaran: menyimpan [RegistrationUiState] dan logika presentasi
 * (validasi per step, submit). Di-scope ke RegistrationGraph sehingga dipakai bersama oleh ketiga step.
 *
 * Form disimpan ke [SavedStateHandle] agar bertahan saat process death.
 * Password sengaja tidak ikut disimpan.
 *
 * Dependency diterima lewat constructor (interface), sehingga mudah diganti fake saat test.
 */
class RegistrationViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val customerRepository: CustomerRepository,
    private val regionRepository: RegionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        restoredForm().let { form ->
            RegistrationUiState(
                form = form,
                provinces = regionRepository.provinces(),
                cities = regionRepository.cities(form.province),
            )
        },
    )
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onFormChange(form: CustomerForm) {
        _uiState.update { state ->
            if (form.province == state.form.province) {
                state.copy(form = form)
            } else {
                // Provinsi berganti: daftar kota diambil ulang dari repository,
                // kota direset bila tidak termasuk provinsi yang baru.
                val cities = regionRepository.cities(form.province)
                state.copy(form = form.copy(city = form.city.takeIf { it in cities }.orEmpty()), cities = cities)
            }
        }
        persist()
    }

    /**
     * Validasi satu step saat user menekan "Lanjut". Mengembalikan true bila valid;
     * navigasi ke step berikutnya dijalankan NavHost, bukan ViewModel.
     */
    fun validateStep(step: Int): Boolean {
        val valid = CustomerFormValidator.validateStep(step, _uiState.value.form).isEmpty()
        _uiState.update { it.copy(errorStep = if (valid) null else step) }
        return valid
    }

    /** Tombol "Daftar Sekarang" di step terakhir. */
    fun submit() {
        val state = _uiState.value
        if (state.submitting) return
        val invalidStep = RegistrationUiState.STEPS.indices.firstOrNull {
            CustomerFormValidator.validateStep(it, state.form).isNotEmpty()
        }
        if (invalidStep != null) {
            _uiState.update {
                it.copy(
                    errorStep = invalidStep,
                    submitError = if (invalidStep == RegistrationUiState.LAST_STEP) null
                    else "Lengkapi data pada langkah ${invalidStep + 1}",
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(submitting = true, errorStep = null, submitError = null) }
            val form = _uiState.value.form
            when (val result = customerRepository.register(form.toCustomer(), form.password)) {
                is AppResult.Ok -> _uiState.update { it.copy(submitting = false, registeredCustomerId = result.data.id) }
                is AppResult.Err -> _uiState.update { it.copy(submitting = false, submitError = result.error.toMessage()) }
            }
        }
    }

    /** Dipanggil UI setelah bernavigasi ke layar sukses. */
    fun onRegistrationHandled() {
        _uiState.update { it.copy(registeredCustomerId = null) }
    }

    /** Dipanggil UI setelah pesan error ditampilkan, agar tidak tampil ulang saat rotasi. */
    fun onSubmitErrorShown() {
        _uiState.update { it.copy(submitError = null) }
    }

    private fun persist() {
        val form = _uiState.value.form
        savedStateHandle[KEY_FORM] = Json.encodeToString(form.copy(password = "", confirmPassword = ""))
    }

    private fun restoredForm(): CustomerForm =
        savedStateHandle.get<String>(KEY_FORM)
            ?.let { runCatching { Json.decodeFromString<CustomerForm>(it) }.getOrNull() }
            ?: CustomerForm()

    private fun AppError.toMessage(): String = when (this) {
        AppError.USERNAME_TAKEN -> "Username sudah dipakai, silakan pilih yang lain"
        AppError.NETWORK -> "Periksa koneksi internet Anda"
        else -> "Terjadi kesalahan, silakan coba lagi"
    }

    companion object {
        internal const val KEY_FORM = "form"

        /** Factory untuk DI manual: dependency diambil dari AppContainer milik App. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as App).container
                RegistrationViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    customerRepository = container.customerRepository,
                    regionRepository = container.regionRepository,
                )
            }
        }
    }
}
