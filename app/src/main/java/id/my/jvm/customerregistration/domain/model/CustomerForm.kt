package id.my.jvm.customerregistration.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 14/12/26
 * Time: 19.28
 */

/**
 * Input form pendaftaran customer: Kotlin murni, tanpa Android SDK.
 * `@Serializable` agar bisa disimpan ke SavedStateHandle oleh ViewModel.
 */
@Serializable
data class CustomerForm(
    // Step 1 - Data Pribadi
    val fullName: String = "",
    val nik: String = "",
    val birthPlace: String = "",
    val birthDateMillis: Long? = null,
    val gender: String = "",
    // Step 2 - Kontak & Alamat
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val province: String = "",
    val city: String = "",
    val postalCode: String = "",
    // Step 3 - Akun
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val agreeTerms: Boolean = false,
    val subscribeNewsletter: Boolean = false,
) {
    val birthDateText: String
        get() = birthDateMillis?.let { DATE_FORMAT.format(it.toLocalDate()) } ?: ""

    companion object {
        val GENDERS = listOf("Laki-laki", "Perempuan")

        private val DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }
}

/** Nama field, dipakai sebagai key pada map error. */
enum class Field {
    FullName, Nik, BirthPlace, BirthDate, Gender,
    Email, Phone, Address, Province, City, PostalCode,
    Username, Password, ConfirmPassword, AgreeTerms,
}

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Mapper form -> model domain. Dipanggil setelah semua step valid. */
fun CustomerForm.toCustomer(): Customer = Customer(
    fullName = fullName.trim(),
    nik = nik,
    birthPlace = birthPlace.trim(),
    birthDate = requireNotNull(birthDateMillis) { "Tanggal lahir belum diisi" }.toLocalDate(),
    gender = gender,
    email = email.trim(),
    phone = phone,
    address = address.trim(),
    province = province,
    city = city,
    postalCode = postalCode,
    username = username,
    subscribeNewsletter = subscribeNewsletter,
)
