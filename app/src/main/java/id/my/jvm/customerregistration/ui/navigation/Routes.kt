package id.my.jvm.customerregistration.ui.navigation

import kotlinx.serialization.Serializable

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

/** Sub-graph alur pendaftaran 3 langkah. Seluruh alur dibuang dari back stack setelah sukses. */
@Serializable
object RegistrationGraph

@Serializable
object PersonalStep

@Serializable
object ContactStep

@Serializable
object AccountStep

/** Layar sukses hanya menerima id, lalu mengambil datanya dari repository. */
@Serializable
data class Success(val customerId: Long)
