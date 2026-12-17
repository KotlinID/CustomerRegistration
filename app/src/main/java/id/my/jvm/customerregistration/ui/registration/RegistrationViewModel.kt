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
 * State holder layar pendaftaran: menyimpan [RegistrationUiState] dan logika presentasi
 * (validasi per step, pindah step, submit).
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
                step = savedStateHandle[KEY_STEP] ?: 0,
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

    /** Tombol "Lanjut" / "Daftar Sekarang". */
    fun onNext() {
        val state = _uiState.value
        if (state.submitting) return
        if (CustomerFormValidator.validateStep(state.step, state.form).isNotEmpty()) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        if (state.isLastStep) {
            submit()
        } else {
            _uiState.update { it.copy(step = it.step + 1, showErrors = false) }
            persist()
        }
    }

    /** Tombol "Kembali" dan tombol back sistem. */
    fun onBack() {
        val state = _uiState.value
        if (state.step == 0 || state.submitting) return
        _uiState.update { it.copy(step = it.step - 1, showErrors = false) }
        persist()
    }

    /** Tombol "Daftarkan Customer Lain" di layar sukses. */
    fun onRegisterAnother() {
        _uiState.update { RegistrationUiState(provinces = it.provinces) }
        persist()
    }

    /** Dipanggil UI setelah pesan error ditampilkan, agar tidak tampil ulang saat rotasi. */
    fun onSubmitErrorShown() {
        _uiState.update { it.copy(submitError = null) }
    }

    private fun submit() = viewModelScope.launch {
        _uiState.update { it.copy(submitting = true, showErrors = false, submitError = null) }
        val form = _uiState.value.form
        when (val result = customerRepository.register(form.toCustomer(), form.password)) {
            is AppResult.Ok -> _uiState.update { it.copy(submitting = false, submitted = true) }
            is AppResult.Err -> _uiState.update { it.copy(submitting = false, submitError = result.error.toMessage()) }
        }
    }

    private fun persist() {
        val state = _uiState.value
        savedStateHandle[KEY_FORM] = Json.encodeToString(state.form.copy(password = "", confirmPassword = ""))
        savedStateHandle[KEY_STEP] = state.step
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
        internal const val KEY_STEP = "step"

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
