package id.my.jvm.customerregistration.data.repository

import id.my.jvm.customerregistration.domain.model.AppError
import id.my.jvm.customerregistration.domain.model.AppResult
import id.my.jvm.customerregistration.domain.model.Customer
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.59
 */

class FakeCustomerRepositoryTest {

    private val repository = FakeCustomerRepository(latencyMs = 0)

    private val customer = Customer(
        fullName = "Budi Santoso",
        nik = "3273010101900001",
        birthPlace = "Bandung",
        birthDate = LocalDate.of(1990, 1, 1),
        gender = "Laki-laki",
        email = "budi@email.com",
        phone = "081234567890",
        address = "Jl. Merdeka No. 10",
        province = "Jawa Barat",
        city = "Bandung",
        postalCode = "40111",
        username = "budi_s",
        subscribeNewsletter = false,
    )

    @Test
    fun `customer yang didaftarkan bisa diambil lagi berdasarkan id`() = runTest {
        val registered = repository.register(customer, "rahasia123") as AppResult.Ok

        assertEquals(1L, registered.data.id)
        assertEquals(AppResult.Ok(registered.data), repository.getCustomer(1L))
    }

    @Test
    fun `username yang sama tidak bisa didaftarkan dua kali`() = runTest {
        repository.register(customer, "rahasia123")

        assertEquals(AppResult.Err(AppError.USERNAME_TAKEN), repository.register(customer.copy(nik = "1"), "x"))
    }

    @Test
    fun `id yang tidak ada menghasilkan NOT_FOUND`() = runTest {
        assertEquals(AppResult.Err(AppError.NOT_FOUND), repository.getCustomer(99L))
    }
}
