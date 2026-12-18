package id.my.jvm.customerregistration.ui.success

import id.my.jvm.customerregistration.domain.model.Customer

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

/** Status layar sukses saling eksklusif, sehingga dimodelkan sebagai sealed interface. */
sealed interface SuccessUiState {
    data object Loading : SuccessUiState
    data class Loaded(val customer: Customer) : SuccessUiState
    data object NotFound : SuccessUiState
}
