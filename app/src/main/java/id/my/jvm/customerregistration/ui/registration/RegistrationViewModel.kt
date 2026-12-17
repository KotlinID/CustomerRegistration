package id.my.jvm.customerregistration.ui.registration

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.jvm.customerregistration.data.CustomerForm
import id.my.jvm.customerregistration.data.CustomerFormValidator
import kotlinx.coroutines.delay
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
 */
class RegistrationViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegistrationUiState(
            form = savedStateHandle.get<String>(KEY_FORM)?.let(::decodeForm) ?: CustomerForm(),
            step = savedStateHandle[KEY_STEP] ?: 0,
        ),
    )
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onFormChange(form: CustomerForm) {
        _uiState.update { it.copy(form = form) }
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
        _uiState.value = RegistrationUiState()
        persist()
    }

    private fun submit() = viewModelScope.launch {
        _uiState.update { it.copy(submitting = true, showErrors = false) }
        delay(SUBMIT_DELAY_MS) // Simulasi kirim data; diganti repository di langkah berikutnya.
        _uiState.update { it.copy(submitting = false, submitted = true) }
    }

    private fun persist() {
        val state = _uiState.value
        savedStateHandle[KEY_FORM] = Json.encodeToString(state.form.copy(password = "", confirmPassword = ""))
        savedStateHandle[KEY_STEP] = state.step
    }

    private fun decodeForm(json: String): CustomerForm? =
        runCatching { Json.decodeFromString<CustomerForm>(json) }.getOrNull()

    companion object {
        internal const val KEY_FORM = "form"
        internal const val KEY_STEP = "step"
        internal const val SUBMIT_DELAY_MS = 1_500L
    }
}
