package id.my.jvm.customerregistration.ui.registration

import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.domain.model.Field
import id.my.jvm.customerregistration.domain.validation.CustomerFormValidator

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
 * Seluruh state alur pendaftaran dalam satu objek immutable (UI = f(state)).
 * Hanya [RegistrationViewModel] yang boleh mengubahnya. Step aktif ditentukan oleh destination navigasi.
 */
data class RegistrationUiState(
    val form: CustomerForm = CustomerForm(),
    /** Step yang error-nya sedang ditampilkan (setelah user menekan "Lanjut"). */
    val errorStep: Int? = null,
    val submitting: Boolean = false,
    /** Event sukses: id customer baru. Dikosongkan setelah NavHost bernavigasi. */
    val registeredCustomerId: Long? = null,
    /** Pesan gagal submit; dikosongkan setelah Snackbar tampil. */
    val submitError: String? = null,
    val provinces: List<String> = emptyList(),
    val cities: List<String> = emptyList(),
) {
    fun errorsFor(step: Int): Map<Field, String> =
        if (errorStep == step) CustomerFormValidator.validateStep(step, form) else emptyMap()

    companion object {
        val STEPS = listOf("Data Pribadi", "Kontak & Alamat", "Akun")
        val LAST_STEP = STEPS.lastIndex
    }
}
