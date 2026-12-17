package id.my.jvm.customerregistration.domain.model

import java.time.LocalDate

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.53
 */

/** Model bisnis customer: bersih dari anotasi framework dan dari detail form. */
data class Customer(
    val id: Long = 0,
    val fullName: String,
    val nik: String,
    val birthPlace: String,
    val birthDate: LocalDate,
    val gender: String,
    val email: String,
    val phone: String,
    val address: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val username: String,
    val subscribeNewsletter: Boolean,
)
