package id.my.jvm.customerregistration.domain.validation

import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.domain.model.Field
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.55
 */

/** Validator kini Kotlin murni, jadi cukup diuji dengan JUnit biasa tanpa emulator. */
class CustomerFormValidatorTest {

    private fun millisOf(date: LocalDate) = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private val validForm = CustomerForm(
        fullName = "Budi Santoso",
        nik = "3273010101900001",
        birthPlace = "Bandung",
        birthDateMillis = millisOf(LocalDate.of(1990, 1, 1)),
        gender = "Laki-laki",
        email = "budi@email.com",
        phone = "081234567890",
        address = "Jl. Merdeka No. 10",
        province = "Jawa Barat",
        city = "Bandung",
        postalCode = "40111",
        username = "budi_s",
        password = "rahasia123",
        confirmPassword = "rahasia123",
        agreeTerms = true,
    )

    @Test
    fun `form valid lolos di semua step`() {
        (0..2).forEach { step ->
            assertTrue("step $step", CustomerFormValidator.validateStep(step, validForm).isEmpty())
        }
    }

    @Test
    fun `NIK harus 16 digit`() {
        val errors = CustomerFormValidator.validateStep(0, validForm.copy(nik = "123"))
        assertEquals("NIK harus 16 digit angka", errors[Field.Nik])
    }

    @Test
    fun `usia di bawah 17 tahun ditolak`() {
        val errors = CustomerFormValidator.validateStep(
            0,
            validForm.copy(birthDateMillis = millisOf(LocalDate.now().minusYears(10))),
        )
        assertEquals("Usia minimal 17 tahun", errors[Field.BirthDate])
    }

    @Test
    fun `email tidak valid ditolak tanpa android Patterns`() {
        listOf("budi", "budi@", "budi@email", "@email.com").forEach { email ->
            val errors = CustomerFormValidator.validateStep(1, validForm.copy(email = email))
            assertEquals(email, "Format email tidak valid", errors[Field.Email])
        }
    }

    @Test
    fun `nomor HP harus diawali 08`() {
        val errors = CustomerFormValidator.validateStep(1, validForm.copy(phone = "6281234567890"))
        assertEquals("Nomor HP diawali 08, 10–13 digit", errors[Field.Phone])
    }

    @Test
    fun `konfirmasi password harus sama dan syarat wajib disetujui`() {
        val errors = CustomerFormValidator.validateStep(
            2,
            validForm.copy(confirmPassword = "beda12345", agreeTerms = false),
        )
        assertEquals("Konfirmasi password tidak sama", errors[Field.ConfirmPassword])
        assertEquals("Anda harus menyetujui syarat & ketentuan", errors[Field.AgreeTerms])
    }

    @Test
    fun `skor kekuatan password`() {
        assertEquals(0, CustomerFormValidator.passwordStrength(""))
        assertEquals(2, CustomerFormValidator.passwordStrength("rahasia123"))
        assertEquals(4, CustomerFormValidator.passwordStrength("Rahasia123!"))
    }
}
