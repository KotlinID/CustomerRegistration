package id.my.jvm.customerregistration.data.repository

import id.my.jvm.customerregistration.domain.model.AppError
import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.model.Customer
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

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

/**
 * Repository palsu (in-memory) untuk Sesi 2.
 * Data hilang saat proses aplikasi mati; di Sesi 3 diganti implementasi yang memanggil customer-api.
 */
class FakeCustomerRepository(
    private val latencyMs: Long,
) : CustomerRepository {

    /** Konstruktor yang dipakai Hilt; test memakai konstruktor utama dengan latensi 0. */
    @Inject
    constructor() : this(latencyMs = 1_500)


    private val mutex = Mutex()
    private val customers = mutableMapOf<Long, Customer>()
    private var nextId = 1L

    override suspend fun register(customer: Customer, password: String): AppResult<Customer> {
        delay(latencyMs) // simulasi latensi jaringan
        return mutex.withLock {
            val username = customer.username.lowercase()
            if (username in RESERVED_USERNAMES || customers.values.any { it.username.lowercase() == username }) {
                AppResult.Err(AppError.USERNAME_TAKEN)
            } else {
                val saved = customer.copy(id = nextId++)
                customers[saved.id] = saved
                AppResult.Ok(saved)
            }
        }
    }

    override suspend fun getCustomer(id: Long): AppResult<Customer> = mutex.withLock {
        customers[id]?.let { AppResult.Ok(it) } ?: AppResult.Err(AppError.NOT_FOUND)
    }

    companion object {
        /** Username yang dianggap sudah terpakai, untuk mencoba alur error. */
        val RESERVED_USERNAMES = setOf("admin", "root")
    }
}
