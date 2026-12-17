package id.my.jvm.customerregistration.ui.registration

import id.my.jvm.customerregistration.data.CustomerForm
import id.my.jvm.customerregistration.data.CustomerFormValidator
import id.my.jvm.customerregistration.data.Field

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
 * Seluruh state layar pendaftaran dalam satu objek immutable (UI = f(state)).
 * Hanya [RegistrationViewModel] yang boleh mengubahnya.
 */
data class RegistrationUiState(
    val form: CustomerForm = CustomerForm(),
    val step: Int = 0,
    /** Error hanya ditampilkan setelah user menekan "Lanjut" pada step tersebut. */
    val showErrors: Boolean = false,
    val submitting: Boolean = false,
    val submitted: Boolean = false,
) {
    val errors: Map<Field, String>
        get() = if (showErrors) CustomerFormValidator.validateStep(step, form) else emptyMap()

    val isLastStep: Boolean get() = step == STEPS.lastIndex

    companion object {
        val STEPS = listOf("Data Pribadi", "Kontak & Alamat", "Akun")
    }
}
