package id.my.jvm.customerregistration.domain.repository

import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.model.Customer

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

/** Satu pintu akses data customer. Implementasinya ada di data layer. */
interface CustomerRepository {
    suspend fun register(customer: Customer, password: String): AppResult<Customer>

    suspend fun getCustomer(id: Long): AppResult<Customer>
}
